package com.marrybye.retromcrenewed.modules.end.dragon;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.end.EndBlocks;

/**
 * EnderDragon of 26.4. It replaces the dragon of 1.7.10 in the list of entities, so it is saved under the same name and
 * other mods still find an EntityDragon.
 */
public class EntityModernDragon extends EntityDragon {

    private static final int DATA_PHASE = 16;
    private static final String PHASE_KEY = "DragonPhase";
    private static final String DEATH_TIME_KEY = "DragonDeathTime";
    private static final String SITTING_DAMAGE_KEY = "sitting_damage_received";
    private static final int DYING_TIME = 200;
    private static final int XP = 500;
    private static final int XP_OF_FIRST = 12000;
    /** Part of the health the dragon loses on the podium before it flies away. */
    private static final float SITTING_DAMAGE = 0.25F;
    private static final double CRYSTAL_RANGE = 32;
    private static final double DESTROYER_RANGE = 64;
    private static final float DEGREES = (float) Math.PI / 180;
    /** The tag dragon_immune; the dragon does not destroy these either. */
    private static final String[] IMMUNE = { "crying_obsidian", "respawn_anchor", "reinforced_deepslate", "barrier",
        "jigsaw", "structure_block" };

    private static Set<Block> immune;

    public final EntityDragonPart neck = new EntityDragonPart(this, "neck", 3, 3);
    /** How fast it turns: yRotA. */
    float turn;
    private final DragonPhase[] phases = DragonPhase.create(this);
    private DragonPhase phase = this.phases[DragonPhase.HOVERING];
    private int phaseId = DragonPhase.HOVERING;
    private int growlTime = 100;
    private float sittingDamage;
    private DamageSource lastSource = DamageSource.generic;
    private int[][] points;

    public EntityModernDragon(World world) {
        super(world);
        this.dragonPartArray = new EntityDragonPart[] { this.dragonPartHead, this.neck, this.dragonPartBody,
            this.dragonPartTail1, this.dragonPartTail2, this.dragonPartTail3, this.dragonPartWing1,
            this.dragonPartWing2 };
        setSize(this.dragonPartHead, 1, 1);
        setSize(this.dragonPartBody, 5, 3);
        setSize(this.dragonPartTail1, 2, 2);
        setSize(this.dragonPartTail2, 2, 2);
        setSize(this.dragonPartTail3, 2, 2);
        setSize(this.dragonPartWing1, 4, 2);
        setSize(this.dragonPartWing2, 4, 2);
    }

    private static void setSize(EntityDragonPart part, float width, float height) {
        part.width = width;
        part.height = height;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_PHASE, (byte) DragonPhase.HOVERING);
    }

    DragonPhase getPhase(int id) {
        return this.phases[id];
    }

    DragonPhase setPhase(int id) {
        if (this.phaseId != id) {
            this.phase.end();
            this.phaseId = id;
            this.phase = this.phases[id];
            if (!this.worldObj.isRemote) this.dataWatcher.updateObject(DATA_PHASE, (byte) id);
            this.phase.begin();
        }
        return this.phase;
    }

    DragonFight getFight() {
        DragonFight fight = DragonFight.get(this.worldObj);
        return fight != null && fight.isDragon(this) ? fight : null;
    }

    int countCrystals() {
        DragonFight fight = this.getFight();
        return fight == null ? 0 : fight.countCrystals();
    }

    int getPodiumHeight() {
        return this.worldObj.getTopSolidOrLiquidBlock(0, 0);
    }

    float getHorizontalSpeed() {
        return MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
    }

    double getHeadMiddle() {
        return this.dragonPartHead.posY + this.dragonPartHead.height / 2;
    }

    Vec3 getDirection(float pitch) {
        float yaw = this.rotationYaw * DEGREES;
        float down = pitch * DEGREES;
        float across = MathHelper.cos(down);
        return Vec3
            .createVectorHelper(-MathHelper.sin(yaw) * across, -MathHelper.sin(down), MathHelper.cos(yaw) * across);
    }

    /** getHeadLookVector: backwards and upwards, as the model of the dragon is turned round. */
    Vec3 getHeadDirection() {
        if (this.isLandingOrTakingOff()) return this.getDirection(-6 / this.getPodiumDistance() * 1.5F * 5);
        return this.getDirection(this.phase.isSitting() ? -45 : 0);
    }

    private boolean isLandingOrTakingOff() {
        return this.phaseId == DragonPhase.LANDING || this.phaseId == DragonPhase.TAKEOFF;
    }

    private float getPodiumDistance() {
        double distance = this.getDistance(0.5D, this.getPodiumHeight() + 0.5D, 0.5D);
        return Math.max((float) distance / 4, 1);
    }

    /** How far a part of the neck is bent down, getHeadPartYOffset; the head is part 6. */
    public float getNeckBend(int part, double bodyY, double partY) {
        if (this.isLandingOrTakingOff()) return part / this.getPodiumDistance();
        if (this.phase.isSitting()) return part;
        return part == 6 ? 0 : (float) (partY - bodyY);
    }

    int findClosestPoint() {
        if (this.points == null) this.points = DragonPath.createPoints(this.worldObj);
        return this.findClosestPoint(this.posX, this.posY, this.posZ);
    }

    int findClosestPoint(double x, double y, double z) {
        if (this.points == null) this.points = DragonPath.createPoints(this.worldObj);
        return DragonPath.findClosest(this.points, this.getFirstPoint(), x, y, z);
    }

    DragonPath findPath(int from, int to, int[] last) {
        return DragonPath.find(this.points, this.getFirstPoint(), from, to, last);
    }

    /** Without crystals the dragon stays inside the ring of pillars. */
    private int getFirstPoint() {
        return this.countCrystals() == 0 ? DragonPath.OUTER_RING : 0;
    }

    static boolean canAttack(EntityPlayer player) {
        return player.isEntityAlive() && !player.capabilities.disableDamage
            && player.worldObj.difficultySetting != EnumDifficulty.PEACEFUL;
    }

    EntityPlayer findPlayer(double x, double y, double z, double range, boolean seen) {
        EntityPlayer nearest = null;
        double best = range == Double.MAX_VALUE ? range : range * range;
        for (Object object : this.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) object;
            double distance = player.getDistanceSq(x, y, z);
            if (distance >= best || !canAttack(player) || seen && !this.canEntityBeSeen(player)) continue;
            best = distance;
            nearest = player;
        }
        return nearest;
    }

    void growl() {
        this.worldObj.playSound(
            this.posX,
            this.posY,
            this.posZ,
            "mob.enderdragon.growl",
            2.5F,
            0.8F + this.rand.nextFloat() * 0.3F,
            false);
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    public void onLivingUpdate() {
        if (this.worldObj.isRemote) this.tickSounds();
        this.prevAnimTime = this.animTime;
        if (this.getHealth() <= 0) {
            this.worldObj.spawnParticle(
                "largeexplode",
                this.posX + (this.rand.nextFloat() - 0.5F) * 8,
                this.posY + 2 + (this.rand.nextFloat() - 0.5F) * 4,
                this.posZ + (this.rand.nextFloat() - 0.5F) * 8,
                0,
                0,
                0);
            return;
        }
        this.tickCrystal();
        float flap = 0.2F / (this.getHorizontalSpeed() * 10 + 1) * (float) Math.pow(2, this.motionY);
        this.animTime += this.phase.isSitting() ? 0.1F : this.slowed ? flap * 0.5F : flap;
        this.rotationYaw = MathHelper.wrapAngleTo180_float(this.rotationYaw);
        this.recordFlight();
        if (this.worldObj.isRemote) {
            this.interpolate();
            this.phase.tickOnClient();
        } else this.fly();
        this.renderYawOffset = this.rotationYaw;
        this.moveParts();
        if (this.worldObj.isRemote) return;
        this.slowed = this.breakBlocks(this.dragonPartHead.boundingBox) | this.breakBlocks(this.neck.boundingBox)
            | this.breakBlocks(this.dragonPartBody.boundingBox);
        DragonFight fight = this.getFight();
        if (fight != null) fight.onDragonSeen();
    }

    private void tickSounds() {
        this.setPhase(MathHelper.clamp_int(this.dataWatcher.getWatchableObjectByte(DATA_PHASE), 0, 10));
        float now = MathHelper.cos(this.animTime * (float) Math.PI * 2);
        float before = MathHelper.cos(this.prevAnimTime * (float) Math.PI * 2);
        if (before <= -0.3F && now >= -0.3F) {
            this.worldObj.playSound(
                this.posX,
                this.posY,
                this.posZ,
                "mob.enderdragon.wings",
                5,
                0.8F + this.rand.nextFloat() * 0.3F,
                false);
        }
        if (this.getHealth() > 0 && !this.phase.isSitting() && --this.growlTime < 0) {
            this.growl();
            this.growlTime = 200 + this.rand.nextInt(200);
        }
    }

    private void recordFlight() {
        if (this.ringBufferIndex < 0) {
            for (double[] entry : this.ringBuffer) {
                entry[0] = this.rotationYaw;
                entry[1] = this.posY;
            }
        }
        this.ringBufferIndex = (this.ringBufferIndex + 1) % this.ringBuffer.length;
        this.ringBuffer[this.ringBufferIndex][0] = this.rotationYaw;
        this.ringBuffer[this.ringBufferIndex][1] = this.posY;
    }

    private void interpolate() {
        if (this.newPosRotationIncrements <= 0) return;
        double x = this.posX + (this.newPosX - this.posX) / this.newPosRotationIncrements;
        double y = this.posY + (this.newPosY - this.posY) / this.newPosRotationIncrements;
        double z = this.posZ + (this.newPosZ - this.posZ) / this.newPosRotationIncrements;
        this.rotationYaw += MathHelper.wrapAngleTo180_double(this.newRotationYaw - this.rotationYaw)
            / this.newPosRotationIncrements;
        this.rotationPitch += (this.newRotationPitch - this.rotationPitch) / this.newPosRotationIncrements;
        --this.newPosRotationIncrements;
        this.setPosition(x, y, z);
        this.setRotation(this.rotationYaw, this.rotationPitch);
    }

    private void fly() {
        DragonPhase before = this.phase;
        before.tickOnServer();
        if (this.phase != before) this.phase.tickOnServer();
        Vec3 target = this.phase.target;
        if (target == null) return;
        double x = target.xCoord - this.posX;
        double y = target.yCoord - this.posY;
        double z = target.zCoord - this.posZ;
        double distance = x * x + y * y + z * z;
        double across = Math.sqrt(x * x + z * z);
        float max = this.phase.getSpeed();
        double climb = across > 0 ? MathHelper.clamp_double(y / across, -max, max) : y;
        this.motionY += climb * 0.1D;
        this.rotationYaw = MathHelper.wrapAngleTo180_float(this.rotationYaw);
        Vec3 aim = Vec3.createVectorHelper(x, y, z)
            .normalize();
        Vec3 look = Vec3
            .createVectorHelper(
                MathHelper.sin(this.rotationYaw * DEGREES),
                this.motionY,
                -MathHelper.cos(this.rotationYaw * DEGREES))
            .normalize();
        float straight = Math.max(((float) look.dotProduct(aim) + 0.5F) / 1.5F, 0);
        if (Math.abs(x) > 1.0E-5D || Math.abs(z) > 1.0E-5D) {
            float yaw = 180 - (float) Math.toDegrees(Math.atan2(x, z)) - this.rotationYaw;
            this.turn = this.turn * 0.8F
                + MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw), -50, 50) * this.phase.getTurnSpeed();
            this.rotationYaw += this.turn * 0.1F;
        }
        float near = (float) (2 / (distance + 1));
        this.moveFlying(0, -1, 0.06F * (straight * near + 1 - near));
        double slow = this.slowed ? 0.8D : 1;
        this.moveEntity(this.motionX * slow, this.motionY * slow, this.motionZ * slow);
        Vec3 way = Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ)
            .normalize();
        double slide = 0.8D + 0.15D * (way.dotProduct(look) + 1) / 2;
        this.motionX *= slide;
        this.motionY *= 0.91D;
        this.motionZ *= slide;
    }

    private void moveParts() {
        double[] middle = this.getMovementOffsets(5, 1);
        float tilt = (float) (middle[1] - this.getMovementOffsets(10, 1)[1]) * 10 * DEGREES;
        float across = MathHelper.cos(tilt);
        float down = MathHelper.sin(tilt);
        float yaw = this.rotationYaw * DEGREES;
        float sin = MathHelper.sin(yaw);
        float cos = MathHelper.cos(yaw);
        this.movePart(this.dragonPartBody, sin * 0.5F, 0, -cos * 0.5F);
        this.movePart(this.dragonPartWing1, cos * 4.5F, 2, sin * 4.5F);
        this.movePart(this.dragonPartWing2, cos * -4.5F, 2, sin * -4.5F);
        if (!this.worldObj.isRemote && this.hurtTime == 0) {
            this.pushAway(this.dragonPartWing1);
            this.pushAway(this.dragonPartWing2);
            this.bite(this.dragonPartHead);
            this.bite(this.neck);
        }
        float headSin = MathHelper.sin(yaw - this.turn * 0.01F);
        float headCos = MathHelper.cos(yaw - this.turn * 0.01F);
        double headY = this.phase.isSitting() ? -1 : middle[1] - this.getMovementOffsets(0, 1)[1];
        this.movePart(this.dragonPartHead, headSin * 6.5F * across, headY + down * 6.5F, -headCos * 6.5F * across);
        this.movePart(this.neck, headSin * 5.5F * across, headY + down * 5.5F, -headCos * 5.5F * across);
        EntityDragonPart[] tail = { this.dragonPartTail1, this.dragonPartTail2, this.dragonPartTail3 };
        for (int i = 0; i < tail.length; i++) {
            double[] offsets = this.getMovementOffsets(12 + i * 2, 1);
            float angle = yaw + (float) MathHelper.wrapAngleTo180_double(offsets[0] - middle[0]) * DEGREES;
            float length = (i + 1) * 2;
            this.movePart(
                tail[i],
                -(sin * 1.5F + MathHelper.sin(angle) * length) * across,
                offsets[1] - middle[1] - (length + 1.5F) * down + 1.5D,
                (cos * 1.5F + MathHelper.cos(angle) * length) * across);
        }
    }

    private void movePart(EntityDragonPart part, double x, double y, double z) {
        part.onUpdate();
        part.setLocationAndAngles(this.posX + x, this.posY + y, this.posZ + z, 0, 0);
    }

    private List<?> findVictims(AxisAlignedBB box) {
        return this.worldObj.selectEntitiesWithinAABB(
            EntityLivingBase.class,
            box,
            entity -> entity != this && !(entity instanceof EntityPlayer player && player.capabilities.disableDamage));
    }

    private void pushAway(EntityDragonPart wing) {
        AxisAlignedBB body = this.dragonPartBody.boundingBox;
        double middleX = (body.minX + body.maxX) / 2;
        double middleZ = (body.minZ + body.maxZ) / 2;
        for (Object object : this.findVictims(
            wing.boundingBox.expand(4, 2, 4)
                .offset(0, -2, 0))) {
            EntityLivingBase entity = (EntityLivingBase) object;
            double x = entity.posX - middleX;
            double z = entity.posZ - middleZ;
            double distance = Math.max(x * x + z * z, 0.1D);
            entity.addVelocity(x / distance * 4, 0.2D, z / distance * 4);
            entity.velocityChanged = true;
            if (!this.phase.isSitting() && entity.func_142015_aE() < entity.ticksExisted - 2)
                entity.attackEntityFrom(DamageSource.causeMobDamage(this), 5);
        }
    }

    private void bite(EntityDragonPart part) {
        for (Object entity : this.findVictims(part.boundingBox.expand(1, 1, 1)))
            ((EntityLivingBase) entity).attackEntityFrom(DamageSource.causeMobDamage(this), 10);
    }

    private void tickCrystal() {
        if (this.healingEnderCrystal != null) {
            if (this.healingEnderCrystal.isDead) this.healingEnderCrystal = null;
            else if (this.ticksExisted % 10 == 0 && this.getHealth() < this.getMaxHealth())
                this.setHealth(this.getHealth() + 1);
        }
        if (this.rand.nextInt(10) == 0) {
            this.healingEnderCrystal = (EntityEnderCrystal) this.worldObj.findNearestEntityWithinAABB(
                EntityEnderCrystal.class,
                this.boundingBox.expand(CRYSTAL_RANGE, CRYSTAL_RANGE, CRYSTAL_RANGE),
                this);
        }
    }

    void onCrystalDestroyed(EntityEnderCrystal crystal, DamageSource source) {
        EntityPlayer player = source.getEntity() instanceof EntityPlayer destroyer ? destroyer
            : this.findPlayer(crystal.posX, crystal.posY, crystal.posZ, DESTROYER_RANGE, false);
        if (crystal == this.healingEnderCrystal) {
            DamageSource explosion = player == null ? new DamageSource("explosion")
                : new EntityDamageSource("explosion.player", player);
            this.attackEntityFromPart(this.dragonPartHead, explosion.setExplosion(), 10);
        }
        this.phase.onCrystalDestroyed(player);
    }

    private static boolean isImmune(Block block) {
        if (immune == null) {
            immune = new HashSet<>();
            for (String name : IMMUNE) immune.add(ModernBlocks.findBlock(name));
            immune.add(Blocks.end_portal);
            immune.add(Blocks.end_portal_frame);
            immune.add(Blocks.command_block);
            immune.add(Blocks.iron_bars);
            immune.add(EndBlocks.endGateway);
            immune.remove(null);
        }
        return immune.contains(block);
    }

    /** @return whether something is in the way that cannot be broken */
    private boolean breakBlocks(AxisAlignedBB box) {
        int fromX = MathHelper.floor_double(box.minX);
        int fromY = Math.max(MathHelper.floor_double(box.minY), 0);
        int fromZ = MathHelper.floor_double(box.minZ);
        int toX = MathHelper.floor_double(box.maxX);
        int toY = MathHelper.floor_double(box.maxY);
        int toZ = MathHelper.floor_double(box.maxZ);
        boolean griefing = this.worldObj.getGameRules()
            .getGameRuleBooleanValue("mobGriefing");
        boolean stopped = false;
        boolean broken = false;
        for (int x = fromX; x <= toX; x++) {
            for (int y = fromY; y <= toY; y++) {
                for (int z = fromZ; z <= toZ; z++) {
                    Block block = this.worldObj.getBlock(x, y, z);
                    if (block.isAir(this.worldObj, x, y, z) || block == Blocks.fire) continue;
                    if (griefing && !isImmune(block) && block.canEntityDestroy(this.worldObj, x, y, z, this))
                        broken |= this.worldObj.setBlockToAir(x, y, z);
                    else stopped = true;
                }
            }
        }
        if (broken) {
            ((WorldServer) this.worldObj).func_147487_a(
                "largeexplode",
                fromX + this.rand.nextInt(toX - fromX + 1) + 0.5D,
                fromY + this.rand.nextInt(toY - fromY + 1) + 0.5D,
                fromZ + this.rand.nextInt(toZ - fromZ + 1) + 0.5D,
                1,
                0,
                0,
                0,
                0);
        }
        return stopped;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        return !this.worldObj.isRemote && this.attackEntityFromPart(this.dragonPartBody, source, damage);
    }

    @Override
    public boolean attackEntityFromPart(EntityDragonPart part, DamageSource source, float damage) {
        if (this.phaseId == DragonPhase.DYING) return false;
        damage = this.phase.reduceDamage(source, damage);
        if (part != this.dragonPartHead && part != this.neck) damage = damage / 4 + Math.min(damage, 1);
        if (damage < 0.01F) return false;
        if (!(source.getEntity() instanceof EntityPlayer) && !source.isExplosion()) return true;
        this.lastSource = source;
        float before = this.getHealth();
        this.func_82195_e(source, damage);
        if (!this.worldObj.isRemote && this.phase.isSitting()) {
            this.sittingDamage += before - this.getHealth();
            if (this.sittingDamage > SITTING_DAMAGE * this.getMaxHealth()) {
                this.sittingDamage = 0;
                this.setPhase(DragonPhase.TAKEOFF);
            }
        }
        return true;
    }

    /** In the air it does not die at once, but flies to the podium. */
    @Override
    protected void damageEntity(DamageSource source, float damage) {
        super.damageEntity(source, damage);
        if (this.getHealth() <= 0 && !this.phase.isSitting()) {
            this.setHealth(1);
            this.setPhase(DragonPhase.DYING);
        }
    }

    /** Other mods learn of the death by the event that this sends. */
    void die() {
        this.setHealth(0);
        this.onDeath(this.lastSource);
    }

    @Override
    public void knockBack(Entity attacker, float strength, double x, double z) {
        if (!this.phase.isSitting()) super.knockBack(attacker, strength, x, z);
    }

    @Override
    protected void onDeathUpdate() {
        DragonFight fight = this.worldObj.isRemote ? null : this.getFight();
        if (fight != null) fight.onDragonSeen();
        this.deathTicks++;
        if (this.deathTicks >= 180 && this.deathTicks <= DYING_TIME) {
            this.worldObj.spawnParticle(
                "hugeexplosion",
                this.posX + (this.rand.nextFloat() - 0.5F) * 8,
                this.posY + 2 + (this.rand.nextFloat() - 0.5F) * 4,
                this.posZ + (this.rand.nextFloat() - 0.5F) * 8,
                0,
                0,
                0);
        }
        this.moveEntity(0, 0.1D, 0);
        if (this.worldObj.isRemote) return;
        int xp = fight != null && !fight.wasKilledBefore() ? XP_OF_FIRST : XP;
        if (this.deathTicks == 1)
            this.worldObj.playBroadcastSound(1018, (int) this.posX, (int) this.posY, (int) this.posZ, 0);
        if (this.deathTicks > 150 && this.deathTicks % 5 == 0) this.dropXp(MathHelper.floor_float(xp * 0.08F));
        if (this.deathTicks < DYING_TIME) return;
        this.dropXp(MathHelper.floor_float(xp * 0.2F));
        if (fight != null) fight.onDragonKilled();
        this.setDead();
    }

    private void dropXp(int amount) {
        if (!this.worldObj.getGameRules()
            .getGameRuleBooleanValue("doMobLoot")) return;
        while (amount > 0) {
            int part = EntityXPOrb.getXPSplit(amount);
            amount -= part;
            this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, part));
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger(PHASE_KEY, this.phaseId);
        tag.setInteger(DEATH_TIME_KEY, this.deathTicks);
        tag.setFloat(SITTING_DAMAGE_KEY, this.sittingDamage);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey(PHASE_KEY)) this.setPhase(MathHelper.clamp_int(tag.getInteger(PHASE_KEY), 0, 10));
        this.deathTicks = tag.getInteger(DEATH_TIME_KEY);
        this.sittingDamage = tag.getFloat(SITTING_DAMAGE_KEY);
    }
}
