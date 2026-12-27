// Reusable 2-player multiplayer join & visual sync template.
// Copy to run/client/bench/in_PlayerA.js and run/client/bench/in_PlayerB.js
// while ./gradlew runServer is running on 127.0.0.1:25565 (online-mode=false).
load("bench/lib.js");
out("MP_START user=" + BENCH_USER);
connect("127.0.0.1", 25565);
waitWorld(function() {
    step(30, function() {
        var names = [];
        Java.from(M.theWorld.playerEntities).forEach(function(p) {
            names.push(p.getCommandSenderName());
        });
        out("MP_CONNECTED user=" + BENCH_USER + " players=" + names.join(","));
        T.shot("mp_" + BENCH_USER);
    });
    quit();
    next(0);
});
