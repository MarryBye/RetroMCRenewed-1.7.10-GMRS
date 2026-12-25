package com.marrybye.retromcrenewed.modules.end.dragon;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/** What the dragon does at the moment: AbstractDragonPhaseInstance of 26.4. */
abstract class DragonPhase {

    /** The order is that of 26.4 and is saved. */
    static final int HOLDING_PATTERN = 0;
    static final int STRAFE_PLAYER = 1;
    static final int LANDING_APPROACH = 2;
    static final int LANDING = 3;
    static final int TAKEOFF = 4;
    static final int SITTING_FLAMING = 5;
    static final int SITTING_SCANNING = 6;
    static final int SITTING_ATTACKING = 7;
    static final int CHARGING_PLAYER = 8;
    static final int DYING = 9;
    static final int HOVERING = 10;

    private static final double CLOSE = 100;
    private static final double FAR = 22500;

    protected final EntityModernDragon dragon;
    protected final Random random;
    protected Vec3 target;
    protected DragonPath path;
    private boolean clockwise;

    protected DragonPhase(EntityModernDragon dragon) {
        this.dragon = dragon;
        this.random = dragon.getRNG();
    }

    static DragonPhase[] create(EntityModernDragon dragon) {
        return new DragonPhase[] { new FlyingPhases.HoldingPattern(dragon), new FlyingPhases.StrafePlayer(dragon),
            new FlyingPhases.LandingApproach(dragon), new FlyingPhases.Landing(dragon),
            new FlyingPhases.Takeoff(dragon), new SittingPhases.Flaming(dragon), new SittingPhases.Scanning(dragon),
            new SittingPhases.Attacking(dragon), new FlyingPhases.ChargingPlayer(dragon),
            new FlyingPhases.Dying(dragon), new SittingPhases.Hovering(dragon) };
    }

    boolean isSitting() {
        return false;
    }

    void begin() {
        this.target = null;
        this.path = null;
    }

    void end() {}

    void tickOnClient() {}

    void tickOnServer() {}

    float getSpeed() {
        return 0.6F;
    }

    float getTurnSpeed() {
        float speed = this.dragon.getHorizontalSpeed() + 1;
        return 0.7F / Math.min(speed, 40) / speed;
    }

    float reduceDamage(DamageSource source, float damage) {
        return damage;
    }

    /** @param player who destroyed the crystal or is near it, may be null */
    void onCrystalDestroyed(EntityPlayer player) {}

    /** Whether it is time to look for the next point. */
    protected boolean needsTarget() {
        double distance = this.target == null ? 0
            : this.dragon.getDistanceSq(this.target.xCoord, this.target.yCoord, this.target.zCoord);
        return distance < CLOSE || distance > FAR
            || this.dragon.isCollidedHorizontally
            || this.dragon.isCollidedVertically;
    }

    /** The next point around the island, sometimes on the other side or the other way round. */
    protected void continueAroundIsland(boolean outside) {
        if (this.path == null || this.path.isDone()) {
            int from = this.dragon.findClosestPoint();
            int to = from;
            if (this.random.nextInt(8) == 0) {
                this.clockwise = !this.clockwise;
                to += 6;
            }
            this.startPath(from, putOnRing(to + (this.clockwise ? 1 : -1), outside), null);
        }
        this.followPath();
    }

    protected static int putOnRing(int point, boolean outside) {
        return outside ? Math.floorMod(point, DragonPath.OUTER_RING)
            : (point - DragonPath.OUTER_RING & 7) + DragonPath.OUTER_RING;
    }

    protected void startPath(int from, int to, int[] last) {
        this.path = this.dragon.findPath(from, to, last);
        if (this.path != null) this.path.skip();
    }

    protected void followPath() {
        if (this.path == null || this.path.isDone()) return;
        int[] point = this.path.poll();
        this.target = Vec3.createVectorHelper(point[0], point[1] + this.random.nextFloat() * 20, point[2]);
    }

    /** How high above a target the dragon flies. */
    protected double getHeightAbove(double x, double z) {
        return Math.min(0.4D + Math.sqrt(x * x + z * z) / 80 - 1, 10);
    }

    /** The angle between where the dragon looks and a place, in degrees. */
    protected float getAngleTo(double x, double z) {
        double wayX = x - this.dragon.posX;
        double wayZ = z - this.dragon.posZ;
        double length = Math.sqrt(wayX * wayX + wayZ * wayZ);
        if (length < 1.0E-4D) return 90.5F;
        float yaw = this.dragon.rotationYaw * (float) Math.PI / 180;
        double cos = (MathHelper.sin(yaw) * wayX - MathHelper.cos(yaw) * wayZ) / length;
        return (float) Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, cos)))) + 0.5F;
    }
}
