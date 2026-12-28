package com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.Drawable;
import com.marrybye.retromcrenewed.api.emi.shim.text.Style;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class EmiNameWidget implements Drawable {

    private static Minecraft client = Minecraft.getMinecraft();
    private List<String[]> NAMES = Lists.<String[]>newArrayList(
        "Emi Memy Imi".split(" "),
        "Exhaustively Many Ingredients".split(" "),
        "Explicitly Mandated Items".split(" "),
        "Endless Material Information".split(" "),
        "Evolving Manufacturing Index".split(" "),
        "Evidently, Many Ingredients".split(" "),
        "Earnestly Made Imitation".split(" "),
        "Even More Items".split(" "),
        "Eminence, My Inception".split(" "),
        "Explore My Inventory".split(" "),
        "Expounded Minutia Introspection".split(" "),
        "Exciting Minecraft Information".split(" "),
        "Expropriated Matter Insights".split(" "),
        "Efficiently Managed Inventory".split(" "),
        "Eerily Many Ingredients".split(" "),
        "Eventually Made Impressive".split(" "),
        "Exceptionally Motionless Interface".split(" "),
        "Emi's Magic Inventory".split(" "),
        "Egad, My Items!".split(" "),
        "Exploring Modified: Iridescent".split(" "),
        "E M I".split(" "));
    public int x, y;

    public EmiNameWidget(int x, int y) {
        this.x = x;
        this.y = y;

        // retroEMI names (put here for no merge conflicts (hopefully))
        String[] memes = { "Etho Made Islands", "Exploding Machines: IC2", "Employing Many Insects",
            "Elp Mtrapped Inanamefactory",
            // retroEMI-Forge names ? or memes ?
            "Extended Mouse Interface", // mysterious full name that AI wrote for EMI
            "Ei Mah Iah" // “哎妈呀”
        };
        for (String m : memes) {
            if (m != null) {
                NAMES.add(m.split(" "));
            }
        }
    }

    public Set<Integer> pruneSet(Random rand, int bound, int portion) {
        List<Integer> ints = new ArrayList<>();
        for (int i = 0; i < bound; i++) {
            ints.add(i);
        }
        for (int i = 0; i < portion; i++) {
            if (ints.size() == 0) {
                break;
            }
            ints.remove(rand.nextInt(ints.size()));
        }
        return new HashSet<>(ints);
    }

    public String interpolate(Random source, String first, String second, float progress) {
        FontRenderer render = client.fontRenderer;
        String both = first + second;
        int fw = render.getStringWidth(first);
        int sw = render.getStringWidth(second);
        int width = fw + Math.round((sw - fw) * progress);
        String ret = "";
        Random rand = new Random(source.nextLong() + width);
        outer: while (true) {
            for (int i = 0; i < 10; i++) {
                char c = both.charAt(rand.nextInt(both.length()));
                int w = render.getStringWidth(ret + c);
                if (w > width) {
                    continue;
                }
                ret += c;
                continue outer;
            }
            break;
        }
        return ret;
    }

    public String transformString(Random rand, String string, float progress) {
        String ret = "";
        Set<Integer> glitched = pruneSet(
            new Random(rand.nextLong()),
            string.length(),
            Math.round(string.length() * (1 - progress)));
        for (int i = 0; i < string.length(); i++) {
            if (glitched.contains(i)) {
                ret += "§k";
            }
            ret += string.charAt(i);
        }
        return ret;
    }

    public void render(DrawContext raw, int mouseX, int mouseY, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(raw);
        long time = System.currentTimeMillis();
        long progress = time % 5_000;
        Random rand = new Random(time / 5_000);
        String[] parts = NAMES.get(rand.nextInt(NAMES.size()))
            .clone();
        if (progress < 500) {
            float p = (progress / 500f);
            String[] orig = NAMES.get(new Random((time - 5_000) / 5_000).nextInt(NAMES.size()))
                .clone();
            parts[0] = transformString(rand, interpolate(rand, orig[0], parts[0], p), 2);
            parts[1] = transformString(rand, interpolate(rand, orig[1], parts[1], p), 2);
            parts[2] = transformString(rand, interpolate(rand, orig[2], parts[2], p), 2);
        } else if (progress < 1_000) {
            float p = 1f - ((progress - 500) / 500f);
            parts[0] = transformString(rand, parts[0], p);
            parts[1] = transformString(rand, parts[1], p);
            parts[2] = transformString(rand, parts[2], p);
        } else if (progress >= 4_500) {
            float p = (progress - 4_500) / 500f;
            parts[0] = transformString(rand, parts[0], p);
            parts[1] = transformString(rand, parts[1], p);
            parts[2] = transformString(rand, parts[2], p);
        }

        context.drawCenteredTextWithShadow(
            EmiPort.literal(parts[0], Style.EMPTY.withColor(0xeb7bfc))
                .append(EmiPort.literal("  "))
                .append(EmiPort.literal(parts[1], Style.EMPTY.withColor(0x7bfca2)))
                .append(EmiPort.literal("  "))
                .append(EmiPort.literal(parts[2], Style.EMPTY.withColor(0x7bebfc))),
            x,
            y,
            -1);
    }
}
