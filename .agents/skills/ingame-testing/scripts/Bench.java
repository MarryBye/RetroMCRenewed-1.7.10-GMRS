package modbench;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ScreenShotHelper;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

@Mod(modid = "modbench", version = "2", acceptableRemoteVersions = "*")
public class Bench {
    static final File DIR = new File("bench");
    static final List<Object[]> waiting = new ArrayList<>();
    static final ConcurrentLinkedQueue<Runnable> server = new ConcurrentLinkedQueue<>();
    static final List<Runnable> frames = new ArrayList<>();
    static String user = "default";
    ScriptEngine engine;
    long lastShared;
    long lastUser;

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        DIR.mkdirs();
        new File(DIR, "screenshots").mkdirs();
        if (FMLCommonHandler.instance().getSide().isClient()) {
            user = Minecraft.getMinecraft().getSession().getUsername();
        }
        FMLCommonHandler.instance().bus().register(this);
        lastShared = new File(DIR, "in.js").lastModified();
        lastUser = new File(DIR, "in_" + user + ".js").lastModified();
        engine = new ScriptEngineManager(null).getEngineByName("nashorn");
        // Java 15 and later have none; the library is org.openjdk.nashorn:nashorn-core.
        if (engine == null) engine = new ScriptEngineManager(Bench.class.getClassLoader()).getEngineByName("nashorn");
        if (engine == null) {
            Tools.out("ERROR Nashorn script engine not found");
            return;
        }
        engine.put("T", new Tools());
        engine.put("BENCH_USER", user);
        Tools.out("READY user=" + user + " engine=" + engine);
    }

    public static class Tools {
        public static synchronized void out(Object o) {
            writeLine(new File(DIR, "out.txt"), o);
            writeLine(new File(DIR, "out_" + user + ".txt"), o);
        }

        private static void writeLine(File file, Object o) {
            try (Writer w = new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8)) {
                w.write(o + "\n");
            } catch (IOException x) {
                x.printStackTrace();
            }
        }

        public void then(int ticks, Runnable r) {
            waiting.add(new Object[] { ticks, r });
        }

        public void server(Runnable r) {
            server.add(r);
        }

        public void frame(Runnable r) {
            frames.add(r);
        }

        public void noFrames() {
            frames.clear();
        }

        public void shot(String name) {
            Minecraft mc = Minecraft.getMinecraft();
            ScreenShotHelper.saveScreenshot(DIR, name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
            out("shot " + name);
        }
    }

    static void run(Runnable r) {
        try {
            r.run();
        } catch (Throwable t) {
            StringWriter s = new StringWriter();
            t.printStackTrace(new PrintWriter(s));
            Tools.out("ERROR " + s);
        }
    }

    private void checkFile(File in, boolean isUser) {
        if (!in.exists()) return;
        long mod = in.lastModified();
        long prev = isUser ? lastUser : lastShared;
        if (mod == prev) return;
        if (isUser) lastUser = mod;
        else lastShared = mod;
        run(() -> {
            try {
                engine.eval(new String(Files.readAllBytes(in.toPath()), StandardCharsets.UTF_8));
            } catch (Exception x) {
                throw new RuntimeException(x);
            }
        });
    }

    @SubscribeEvent
    public void client(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        for (Object[] w : new ArrayList<>(waiting)) {
            int left = (Integer) w[0] - 1;
            w[0] = left;
            if (left <= 0) {
                waiting.remove(w);
                run((Runnable) w[1]);
            }
        }
        checkFile(new File(DIR, "in.js"), false);
        checkFile(new File(DIR, "in_" + user + ".js"), true);
    }

    @SubscribeEvent
    public void server(TickEvent.ServerTickEvent e) {
        for (Runnable r; (r = server.poll()) != null;) run(r);
    }

    @SubscribeEvent
    public void frame(TickEvent.RenderTickEvent e) {
        if (e.phase == TickEvent.Phase.END) {
            for (Runnable r : new ArrayList<>(frames)) run(r);
        }
    }
}
