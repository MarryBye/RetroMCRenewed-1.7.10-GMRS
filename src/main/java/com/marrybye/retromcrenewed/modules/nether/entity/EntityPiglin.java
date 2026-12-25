package com.marrybye.retromcrenewed.modules.nether.entity;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import com.marrybye.retromcrenewed.modules.spears.EntityAISpearUse;
import com.marrybye.retromcrenewed.modules.spears.SpearsConfig;
import com.marrybye.retromcrenewed.modules.spears.SpearsModule;
import com.marrybye.retromcrenewed.modules.village.ai.EntityAICrossbowAttack;
import com.marrybye.retromcrenewed.modules.village.ai.ICrossbowMob;
import com.marrybye.retromcrenewed.modules.village.item.CrossbowShooting;
import com.marrybye.retromcrenewed.modules.village.item.VillageItems;

/**
 * Piglin and PiglinAi of 26.4. The memories of its brain are fields with a time here, its activities are found in the
 * same order.
 */
public class EntityPiglin extends EntityAbstractPiglin implements ICrossbowMob {

    private enum Activity {
        ADMIRE,
        FIGHT,
        AVOID,
        CELEBRATE,
        IDLE
    }

    private static final int DATA_OFFHAND = 17;
    private static final UUID BABY_SPEED = UUID.fromString("766bfa64-11f3-11ea-8d71-362b9e155667");
    private static final AttributeModifier BABY_BOOST = new AttributeModifier(BABY_SPEED, "Baby speed boost", 0.2D, 1)
        .setSaved(false);
    private static final float ARROW_POWER = 1.6F;
    private static final int ADMIRE_TICKS = 119;
    private static final int CELEBRATE_TICKS = 300;
    private static final int EAT_TICKS = 200;
    private static final int ITEM_DISTANCE = 9;
    private static final int GIVE_UP_TICKS = 200;
    private static final int INVENTORY = 8;
    private static final int REPELLENT_REACH = 8;
    private static final int REPELLENT_HEIGHT = 4;

    private final ItemStack[] inventory = new ItemStack[INVENTORY];
    private boolean cannotHunt;
    private Activity activity = Activity.IDLE;
    private int chargeTicks;

    private int admiring;
    private int admiringDisabled;
    private int reachingItem;
    private int huntedRecently;
    private int ateRecently;
    private EntityLivingBase avoided;
    private int avoiding;
    private int celebrating;
    private Vec3 feast;
    private int[] repellent;

    public EntityPiglin(World world) {
        super(world);
        this.experienceValue = 5;
        this.huntedRecently = seconds(30, 120);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new Admire());
        this.tasks.addTask(2, new Flee());
        this.tasks.addTask(2, new EntityAISpearUse(this, 1, 10, 2) {

            @Override
            public boolean shouldExecute() {
                return EntityPiglin.this.canFight() && super.shouldExecute();
            }

            @Override
            public boolean continueExecuting() {
                return EntityPiglin.this.canFight() && super.continueExecuting();
            }
        });
        this.tasks.addTask(3, new EntityAICrossbowAttack(this, 1, 8) {

            @Override
            public boolean shouldExecute() {
                return EntityPiglin.this.canFight() && super.shouldExecute();
            }

            @Override
            public boolean continueExecuting() {
                return this.shouldExecute();
            }
        });
        this.tasks.addTask(4, new AvoidRepellent());
        this.tasks.addTask(5, new Celebrate());
        this.tasks.addTask(8, new EntityAIWander(this, 0.6D));
        this.tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
        this.tasks.addTask(9, new EntityAIWatchClosest(this, EntityPiglin.class, 8));
        this.tasks.addTask(10, new EntityAILookIdle(this));
    }

    private int seconds(int min, int max) {
        return 20 * (min + this.rand.nextInt(max - min + 1));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(16);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(5);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObjectByDataType(DATA_OFFHAND, 5);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        if (this.rand.nextFloat() < 0.2F) this.setChild(true);
        else {
            this.setCurrentItemOrArmor(0, this.createWeapon());
            this.wearRandomArmor();
        }
        return super.onSpawnWithEgg(data);
    }

    private ItemStack createWeapon() {
        if (this.rand.nextBoolean()) return VillageItems.createCrossbow(1);
        boolean spear = SpearsConfig.mobsWithSpears && this.rand.nextInt(10) == 0;
        return new ItemStack(spear ? SpearsModule.golden : Items.golden_sword);
    }

    /** Also for the piglins of bastions. */
    public void wearRandomArmor() {
        this.maybeWear(4, Items.golden_helmet);
        this.maybeWear(3, Items.golden_chestplate);
        this.maybeWear(2, Items.golden_leggings);
        this.maybeWear(1, Items.golden_boots);
    }

    private void maybeWear(int slot, ItemArmor armor) {
        if (this.rand.nextFloat() < 0.1F) this.setCurrentItemOrArmor(slot, new ItemStack(armor));
    }

    // Looks

    @Override
    public boolean isChild() {
        return this.hasState(BABY);
    }

    public void setChild(boolean child) {
        this.setState(BABY, child);
        if (!this.worldObj.isRemote) {
            IAttributeInstance speed = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
            speed.removeModifier(BABY_BOOST);
            if (child) speed.applyModifier(BABY_BOOST);
        }
    }

    @Override
    public void onLivingUpdate() {
        float width = this.isChild() ? 0.49F : 0.6F;
        if (this.width != width) this.setSize(width, this.isChild() ? 0.98F : 1.95F);
        super.onLivingUpdate();
        this.chargeTicks = this.hasState(CHARGING) ? this.chargeTicks + 1 : 0;
    }

    /** Ticks since the crossbow is being drawn, for the arms. */
    public int getChargeTicks() {
        return this.chargeTicks;
    }

    public ItemStack getOffhandItem() {
        return this.dataWatcher.getWatchableObjectItemStack(DATA_OFFHAND);
    }

    private void setOffhandItem(ItemStack stack) {
        this.dataWatcher.updateObject(DATA_OFFHAND, stack);
        this.dataWatcher.setObjectWatched(DATA_OFFHAND);
    }

    @Override
    public ArmPose getArmPose() {
        if (this.hasState(DANCING)) return ArmPose.DANCING;
        if (PiglinItems.isLoved(this.getOffhandItem())) return ArmPose.ADMIRING;
        ItemStack held = this.getHeldItem();
        if (this.isAggressive() && held != null && !VillageItems.isCrossbow(held)) return ArmPose.ATTACKING;
        if (this.hasState(CHARGING)) return ArmPose.CROSSBOW_CHARGE;
        return VillageItems.isCrossbow(held) && CrossbowShooting.isCharged(held) ? ArmPose.CROSSBOW_HOLD
            : ArmPose.DEFAULT;
    }

    // Fighting

    /** The state follows from the target. */
    @Override
    public void setAggressive(boolean aggressive) {}

    @Override
    public void setChargingCrossbow(boolean charging) {
        this.setState(CHARGING, charging);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float power) {
        CrossbowShooting.shootAt(this, this.getHeldItem(), target, ARROW_POWER);
        this.entityAge = 0;
    }

    @Override
    protected boolean fightsWithHands() {
        return !VillageItems.isCrossbow(this.getHeldItem());
    }

    @Override
    protected boolean canFight() {
        return this.activity == Activity.FIGHT;
    }

    @Override
    protected boolean canHunt() {
        return !this.cannotHunt;
    }

    private EntityLivingBase findZombified() {
        return Surroundings.nearest(this, EntityLivingBase.class, EntityAbstractPiglin::isZombified);
    }

    @Override
    protected EntityLivingBase findTarget() {
        if (this.isChild()) return null;
        EntityLivingBase zombified = this.findZombified();
        if (zombified != null && this.getDistanceSqToEntity(zombified) < 36) return null;
        if (this.getEnemy() != null) return this.getEnemy();
        EntityLivingBase nemesis = Surroundings.nearest(this, EntityLivingBase.class, EntityPiglinBrute::isNemesis);
        return nemesis != null ? nemesis : Surroundings.nearestPlayer(this, player -> !PiglinItems.wearsGold(player));
    }

    private boolean areHoglinsMore() {
        int piglins = Surroundings.find(this, EntityAbstractPiglin.class, true, piglin -> !piglin.isChild())
            .size() + 1;
        return Surroundings.find(this, EntityHoglin.class, true, hoglin -> !hoglin.isChild())
            .size() > piglins;
    }

    private void avoid(EntityLivingBase enemy, int ticks) {
        this.avoided = enemy;
        this.avoiding = ticks;
    }

    /** setAvoidTargetAndDontHuntForAWhile. */
    private void retreatFrom(EntityLivingBase enemy) {
        EntityLivingBase nearest = Surroundings.nearer(this, this.avoided, enemy);
        this.forgetEnemy();
        this.setAttackTarget(null);
        this.avoid(Surroundings.nearer(this, nearest, enemy), this.seconds(5, 20));
        this.huntedRecently = this.seconds(30, 120);
    }

    @Override
    protected void onHurtBy(EntityLivingBase attacker) {
        if (attacker instanceof EntityPiglin) return;
        if (this.getOffhandItem() != null) this.stopHolding(false);
        this.celebrating = 0;
        this.admiring = 0;
        if (isPlayer(attacker)) this.admiringDisabled = 400;
        if (this.avoided != null && this.avoided.getClass() != attacker.getClass()) this.avoided = null;
        if (this.isChild()) {
            this.avoid(attacker, 100);
            if (Surroundings.canAttack(attacker)) this.callOthers(attacker);
        } else if (attacker instanceof EntityHoglin && this.areHoglinsMore()) {
            this.retreatFrom(attacker);
            for (EntityPiglin piglin : Surroundings.find(this, EntityPiglin.class, true, other -> !other.isChild()))
                piglin.retreatFrom(attacker);
        } else if (this.activity != Activity.AVOID) this.retaliate(attacker);
    }

    /** angerNearbyPiglins: somebody breaks gold or opens a chest. */
    public static void anger(EntityPlayer player, boolean onlyWhoSee) {
        if (!Surroundings.canAttack(player)) return;
        for (Object object : player.worldObj
            .getEntitiesWithinAABB(EntityPiglin.class, player.boundingBox.expand(16, 16, 16))) {
            EntityPiglin piglin = (EntityPiglin) object;
            if (piglin.activity == Activity.IDLE && (!onlyWhoSee || piglin.canEntityBeSeen(player)))
                piglin.setAngryAt(player);
        }
    }

    // Thinking

    private static int countDown(int ticks) {
        return ticks > 0 ? ticks - 1 : 0;
    }

    @Override
    protected void updateAITick() {
        this.admiring = countDown(this.admiring);
        this.admiringDisabled = countDown(this.admiringDisabled);
        this.huntedRecently = countDown(this.huntedRecently);
        this.ateRecently = countDown(this.ateRecently);
        this.avoiding = countDown(this.avoiding);
        this.celebrating = countDown(this.celebrating);
        if (this.avoiding == 0) this.avoided = null;
        super.updateAITick();
        if (this.isDead) return;
        if (this.admiring == 0 && this.getOffhandItem() != null) this.stopHolding(true);
        this.pickUpItems();
        this.updateActivity();
    }

    @Override
    protected void think() {
        EntityLivingBase old = this.getAttackTarget();
        if (old instanceof EntityHoglin && !old.isEntityAlive()) this.onHoglinKilled(old);
        this.avoidOthers();
        super.think();
        this.maybeHunt();
        this.repellent = this.findRepellent();
        EntityItem item = this.findWantedItem();
        if (this.admiring == 0 && this.admiringDisabled == 0
            && this.getOffhandItem() == null
            && item != null
            && PiglinItems.isLoved(item.getEntityItem())) {
            this.admiring = ADMIRE_TICKS;
            this.reachingItem = 0;
        }
    }

    private void onHoglinKilled(EntityLivingBase hoglin) {
        this.huntedRecently = this.seconds(30, 120);
        this.celebrating = CELEBRATE_TICKS;
        this.feast = Vec3.createVectorHelper(hoglin.posX, hoglin.posY, hoglin.posZ);
        // The random of the world gives all piglins of a hunt the same answer, as in 26.4.
        this.setState(DANCING, new Random(this.worldObj.getTotalWorldTime() / 5).nextFloat() < 0.1F);
    }

    /** babyAvoidNemesis, avoidZombified and wantsToStopFleeing. */
    private void avoidOthers() {
        EntityLivingBase zombified = this.findZombified();
        if (zombified != null && this.getDistanceSqToEntity(zombified) < 36) this.avoid(zombified, this.seconds(5, 7));
        else if (this.isChild()) {
            EntityLivingBase nemesis = Surroundings.nearest(this, EntityLivingBase.class, EntityPiglinBrute::isNemesis);
            if (nemesis != null) this.avoid(nemesis, this.seconds(5, 7));
        } else if (this.avoided instanceof EntityHoglin && !this.areHoglinsMore()) this.avoided = null;
        if (this.avoided != null && !this.avoided.isEntityAlive()) this.avoided = null;
    }

    private void maybeHunt() {
        if (this.activity != Activity.IDLE || this.isChild() || !this.canHunt() || this.huntedRecently > 0) return;
        EntityHoglin prey = Surroundings.nearest(this, EntityHoglin.class, EntityHoglin::canBeHunted);
        if (prey == null) return;
        List<EntityPiglin> friends = Surroundings.find(this, EntityPiglin.class, true, piglin -> !piglin.isChild());
        for (EntityPiglin friend : friends) if (friend.huntedRecently > 0) return;
        this.setAngryAt(prey);
        this.huntedRecently = this.seconds(30, 120);
        this.callOthers(prey);
        for (EntityPiglin friend : friends) friend.huntedRecently = this.seconds(30, 120);
    }

    private void updateActivity() {
        Activity next = this.admiring > 0 ? Activity.ADMIRE
            : this.getAttackTarget() != null ? Activity.FIGHT
                : this.avoided != null ? Activity.AVOID : this.celebrating > 0 ? Activity.CELEBRATE : Activity.IDLE;
        if (next != Activity.CELEBRATE && this.celebrating == 0) this.setState(DANCING, false);
        if (next == this.activity) return;
        this.activity = next;
        String sound = this.getLivingSound();
        if (sound != null) this.playSound(sound, this.getSoundVolume(), this.getSoundPitch());
    }

    // Items

    private EntityItem findWantedItem() {
        EntityItem nearest = null;
        for (Object object : this.worldObj
            .getEntitiesWithinAABB(EntityItem.class, this.boundingBox.expand(ITEM_DISTANCE, 4, ITEM_DISTANCE))) {
            EntityItem item = (EntityItem) object;
            if (!item.isDead && this.wants(item.getEntityItem())
                && this.canEntityBeSeen(item)
                && (nearest == null || this.getDistanceSqToEntity(item) < this.getDistanceSqToEntity(nearest)))
                nearest = item;
        }
        return nearest;
    }

    private void pickUpItems() {
        if (!this.worldObj.getGameRules()
            .getGameRuleBooleanValue("mobGriefing")) return;
        for (Object object : this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.boundingBox.expand(1, 0, 1))) {
            EntityItem item = (EntityItem) object;
            if (item.isDead || item.delayBeforeCanPickup > 0 || !this.wants(item.getEntityItem())) continue;
            ItemStack stack = item.getEntityItem();
            boolean nuggets = stack.getItem() == Items.gold_nugget;
            this.onItemPickup(item, nuggets ? stack.stackSize : 1);
            ItemStack taken = stack.splitStack(nuggets ? stack.stackSize : 1);
            if (stack.stackSize <= 0) item.setDead();
            this.take(taken);
        }
    }

    /** PiglinAi.wantsToPickup. */
    private boolean wants(ItemStack stack) {
        if (stack == null || PiglinItems.isRepellent(stack)
            || this.isChild() && stack.getItem() == Items.leather
            || this.admiringDisabled > 0 && this.getAttackTarget() != null) return false;
        if (PiglinItems.isCurrency(stack)) return this.getOffhandItem() == null;
        if (stack.getItem() == Items.gold_nugget) return this.hasSpace(stack);
        if (PiglinItems.isFood(stack)) return this.ateRecently == 0 && this.hasSpace(stack);
        if (PiglinItems.isLoved(stack)) return this.getOffhandItem() == null && this.hasSpace(stack);
        return this.isBetter(stack);
    }

    private void take(ItemStack stack) {
        this.getNavigator()
            .clearPathEntity();
        if (PiglinItems.isLoved(stack)) this.admire(stack);
        else if (PiglinItems.isFood(stack) && this.ateRecently == 0) this.ateRecently = EAT_TICKS;
        else if (!this.equip(stack)) this.store(stack);
    }

    private void admire(ItemStack stack) {
        if (this.getOffhandItem() != null) this.entityDropItem(this.getOffhandItem(), 0);
        this.setOffhandItem(stack);
        if (!PiglinItems.isCurrency(stack)) this.func_110163_bv();
        this.admiring = ADMIRE_TICKS;
    }

    /** stopHoldingOffHandItem. */
    private void stopHolding(boolean barters) {
        ItemStack stack = this.getOffhandItem();
        this.setOffhandItem(null);
        if (this.isChild()) {
            if (this.equip(stack)) return;
            ItemStack held = this.getHeldItem();
            if (PiglinItems.isLoved(held)) this.store(held);
            else if (held != null) this.throwItems(Collections.singletonList(held));
            this.keep(0, stack);
        } else if (PiglinItems.isCurrency(stack)) {
            if (barters) this.throwItems(PiglinItems.barter(this.rand));
        } else if (!this.equip(stack)) this.store(stack);
    }

    private static int getSlot(ItemStack stack) {
        return stack.getItem() instanceof ItemArmor armor ? 4 - armor.armorType : 0;
    }

    private boolean isPreferred(ItemStack stack) {
        return PiglinItems.isLoved(stack) || !this.isChild() && VillageItems.isCrossbow(stack);
    }

    /** canReplaceCurrentItem. */
    private boolean isBetter(ItemStack stack) {
        int slot = getSlot(stack);
        ItemStack worn = this.getEquipmentInSlot(slot);
        if (this.isPreferred(stack) != this.isPreferred(worn)) return this.isPreferred(stack);
        if (stack.getItem() instanceof ItemArmor armor) return !(worn != null && worn.getItem() instanceof ItemArmor old
            && old.damageReduceAmount >= armor.damageReduceAmount);
        return stack.getItem() instanceof ItemSword sword && !VillageItems.isCrossbow(worn)
            && !(worn != null && worn.getItem() instanceof ItemSword old
                && old.func_150931_i() >= sword.func_150931_i());
    }

    private boolean equip(ItemStack stack) {
        if (!this.isBetter(stack)) return false;
        int slot = getSlot(stack);
        ItemStack old = this.getEquipmentInSlot(slot);
        if (old != null && this.rand.nextFloat() - 0.1F < this.equipmentDropChances[slot]) this.entityDropItem(old, 0);
        this.keep(slot, stack);
        return true;
    }

    /** It drops for sure. */
    private void keep(int slot, ItemStack stack) {
        this.setCurrentItemOrArmor(slot, stack);
        this.equipmentDropChances[slot] = 2;
        this.func_110163_bv();
    }

    private boolean hasSpace(ItemStack stack) {
        for (ItemStack other : this.inventory) {
            if (other == null || other.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(other, stack)
                && other.stackSize < other.getMaxStackSize()) return true;
        }
        return false;
    }

    private void store(ItemStack stack) {
        for (int slot = 0; slot < INVENTORY && stack.stackSize > 0; ++slot) {
            ItemStack other = this.inventory[slot];
            if (other == null) {
                this.inventory[slot] = stack;
                return;
            }
            if (!other.isItemEqual(stack) || !ItemStack.areItemStackTagsEqual(other, stack)) continue;
            int moved = Math.min(stack.stackSize, other.getMaxStackSize() - other.stackSize);
            other.stackSize += moved;
            stack.stackSize -= moved;
        }
        if (stack.stackSize > 0) this.throwItems(Collections.singletonList(stack));
    }

    /** Towards the nearest player, otherwise somewhere near. */
    private void throwItems(List<ItemStack> stacks) {
        EntityPlayer player = Surroundings.nearest(this, EntityPlayer.class, other -> !Surroundings.isSpectator(other));
        Vec3 near = player == null ? RandomPositionGenerator.findRandomTarget(this, 4, 2) : null;
        double x = (player != null ? player.posX : near != null ? near.xCoord : this.posX) - this.posX;
        double y = (player != null ? player.boundingBox.minY : near != null ? near.yCoord : this.posY) + 1;
        double z = (player != null ? player.posZ : near != null ? near.zCoord : this.posZ) - this.posZ;
        double from = this.posY + this.getEyeHeight() - 0.3D;
        Vec3 direction = Vec3.createVectorHelper(x, y - this.posY, z)
            .normalize();
        this.swingItem();
        for (ItemStack stack : stacks) {
            EntityItem item = new EntityItem(this.worldObj, this.posX, from, this.posZ, stack);
            item.motionX = direction.xCoord * 0.3D;
            item.motionY = direction.yCoord * 0.3D;
            item.motionZ = direction.zCoord * 0.3D;
            item.delayBeforeCanPickup = 10;
            this.worldObj.spawnEntityInWorld(item);
        }
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (!PiglinItems.isCurrency(held) || this.isChild() || this.getOffhandItem() != null) return false;
        if (this.worldObj.isRemote) return true;
        if (this.admiringDisabled > 0 || this.admiring > 0) return false;
        ItemStack taken = held.copy();
        taken.stackSize = 1;
        if (!player.capabilities.isCreativeMode) --held.stackSize;
        this.getNavigator()
            .clearPathEntity();
        this.admire(taken);
        return true;
    }

    @Override
    protected void dropEquipment(boolean byPlayer, int looting) {
        super.dropEquipment(byPlayer, looting);
        this.dropInventory();
    }

    private void dropInventory() {
        for (int slot = 0; slot < INVENTORY; ++slot) {
            if (this.inventory[slot] != null) this.entityDropItem(this.inventory[slot], 0);
            this.inventory[slot] = null;
        }
        if (this.getOffhandItem() != null) this.entityDropItem(this.getOffhandItem(), 0);
        this.setOffhandItem(null);
    }

    @Override
    protected void convert() {
        this.dropInventory();
        super.convert();
    }

    // Moving

    private int[] findRepellent() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.posY);
        int z = MathHelper.floor_double(this.posZ);
        return findBlock(this, x, y, z, PiglinItems::isRepellent);
    }

    /** The nearest one within 8 blocks and 4 blocks of height. */
    static int[] findBlock(EntityLiving mob, int x, int y, int z, Predicate<Block> wanted) {
        int[] nearest = null;
        int best = Integer.MAX_VALUE;
        for (int dx = -REPELLENT_REACH; dx <= REPELLENT_REACH; ++dx) {
            for (int dz = -REPELLENT_REACH; dz <= REPELLENT_REACH; ++dz) {
                for (int dy = -REPELLENT_HEIGHT; dy <= REPELLENT_HEIGHT; ++dy) {
                    int distance = dx * dx + dy * dy + dz * dz;
                    if (distance >= best || !wanted.test(mob.worldObj.getBlock(x + dx, y + dy, z + dz))) continue;
                    best = distance;
                    nearest = new int[] { x + dx, y + dy, z + dz };
                }
            }
        }
        return nearest;
    }

    /** Goes to gold it sees, and stands still while it looks at it. */
    private final class Admire extends EntityAIBase {

        private Admire() {
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            return EntityPiglin.this.activity == Activity.ADMIRE;
        }

        @Override
        public void startExecuting() {
            EntityPiglin.this.getNavigator()
                .clearPathEntity();
        }

        @Override
        public void updateTask() {
            EntityPiglin piglin = EntityPiglin.this;
            if (piglin.getOffhandItem() != null) return;
            EntityItem item = piglin.findWantedItem();
            if (item == null || ++piglin.reachingItem > GIVE_UP_TICKS) {
                piglin.admiring = 0;
                if (item != null) piglin.admiringDisabled = GIVE_UP_TICKS;
                return;
            }
            piglin.getLookHelper()
                .setLookPositionWithEntity(item, 30, 30);
            piglin.getNavigator()
                .tryMoveToXYZ(item.posX, item.posY, item.posZ, 1);
        }
    }

    private final class Flee extends EntityAIBase {

        private Flee() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            return EntityPiglin.this.activity == Activity.AVOID;
        }

        @Override
        public void updateTask() {
            EntityPiglin piglin = EntityPiglin.this;
            if (piglin.avoided == null || piglin.getDistanceSqToEntity(piglin.avoided) > 144
                || !piglin.getNavigator()
                    .noPath())
                return;
            moveAway(piglin, piglin.avoided.posX, piglin.avoided.posY, piglin.avoided.posZ, 1);
        }
    }

    static void moveAway(EntityCreature mob, double x, double y, double z, double speed) {
        Vec3 target = RandomPositionGenerator
            .findRandomTargetBlockAwayFrom(mob, 16, 7, Vec3.createVectorHelper(x, y, z));
        if (target != null) mob.getNavigator()
            .tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, speed);
    }

    private final class AvoidRepellent extends EntityAIBase {

        private AvoidRepellent() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            return EntityPiglin.this.repellent != null
                && (EntityPiglin.this.activity == Activity.IDLE || EntityPiglin.this.activity == Activity.CELEBRATE);
        }

        @Override
        public void updateTask() {
            int[] place = EntityPiglin.this.repellent;
            if (place != null && EntityPiglin.this.getNavigator()
                .noPath()) moveAway(EntityPiglin.this, place[0], place[1], place[2], 1);
        }
    }

    /** Where a hoglin fell. */
    private final class Celebrate extends EntityAIBase {

        private Celebrate() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            return EntityPiglin.this.activity == Activity.CELEBRATE && EntityPiglin.this.feast != null;
        }

        @Override
        public void updateTask() {
            EntityPiglin piglin = EntityPiglin.this;
            boolean dances = piglin.hasState(DANCING);
            double reach = dances ? 4 : 2;
            if (!piglin.getNavigator()
                .noPath() || piglin.rand.nextInt(20) != 0) return;
            piglin.getNavigator()
                .tryMoveToXYZ(
                    piglin.feast.xCoord + (piglin.rand.nextDouble() * 2 - 1) * reach,
                    piglin.feast.yCoord,
                    piglin.feast.zCoord + (piglin.rand.nextDouble() * 2 - 1) * reach,
                    dances ? 0.6D : 1);
        }
    }

    // Sounds, saving

    @Override
    protected String getSoundName() {
        return "piglin";
    }

    /** getSoundForActivity. */
    @Override
    protected String getLivingSound() {
        if (this.worldObj.isRemote) return null;
        String sound = "ambient";
        if (this.activity == Activity.FIGHT) sound = "angry";
        else if (this.isConverting() || this.activity == Activity.AVOID) sound = "retreat";
        else if (this.activity == Activity.ADMIRE) sound = "admiring_item";
        else if (this.activity == Activity.CELEBRATE) sound = "celebrate";
        else if (Surroundings.nearest(this, EntityPlayer.class, player -> PiglinItems.isLoved(player.getHeldItem()))
            != null) sound = "jealous";
        else if (this.repellent != null) sound = "retreat";
        return this.getSound(sound);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("IsBaby", this.isChild());
        tag.setBoolean("CannotHunt", this.cannotHunt);
        if (this.getOffhandItem() != null) tag.setTag(
            "OffhandItem",
            this.getOffhandItem()
                .writeToNBT(new NBTTagCompound()));
        NBTTagList items = new NBTTagList();
        for (ItemStack stack : this.inventory) {
            if (stack != null) items.appendTag(stack.writeToNBT(new NBTTagCompound()));
        }
        tag.setTag("Inventory", items);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setChild(tag.getBoolean("IsBaby"));
        this.cannotHunt = tag.getBoolean("CannotHunt");
        this.setOffhandItem(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("OffhandItem")));
        NBTTagList items = tag.getTagList("Inventory", Constants.NBT.TAG_COMPOUND);
        for (int slot = 0; slot < INVENTORY; ++slot)
            this.inventory[slot] = ItemStack.loadItemStackFromNBT(items.getCompoundTagAt(slot));
    }

    /** For those of a bastion, which has hoglins of its own. */
    public void setCannotHunt(boolean cannotHunt) {
        this.cannotHunt = cannotHunt;
    }
}
