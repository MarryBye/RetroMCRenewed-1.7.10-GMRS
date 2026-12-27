// Universal client startup + flat world creation + platform + screenshot smoke test.
load("bench/lib.js");
out("SMOKE_START user=" + BENCH_USER);
world("smoke_world");
waitWorld(function() {
    srv(10, function() {
        var w = SP().worldObj;
        platform(w, -4, 3, 2, 9, 9, "minecraft:stone");
        placeRow(w, -3, 4, 6, [
            "minecraft:crafting_table",
            "minecraft:furnace",
            "minecraft:chest",
            "minecraft:anvil"
        ]);
        w.setWorldTime(6000);
    });
    tp(0.5, 6.5, 1.5, 0, 22);
    step(15, function() {
        T.shot("smoke_client");
        out("SMOKE_OK pos=" + Math.floor(P().posX) + "," + Math.floor(P().posY) + "," + Math.floor(P().posZ));
    });
    quit();
    next(0);
});
