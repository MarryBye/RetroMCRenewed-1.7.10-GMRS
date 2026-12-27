package com.marrybye.retromcrenewed.modules.animals.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockStem;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.BeeFlowers;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.animals.block.TileEntityBeehive;

/** What a bee does, as in the goals of 26.4 {@code Bee}. */
final class BeeGoals {

    private static final int MAX_TRAVEL = 2400;
    private static final int LANDING_REACH = 2;

    private BeeGoals() {}

    /** A goal that waits while the bee is angry. */
    private abstract static class Calm extends EntityAIBase {

        protected final EntityBee bee;
        protected final Random random;

        private Calm(EntityBee bee) {
            this.bee = bee;
            this.random = bee.getRNG();
        }

        protected abstract boolean canUse();

        protected boolean canContinue() {
            return false;
        }

        @Override
        public final boolean shouldExecute() {
            return !this.bee.isAngry() && this.canUse();
        }

        @Override
        public final boolean continueExecuting() {
            return !this.bee.isAngry() && this.canContinue();
        }
    }

    static final class Attack extends EntityAIAttackOnCollide {

        private final EntityBee bee;

        Attack(EntityBee bee) {
            super(bee, 1.4D, true);
            this.bee = bee;
        }

        @Override
        public boolean shouldExecute() {
            return this.bee.isAngry() && !this.bee.hasStung() && super.shouldExecute();
        }

        @Override
        public boolean continueExecuting() {
            return this.bee.isAngry() && !this.bee.hasStung() && super.continueExecuting();
        }
    }

    /** Bees that see the attacker help. */
    static final class HurtByOther extends EntityAIHurtByTarget {

        private final EntityBee bee;

        HurtByOther(EntityBee bee) {
            super(bee, true);
            this.bee = bee;
        }

        @Override
        public boolean continueExecuting() {
            return this.bee.isAngry() && super.continueExecuting();
        }
    }

    /** An angry bee finds its player again. */
    static final class Remember extends EntityAIBase {

        private static final int RANGE = 16;

        private final EntityBee bee;

        Remember(EntityBee bee) {
            this.bee = bee;
            this.setMutexBits(1);
        }

        private boolean canAttack() {
            return this.bee.isAngry() && !this.bee.hasStung()
                && this.bee.getAngerTarget() instanceof EntityPlayer player
                && player.isEntityAlive()
                && !player.capabilities.disableDamage
                && this.bee.getDistanceSqToEntity(player) < RANGE * RANGE;
        }

        @Override
        public boolean shouldExecute() {
            return this.canAttack() && this.bee.getEntitySenses()
                .canSee(this.bee.getAngerTarget());
        }

        @Override
        public boolean continueExecuting() {
            return this.canAttack();
        }

        @Override
        public void startExecuting() {
            this.bee.setAttackTarget(this.bee.getAngerTarget());
        }

        @Override
        public void resetTask() {
            EntityLivingBase target = this.bee.getAttackTarget();
            if (target == this.bee.getAngerTarget()) this.bee.setAttackTarget(null);
        }
    }

    static final class EnterHive extends Calm {

        EnterHive(EntityBee bee) {
            super(bee);
        }

        @Override
        protected boolean canUse() {
            int[] hive = this.bee.hive;
            if (hive == null || !this.bee.wantsToEnterHive()
                || this.bee.getDistanceSq(hive[0] + 0.5D, hive[1] + 0.5D, hive[2] + 0.5D) >= 4) return false;
            TileEntityBeehive beehive = this.bee.getBeehive();
            if (beehive == null) return false;
            if (!beehive.isFull()) return true;
            this.bee.hive = null;
            return false;
        }

        @Override
        public void startExecuting() {
            TileEntityBeehive beehive = this.bee.getBeehive();
            if (beehive != null) beehive.add(this.bee);
        }
    }

    /** Forgets a hive and a flower that are gone. */
    static final class Validate extends Calm {

        private final int pause;
        private long last = -1;

        Validate(EntityBee bee) {
            super(bee);
            this.pause = MathHelper.getRandomIntegerInRange(this.random, 20, 40);
        }

        @Override
        protected boolean canUse() {
            return this.bee.worldObj.getTotalWorldTime() > this.last + this.pause;
        }

        @Override
        public void startExecuting() {
            this.last = this.bee.worldObj.getTotalWorldTime();
            int[] flower = this.bee.flower;
            if (flower != null && this.bee.worldObj.blockExists(flower[0], flower[1], flower[2])
                && !BeeFlowers.isFlower(this.bee.worldObj, flower[0], flower[1], flower[2])) this.bee.dropFlower();
            if (this.bee.hive != null && this.bee.getBeehive() == null) this.bee.dropHive();
        }
    }

    static final class LocateHive extends Calm {

        private static final int RANGE = 20;

        LocateHive(EntityBee bee) {
            super(bee);
        }

        @Override
        protected boolean canUse() {
            return this.bee.hivePause == 0 && this.bee.hive == null && this.bee.wantsToEnterHive();
        }

        @Override
        public void startExecuting() {
            this.bee.hivePause = 200;
            List<TileEntityBeehive> hives = new ArrayList<>();
            for (TileEntityBeehive hive : TileEntityBeehive.findAround(this.bee, RANGE))
                if (!hive.isFull()) hives.add(hive);
            if (hives.isEmpty()) return;
            hives.sort(Comparator.comparingDouble(this::distance));
            GoToHive goal = this.bee.goToHive;
            TileEntityBeehive chosen = null;
            for (TileEntityBeehive hive : hives) if (chosen == null && !goal.isRefused(hive)) chosen = hive;
            if (chosen == null) {
                goal.refused.clear();
                chosen = hives.get(0);
            }
            this.bee.setHive(chosen.xCoord, chosen.yCoord, chosen.zCoord);
        }

        private double distance(TileEntityBeehive hive) {
            return hive.getDistanceFrom(this.bee.posX, this.bee.posY, this.bee.posZ);
        }
    }

    static final class GoToHive extends Calm {

        private static final int MAX_REFUSED = 3;
        private static final int MAX_STUCK = 60;

        private final List<int[]> refused = new ArrayList<>();
        private int travelling;
        private int stuck;
        private Vec3 lastStart;

        GoToHive(EntityBee bee) {
            super(bee);
            this.setMutexBits(1);
        }

        private boolean isRefused(TileEntityBeehive hive) {
            for (int[] place : this.refused)
                if (place[0] == hive.xCoord && place[1] == hive.yCoord && place[2] == hive.zCoord) return true;
            return false;
        }

        @Override
        protected boolean canUse() {
            return this.bee.hive != null && this.bee.isCloser(this.bee.hive, EntityBee.TOO_FAR)
                && this.bee.wantsToEnterHive()
                && !this.bee.isCloser(this.bee.hive, 2)
                && this.bee.getBeehive() != null;
        }

        @Override
        protected boolean canContinue() {
            return this.canUse();
        }

        @Override
        public void startExecuting() {
            this.travelling = this.stuck = 0;
        }

        @Override
        public void resetTask() {
            this.startExecuting();
            this.bee.navigator.clearPathEntity();
        }

        private void refuse() {
            this.refused.add(this.bee.hive);
            while (this.refused.size() > MAX_REFUSED) this.refused.remove(0);
            this.bee.dropHive();
        }

        @Override
        public void updateTask() {
            int[] hive = this.bee.hive;
            if (hive == null) return;
            if (++this.travelling > MAX_TRAVEL) {
                this.refuse();
                return;
            }
            FlyingNavigator navigator = this.bee.navigator;
            if (!navigator.noPath()) return;
            if (!this.bee.isCloser(hive, 16)) {
                this.bee.moveTowards(hive);
                return;
            }
            navigator.moveTo(hive[0], hive[1], hive[2], this.bee.isCloser(hive, 3) ? 1 : LANDING_REACH, 10, 1);
            Vec3 start = Vec3.createVectorHelper(this.bee.posX, this.bee.posY, this.bee.posZ);
            if (!navigator.isComplete()) this.refuse();
            else if (this.lastStart != null && this.lastStart.squareDistanceTo(start) < 0.01D) {
                if (++this.stuck > MAX_STUCK) {
                    this.bee.dropHive();
                    this.stuck = 0;
                }
            } else this.lastStart = start;
        }
    }

    static final class GoToFlower extends Calm {

        private static final int WITHOUT_NECTAR = 600;

        private int travelling;

        GoToFlower(EntityBee bee) {
            super(bee);
            this.setMutexBits(1);
        }

        @Override
        protected boolean canUse() {
            return this.bee.flower != null && this.bee.withoutNectar > WITHOUT_NECTAR
                && !this.bee.isCloser(this.bee.flower, 2);
        }

        @Override
        protected boolean canContinue() {
            return this.canUse();
        }

        @Override
        public void startExecuting() {
            this.travelling = 0;
        }

        @Override
        public void resetTask() {
            this.travelling = 0;
            this.bee.navigator.clearPathEntity();
        }

        @Override
        public void updateTask() {
            if (this.bee.flower == null) return;
            if (++this.travelling > MAX_TRAVEL) this.bee.dropFlower();
            else if (this.bee.navigator.noPath()) {
                if (this.bee.isCloser(this.bee.flower, EntityBee.TOO_FAR)) this.bee.moveTowards(this.bee.flower);
                else this.bee.dropFlower();
            }
        }
    }

    static final class Pollinate extends Calm {

        private static final int LONG_ENOUGH = 400;
        private static final int GIVE_UP = 600;
        private static final int RANGE = 5;
        private static final int REFUSE_TIME = 600;
        private static final double SPEED = 0.35D;
        private static final double HEIGHT = 0.6D;

        private final Map<Long, Long> unreachable = new HashMap<>();
        private boolean active;
        private int time;
        private int successful;
        private int lastSound;
        private Vec3 place;

        Pollinate(EntityBee bee) {
            super(bee);
            this.setMutexBits(1);
        }

        boolean isActive() {
            return this.active;
        }

        void stop() {
            this.active = false;
        }

        @Override
        protected boolean canUse() {
            if (this.bee.flowerPause > 0 || this.bee.hasNectar() || this.bee.worldObj.isRaining()) return false;
            int[] flower = this.find();
            if (flower == null) {
                this.bee.pauseFlowers();
                return false;
            }
            this.bee.flower = flower;
            return true;
        }

        private int[] find() {
            World world = this.bee.worldObj;
            long now = world.getTotalWorldTime();
            this.unreachable.values()
                .removeIf(until -> now >= until);
            int fromX = MathHelper.floor_double(this.bee.posX);
            int fromY = MathHelper.floor_double(this.bee.posY);
            int fromZ = MathHelper.floor_double(this.bee.posZ);
            for (int distance = 0; distance <= RANGE * 3; distance++)
                for (int dx = -Math.min(distance, RANGE); dx <= Math.min(distance, RANGE); dx++) {
                    int left = distance - Math.abs(dx);
                    for (int dy = -Math.min(left, RANGE); dy <= Math.min(left, RANGE); dy++) {
                        int dz = left - Math.abs(dy);
                        if (dz > RANGE) continue;
                        for (int side = dz == 0 ? 1 : -1; side <= 1; side += 2) {
                            int x = fromX + dx;
                            int y = fromY + dy;
                            int z = fromZ + dz * side;
                            if (!world.blockExists(x, y, z) || !BeeFlowers.isFlower(world, x, y, z)) continue;
                            long key = (long) dxKey(x) << 40 | (long) dxKey(z) << 16 | y;
                            if (this.unreachable.containsKey(key)) continue;
                            if (this.bee.navigator.canReach(x, y, z, 1)) return new int[] { x, y, z };
                            this.unreachable.put(key, now + REFUSE_TIME);
                        }
                    }
                }
            return null;
        }

        private static int dxKey(int coordinate) {
            return coordinate & 0xFFFFFF;
        }

        @Override
        protected boolean canContinue() {
            if (!this.active || this.bee.flower == null || this.bee.worldObj.isRaining()) return false;
            return this.successful <= LONG_ENOUGH || this.random.nextFloat() < 0.2F;
        }

        @Override
        public void startExecuting() {
            this.time = this.successful = this.lastSound = 0;
            this.place = null;
            this.active = true;
            this.bee.withoutNectar = 0;
            this.bee.navigator.clearPathEntity();
        }

        @Override
        public void resetTask() {
            if (this.successful > LONG_ENOUGH) this.bee.setNectar(true);
            this.active = false;
            this.bee.navigator.clearPathEntity();
            this.bee.flowerPause = 200;
        }

        private double getOffset() {
            return (this.random.nextFloat() * 2 - 1) / 3;
        }

        @Override
        public void updateTask() {
            if (this.bee.flower == null) return;
            if (++this.time > GIVE_UP) {
                this.bee.dropFlower();
                this.active = false;
                this.bee.flowerPause = 200;
                return;
            }
            double x = this.bee.flower[0] + 0.5D;
            double y = this.bee.flower[1] + HEIGHT;
            double z = this.bee.flower[2] + 0.5D;
            if (this.bee.getDistanceSq(x, y, z) > 1) {
                this.place = Vec3.createVectorHelper(x, y, z);
                this.fly();
                return;
            }
            if (this.place == null) this.place = Vec3.createVectorHelper(x, y, z);
            boolean arrived = this.bee.getDistanceSq(this.place.xCoord, this.place.yCoord, this.place.zCoord) <= 0.01D;
            boolean moves = !arrived;
            if (arrived) {
                if (this.random.nextInt(25) == 0) {
                    this.place = Vec3.createVectorHelper(x + this.getOffset(), y, z + this.getOffset());
                    moves = true;
                }
                this.bee.getLookHelper()
                    .setLookPosition(x, y, z, 10, 40);
            }
            if (moves) this.fly();
            this.successful++;
            if (this.random.nextFloat() < 0.05F && this.successful > this.lastSound + 60) {
                this.lastSound = this.successful;
                this.bee.playSound("retromcrenewed:entity.bee.pollinate", 1, 1);
            }
        }

        private void fly() {
            this.bee.getMoveHelper()
                .setMoveTo(this.place.xCoord, this.place.yCoord, this.place.zCoord, SPEED);
        }
    }

    /** Drops nectar on the plants below: the tag bee_growables. */
    static final class GrowCrop extends Calm {

        private static final int CHANCE = 30;
        private static final int RIPE_BUSH = 3;
        private static final int RIPE = 7;

        GrowCrop(EntityBee bee) {
            super(bee);
        }

        @Override
        protected boolean canUse() {
            return this.random.nextFloat() >= 0.3F && this.bee.canGrowCrops() && this.bee.getBeehive() != null;
        }

        @Override
        protected boolean canContinue() {
            return this.canUse();
        }

        @Override
        public void updateTask() {
            if (this.random.nextInt(CHANCE) != 0) return;
            int x = MathHelper.floor_double(this.bee.posX);
            int z = MathHelper.floor_double(this.bee.posZ);
            for (int i = 1; i <= 2; i++) {
                int y = MathHelper.floor_double(this.bee.posY) - i;
                if (!this.grow(this.bee.worldObj, x, y, z)) continue;
                this.bee.worldObj.playAuxSFX(2005, x, y, z, 0);
                this.bee.countCrop();
            }
        }

        private boolean grow(World world, int x, int y, int z) {
            Block block = world.getBlock(x, y, z);
            int age = world.getBlockMetadata(x, y, z);
            if (block == ModernItems.getBlock("cave_vines")) {
                IGrowable vines = (IGrowable) block;
                if (!vines.func_149851_a(world, x, y, z, false)) return false;
                vines.func_149853_b(world, this.random, x, y, z);
                return true;
            }
            int ripe = block == ModernBlocks.findBlock("sweet_berry_bush") ? RIPE_BUSH
                : block instanceof BlockCrops || block instanceof BlockStem ? RIPE : 0;
            if (age >= ripe) return false;
            world.setBlockMetadataWithNotify(x, y, z, age + 1, 3);
            return true;
        }
    }

    static final class Wander extends EntityAIBase {

        private static final int FAR_FROM_HOME = 24;

        private final EntityBee bee;

        Wander(EntityBee bee) {
            this.bee = bee;
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            return this.bee.navigator.noPath() && this.bee.getRNG()
                .nextInt(10) == 0;
        }

        @Override
        public boolean continueExecuting() {
            return !this.bee.navigator.noPath();
        }

        @Override
        public void startExecuting() {
            Vec3 direction = this.bee.getLook(1);
            double x = direction.xCoord;
            double z = direction.zCoord;
            int[] hive = this.bee.hive;
            if (hive != null && !this.bee.isCloser(hive, FAR_FROM_HOME)) {
                x = hive[0] + 0.5D - this.bee.posX;
                z = hive[2] + 0.5D - this.bee.posZ;
            }
            Vec3 place = FlyingPositions.findHovering(this.bee, 8, 7, x, z, Math.PI / 2, 1, 3);
            if (place == null) place = FlyingPositions.find(this.bee, 8, 4, -2, x, z, Math.PI / 2);
            if (place != null) this.bee.navigator.tryMoveToXYZ(place.xCoord, place.yCoord, place.zCoord, 1);
        }
    }
}
