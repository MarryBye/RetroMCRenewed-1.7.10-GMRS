package com.marrybye.retromcrenewed.modules.animals.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** RaidGardenGoal of 26.4: a hungry rabbit eats a ripe carrot plant bit by bit. */
final class RaidGardenGoal extends EntityAIBase {

    private static final double SPEED = 0.7D;
    private static final int RANGE = 16;
    private static final int RIPE = 7;
    private static final int PAUSE = 200;
    private static final int GIVE_UP = 1200;
    private static final int REPEAT = 40;

    private final EntityRabbit rabbit;
    private int pause;
    private int tries;
    private int maxStay;
    private int x;
    private int y;
    private int z;
    private boolean canRaid;

    RaidGardenGoal(EntityRabbit rabbit) {
        this.rabbit = rabbit;
        this.setMutexBits(5);
    }

    @Override
    public boolean shouldExecute() {
        if (this.pause > 0) {
            this.pause--;
            return false;
        }
        this.pause = PAUSE + this.rabbit.getRNG()
            .nextInt(PAUSE);
        this.canRaid = this.rabbit.worldObj.getGameRules()
            .getGameRuleBooleanValue("mobGriefing") && this.rabbit.wantsMoreFood() && this.find();
        return this.canRaid;
    }

    /** The nearest plant, layer by layer from the height of the rabbit. */
    private boolean find() {
        int fromX = MathHelper.floor_double(this.rabbit.posX);
        int fromY = MathHelper.floor_double(this.rabbit.posY);
        int fromZ = MathHelper.floor_double(this.rabbit.posZ);
        for (int up : new int[] { 0, 1, -1 }) for (int range = 0; range < RANGE; range++)
            for (int dx = -range; dx <= range; dx++) for (int dz = -range; dz <= range; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != range
                    || !this.isRipe(fromX + dx, fromY + up - 1, fromZ + dz)) continue;
                this.x = fromX + dx;
                this.y = fromY + up - 1;
                this.z = fromZ + dz;
                return true;
            }
        return false;
    }

    private boolean isRipe(int x, int y, int z) {
        World world = this.rabbit.worldObj;
        return world.getBlock(x, y, z) == Blocks.farmland && world.getBlock(x, y + 1, z) == Blocks.carrots
            && world.getBlockMetadata(x, y + 1, z) >= RIPE;
    }

    @Override
    public void startExecuting() {
        this.tries = 0;
        this.maxStay = this.rabbit.getRNG()
            .nextInt(
                this.rabbit.getRNG()
                    .nextInt(GIVE_UP) + GIVE_UP)
            + GIVE_UP;
        this.move();
    }

    private void move() {
        this.rabbit.getNavigator()
            .tryMoveToXYZ(this.x + 0.5D, this.y + 1, this.z + 0.5D, SPEED);
    }

    @Override
    public boolean continueExecuting() {
        return this.canRaid && this.tries >= -this.maxStay
            && this.tries <= GIVE_UP
            && this.isRipe(this.x, this.y, this.z);
    }

    @Override
    public void updateTask() {
        this.rabbit.getLookHelper()
            .setLookPosition(this.x + 0.5D, this.y + 1, this.z + 0.5D, 10, this.rabbit.getVerticalFaceSpeed());
        if (this.rabbit.getDistanceSq(this.x + 0.5D, this.y + 1.5D, this.z + 0.5D) >= 1) {
            if (++this.tries % REPEAT == 0) this.move();
            return;
        }
        World world = this.rabbit.worldObj;
        int age = world.getBlockMetadata(this.x, this.y + 1, this.z);
        world.playAuxSFX(2001, this.x, this.y + 1, this.z, Block.getIdFromBlock(Blocks.carrots));
        world.setBlockMetadataWithNotify(this.x, this.y + 1, this.z, age - 1, 2);
        this.rabbit.eatCarrot();
        this.canRaid = false;
        this.pause = 10;
    }
}
