// Shared Nashorn helper library for 1.7.10-GMRS in-game test scenarios.
var M = Java.type("net.minecraft.client.Minecraft").getMinecraft();
var MS = function() { return Java.type("net.minecraft.server.MinecraftServer").getServer(); };
var P = function() { return M.thePlayer; };
var SP = function(idx) {
    var list = MS().getConfigurationManager().playerEntityList;
    return list.get(idx || 0);
};
var KB = Java.type("net.minecraft.client.settings.KeyBinding");
var IS = Java.type("net.minecraft.item.ItemStack");
var Item = Java.type("net.minecraft.item.Item");
var Block = Java.type("net.minecraft.block.Block");
var Blocks = Java.type("net.minecraft.init.Blocks");
var IT = Java.type("net.minecraft.init.Items");
var EL = Java.type("net.minecraft.entity.EntityList");
var WS = Java.type("net.minecraft.world.WorldSettings");
var WT = Java.type("net.minecraft.world.WorldType");
var ServerData = Java.type("net.minecraft.client.multiplayer.ServerData");
var Tl = Java.type("modbench.Bench.Tools");
var out = function(s) { Tl.out(s); };
var item = function(n) { return Item.itemRegistry.getObject(n); };
var block = function(n) { return Block.getBlockFromName(n); };
var stack = function(n, count, meta) { return new IS(item(n), count || 1, meta || 0); };

M.gameSettings.pauseOnLostFocus = false;

var S = [];
var step = function(ticks, fn) { S.push([ticks, fn]); };
var srv = function(ticks, fn) {
    step(ticks, function() {
        T.server(function() {
            try { fn(); } catch (e) { out("ERROR server: " + e); }
        });
    });
};
var next = function(i) {
    if (i >= S.length) { out("DONE"); return; }
    T.then(S[i][0], function() {
        try { S[i][1](); } catch (e) { out("ERROR step " + i + ": " + e); }
        next(i + 1);
    });
};

var world = function(name) {
    var s = new WS(1, WS.GameType.CREATIVE, false, false, WT.FLAT);
    s.enableCommands();
    M.launchIntegratedServer(name, name, s);
};

var connect = function(host, port) {
    var addr = host + ":" + (port || 25565);
    var FML = Java.type("cpw.mods.fml.client.FMLClientHandler");
    var GuiMainMenu = Java.type("net.minecraft.client.gui.GuiMainMenu");
    FML.instance().setupServerList();
    FML.instance().connectToServer(M.currentScreen || new GuiMainMenu(), new ServerData("LocalTest", addr, false));
};

var waitWorld = function(cb) {
    if (M.theWorld && M.thePlayer) { cb(); return; }
    T.then(10, function() { waitWorld(cb); });
};

var platform = function(w, x0, y, z0, sx, sz, blockName, meta) {
    var b = blockName ? block(blockName) : Blocks.stone;
    for (var dx = 0; dx < sx; dx++) {
        for (var dz = 0; dz < sz; dz++) {
            w.setBlock(x0 + dx, y, z0 + dz, b, meta || 0, 3);
        }
    }
};

var placeRow = function(w, x0, y, z0, names) {
    for (var i = 0; i < names.length; i++) {
        var b = block(names[i]);
        if (!b) { out("MISSING_BLOCK " + names[i]); continue; }
        w.setBlock(x0 + i * 2, y, z0, b, 0, 3);
    }
};

var spawn = function(w, entityName, x, y, z) {
    var e = EL.createEntityByName(entityName, w);
    if (!e) { out("MISSING_ENTITY " + entityName); return null; }
    e.setLocationAndAngles(x, y, z, 0, 0);
    w.spawnEntityInWorld(e);
    return e;
};

var tp = function(x, y, z, yaw, pitch) {
    step(2, function() {
        T.server(function() {
            var p = SP();
            p.capabilities.isFlying = true;
            p.sendPlayerAbilities();
            p.playerNetServerHandler.setPlayerLocation(x, y, z, yaw || 0, pitch || 0);
        });
    });
};

var quit = function() {
    step(5, function() {
        out("DONE");
        T.then(5, function() { M.shutdown(); });
    });
};
