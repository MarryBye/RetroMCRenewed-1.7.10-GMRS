package com.marrybye.retromcrenewed.modules.armorstand;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.Constants;

import com.marrybye.retromcrenewed.common.entity.GameModes;

/** ArmorStand of 26.4; the names of its data are the same, so commands and maps for new versions fit. */
public class EntityArmorStand extends EntityLivingBase {

    public static final float WIDTH = 0.5F;
    public static final float HEIGHT = 1.975F;

    /** Parts of the pose in the order of {@link #getPose}. */
    public static final int HEAD = 0;
    public static final int BODY = 1;
    public static final int LEFT_ARM = 2;
    public static final int RIGHT_ARM = 3;
    public static final int LEFT_LEG = 4;
    public static final int RIGHT_LEG = 5;
    private static final String[] PARTS = { "Head", "Body", "LeftArm", "RightArm", "LeftLeg", "RightLeg" };

    private static final int HAND = 0;
    private static final int FEET = 1;
    private static final int LEGS = 2;
    private static final int CHEST = 3;
    private static final int HELMET = 4;
    private static final int OFFHAND = 5;
    private static final int SLOTS = 6;
    private static final int DISABLE_TAKING = 8;
    private static final int DISABLE_PUTTING = 16;

    private static final int SMALL = 1;
    private static final int ARMS = 4;
    private static final int NO_BASE_PLATE = 8;
    private static final int MARKER = 16;

    private static final int NAME_VISIBLE = 32;

    private static final int DATA_OPTIONS = 10;
    private static final int DATA_OFFHAND = 11;
    private static final int DATA_NAME = 12;
    /** Three angles for each part. */
    private static final int DATA_POSE = 13;

    private static final byte EVENT_HIT = 32;
    private static final int BREAK_TICKS = 5;

    /** World time of the last hit, for the wobble and to break with the second one. */
    public long lastHit;
    private final ItemStack[] equipment = new ItemStack[SLOTS - 1];
    private int disabledSlots;

    public EntityArmorStand(World world) {
        super(world);
        this.setSize(WIDTH, HEIGHT);
        this.stepHeight = 0;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_OPTIONS, (byte) 0);
        for (int part = 0; part < PARTS.length; ++part) {
            for (int axis = 0; axis < 3; ++axis) {
                this.dataWatcher.addObject(DATA_POSE + part * 3 + axis, StandPose.DEFAULT.angles[part][axis]);
            }
        }
        this.dataWatcher.addObjectByDataType(DATA_OFFHAND, 5);
        this.dataWatcher.addObject(DATA_NAME, "");
    }

    /** Angles of a part around x, y and z in degrees. */
    public float[] getPose(int part) {
        int first = DATA_POSE + part * 3;
        return new float[] { this.dataWatcher.getWatchableObjectFloat(first),
            this.dataWatcher.getWatchableObjectFloat(first + 1), this.dataWatcher.getWatchableObjectFloat(first + 2) };
    }

    public void setPose(int part, float x, float y, float z) {
        int first = DATA_POSE + part * 3;
        this.dataWatcher.updateObject(first, x);
        this.dataWatcher.updateObject(first + 1, y);
        this.dataWatcher.updateObject(first + 2, z);
    }

    private boolean hasOption(int flag) {
        return (this.dataWatcher.getWatchableObjectByte(DATA_OPTIONS) & flag) != 0;
    }

    private void setOption(int flag, boolean value) {
        byte flags = this.dataWatcher.getWatchableObjectByte(DATA_OPTIONS);
        this.dataWatcher.updateObject(DATA_OPTIONS, (byte) (value ? flags | flag : flags & ~flag));
    }

    public boolean isSmall() {
        return this.hasOption(SMALL);
    }

    public boolean hasArms() {
        return this.hasOption(ARMS);
    }

    public void setArms(boolean arms) {
        this.setOption(ARMS, arms);
    }

    public boolean hasBasePlate() {
        return !this.hasOption(NO_BASE_PLATE);
    }

    public void setBasePlate(boolean basePlate) {
        this.setOption(NO_BASE_PLATE, !basePlate);
    }

    public boolean isMarker() {
        return this.hasOption(MARKER);
    }

    public ItemStack getOffhandItem() {
        return this.dataWatcher.getWatchableObjectItemStack(DATA_OFFHAND);
    }

    public String getCustomName() {
        return this.dataWatcher.getWatchableObjectString(DATA_NAME);
    }

    public void setCustomName(String name) {
        this.dataWatcher.updateObject(DATA_NAME, name);
    }

    public boolean isCustomNameVisible() {
        return this.hasOption(NAME_VISIBLE) && !this.getCustomName()
            .isEmpty();
    }

    @Override
    public String getCommandSenderName() {
        return this.getCustomName()
            .isEmpty() ? super.getCommandSenderName() : this.getCustomName();
    }

    @Override
    public ItemStack getHeldItem() {
        return this.equipment[HAND];
    }

    @Override
    public ItemStack getEquipmentInSlot(int slot) {
        return this.equipment[slot];
    }

    /** With the off hand, which 1.7.10 does not count to the equipment. */
    private ItemStack getItem(int slot) {
        return slot == OFFHAND ? this.getOffhandItem() : this.equipment[slot];
    }

    @Override
    public void setCurrentItemOrArmor(int slot, ItemStack stack) {
        if (slot == OFFHAND) this.dataWatcher.updateObject(DATA_OFFHAND, stack);
        else this.equipment[slot] = stack;
    }

    @Override
    public ItemStack[] getLastActiveItems() {
        return this.equipment;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Invisible", this.isInvisible());
        tag.setBoolean("Small", this.isSmall());
        tag.setBoolean("ShowArms", this.hasArms());
        tag.setInteger("DisabledSlots", this.disabledSlots);
        tag.setBoolean("NoBasePlate", !this.hasBasePlate());
        if (this.isMarker()) tag.setBoolean("Marker", true);
        NBTTagCompound pose = new NBTTagCompound();
        for (int part = 0; part < PARTS.length; ++part) {
            NBTTagList angles = new NBTTagList();
            for (float angle : this.getPose(part)) angles.appendTag(new NBTTagFloat(angle));
            pose.setTag(PARTS[part], angles);
        }
        tag.setTag("Pose", pose);
        NBTTagList items = new NBTTagList();
        for (int slot = 0; slot < SLOTS; ++slot) {
            ItemStack stack = this.getItem(slot);
            items.appendTag(stack == null ? new NBTTagCompound() : stack.writeToNBT(new NBTTagCompound()));
        }
        tag.setTag("Equipment", items);
        if (!this.getCustomName()
            .isEmpty()) tag.setString("CustomName", this.getCustomName());
        tag.setBoolean("CustomNameVisible", this.hasOption(NAME_VISIBLE));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setInvisible(tag.getBoolean("Invisible"));
        this.setOption(SMALL, tag.getBoolean("Small"));
        this.setArms(tag.getBoolean("ShowArms"));
        this.disabledSlots = tag.getInteger("DisabledSlots");
        this.setOption(NO_BASE_PLATE, tag.getBoolean("NoBasePlate"));
        this.setOption(MARKER, tag.getBoolean("Marker"));
        NBTTagCompound pose = tag.getCompoundTag("Pose");
        for (int part = 0; part < PARTS.length; ++part) {
            NBTTagList angles = pose.getTagList(PARTS[part], Constants.NBT.TAG_FLOAT);
            if (angles.tagCount() == 3)
                this.setPose(part, angles.func_150308_e(0), angles.func_150308_e(1), angles.func_150308_e(2));
        }
        NBTTagList items = tag.getTagList("Equipment", Constants.NBT.TAG_COMPOUND);
        for (int slot = 0; slot < Math.min(SLOTS, items.tagCount()); ++slot) {
            this.setCurrentItemOrArmor(slot, ItemStack.loadItemStackFromNBT(items.getCompoundTagAt(slot)));
        }
        this.setCustomName(tag.getString("CustomName"));
        this.setOption(NAME_VISIBLE, tag.getBoolean("CustomNameVisible"));
        this.updateSize();
    }

    private void updateSize() {
        float scale = this.isMarker() ? 0 : this.isSmall() ? 0.5F : 1;
        if (this.width != WIDTH * scale) this.setSize(WIDTH * scale, HEIGHT * scale);
    }

    @Override
    public void onUpdate() {
        this.updateSize();
        super.onUpdate();
        this.prevRenderYawOffset = this.prevRotationYaw;
        this.renderYawOffset = this.rotationYaw;
        this.prevRotationYawHead = this.prevRotationYaw;
        this.rotationYawHead = this.rotationYaw;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (!this.isMarker()) super.moveEntityWithHeading(strafe, forward);
    }

    @Override
    public boolean isChild() {
        return this.isSmall();
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return super.canBeCollidedWith() && !this.isMarker();
    }

    @Override
    public void applyEntityCollision(Entity entity) {
        if (entity instanceof EntityMinecart) super.applyEntityCollision(entity);
    }

    /** Nothing but a minecart that can be ridden is pushed. */
    @Override
    protected void collideWithNearbyEntities() {
        List<?> near = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox);
        for (Object entity : near) {
            if (entity instanceof EntityMinecart cart && cart.getMinecartType() == 0
                && this.getDistanceSqToEntity(cart) <= 0.2D) cart.applyEntityCollision(this);
        }
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        if (this.isMarker()) return false;
        if (held != null && held.getItem() == Items.name_tag) return this.rename(player, held);
        if (GameModes.isSpectator(player) || this.worldObj.isRemote) return true;
        if (player.isSneaking()) {
            this.changePose();
            return true;
        }
        if (held == null) {
            int clicked = this.getClickedSlot(player);
            // As in 26.4, a slot that is switched off gives the item in the hand instead.
            int slot = this.isDisabled(clicked) ? HAND : clicked;
            return this.getItem(slot) != null && this.swap(player, slot, null);
        }
        int slot = getSlotFor(held);
        // The second weapon goes into the other hand; 26.4 would exchange the first one.
        if (slot == HAND && this.equipment[HAND] != null && this.getOffhandItem() == null) slot = OFFHAND;
        if (this.isDisabled(slot)) return false;
        return this.swap(player, slot, held);
    }

    /** As in Bedrock Edition, where every stand has arms. */
    private void changePose() {
        float[][] angles = new float[PARTS.length][];
        for (int part = 0; part < PARTS.length; ++part) angles[part] = this.getPose(part);
        angles = StandPose.after(angles).angles;
        for (int part = 0; part < PARTS.length; ++part)
            this.setPose(part, angles[part][0], angles[part][1], angles[part][2]);
        this.setArms(true);
    }

    private boolean rename(EntityPlayer player, ItemStack tag) {
        if (!tag.hasDisplayName()) return false;
        if (this.worldObj.isRemote) return true;
        this.setCustomName(tag.getDisplayName());
        if (!player.capabilities.isCreativeMode && --tag.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
        return true;
    }

    private static int getSlotFor(ItemStack stack) {
        int slot = EntityLiving.getArmorPosition(stack);
        boolean shield = stack.getItemUseAction() == EnumAction.block && !(stack.getItem() instanceof ItemSword);
        return slot == HAND && shield ? OFFHAND : slot;
    }

    /** 1.7.10 does not tell where an entity was clicked, so the look of the player is followed again. */
    private int getClickedSlot(EntityPlayer player) {
        Vec3 eyes = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLookVec();
        Vec3 end = eyes.addVector(look.xCoord * 6, look.yCoord * 6, look.zCoord * 6);
        MovingObjectPosition hit = this.boundingBox.expand(0.1D, 0.1D, 0.1D)
            .calculateIntercept(eyes, end);
        double y = hit == null ? 0 : hit.hitVec.yCoord - this.posY;
        boolean small = this.isSmall();
        if (small) y *= 2;
        if (y >= 0.1D && y < 0.1D + (small ? 0.8D : 0.45D) && this.equipment[FEET] != null) return FEET;
        if (y >= 0.9D + (small ? 0.3D : 0) && y < 0.9D + (small ? 1 : 0.7D) && this.equipment[CHEST] != null)
            return CHEST;
        if (y >= 0.4D && y < 0.4D + (small ? 1 : 0.8D) && this.equipment[LEGS] != null) return LEGS;
        if (y >= 1.6D && this.equipment[HELMET] != null) return HELMET;
        return this.equipment[HAND] == null && this.getOffhandItem() != null ? OFFHAND : HAND;
    }

    private boolean isDisabled(int slot) {
        return (this.disabledSlots & 1 << slot) != 0 || (slot == HAND || slot == OFFHAND) && !this.hasArms();
    }

    private boolean swap(EntityPlayer player, int slot, ItemStack held) {
        ItemStack old = this.getItem(slot);
        if ((this.disabledSlots & 1 << slot + (old == null ? DISABLE_PUTTING : DISABLE_TAKING)) != 0) return false;
        if (player.capabilities.isCreativeMode && old == null && held != null) {
            ItemStack copy = held.copy();
            copy.stackSize = 1;
            this.setCurrentItemOrArmor(slot, copy);
        } else if (held == null || held.stackSize <= 1) {
            this.setCurrentItemOrArmor(slot, held);
            player.inventory.setInventorySlotContents(player.inventory.currentItem, old);
        } else if (old != null) {
            return false;
        } else {
            this.setCurrentItemOrArmor(slot, held.splitStack(1));
        }
        return true;
    }

    /** The damage types of 26.4 as tags say what happens; here the names of 1.7.10 stand for them. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.worldObj.isRemote || this.isDead) return false;
        Entity attacker = source.getEntity();
        if (attacker instanceof EntityLiving && !this.worldObj.getGameRules()
            .getGameRuleBooleanValue("mobGriefing")) return false;
        if (DamageSource.outOfWorld.equals(source)) {
            this.setDead();
            return false;
        }
        if (this.isEntityInvulnerable() || this.isInvisible() || this.isMarker()) return false;
        if (source.isExplosion()) {
            this.breakApart();
            return false;
        }
        if (DamageSource.inFire.equals(source)) {
            if (this.isBurning()) this.wear(0.15F);
            else this.setFire(5);
            return false;
        }
        if (DamageSource.onFire.equals(source) && this.getHealth() > 0.5F) {
            this.wear(4);
            return false;
        }
        boolean projectile = source.isProjectile() || source instanceof EntityDamageSourceIndirect;
        boolean byPlayer = attacker instanceof EntityPlayer && !projectile;
        if (!projectile && !byPlayer) return false;
        if (attacker instanceof EntityPlayer player && !player.capabilities.allowEdit) return false;
        if (attacker instanceof EntityPlayer player && player.capabilities.isCreativeMode) {
            this.playBreakSound();
            this.showParticles();
            this.setDead();
            return true;
        }
        long time = this.worldObj.getTotalWorldTime();
        if (time - this.lastHit > BREAK_TICKS && !projectile) {
            this.worldObj.setEntityState(this, EVENT_HIT);
            this.lastHit = time;
        } else {
            ItemStack stand = new ItemStack(ArmorStandModule.armorStand);
            if (!this.getCustomName()
                .isEmpty()) stand.setStackDisplayName(this.getCustomName());
            this.drop(stand, 0);
            this.showParticles();
            this.breakApart();
        }
        return true;
    }

    private void wear(float damage) {
        float health = this.getHealth() - damage;
        if (health <= 0.5F) this.breakApart();
        else this.setHealth(health);
    }

    private void breakApart() {
        this.playBreakSound();
        for (int slot = 0; slot < SLOTS; ++slot) {
            ItemStack stack = this.getItem(slot);
            if (stack != null) this.drop(stack, 1);
            this.setCurrentItemOrArmor(slot, null);
        }
        this.setDead();
    }

    private void drop(ItemStack stack, int height) {
        EntityItem item = new EntityItem(
            this.worldObj,
            this.posX + (this.rand.nextFloat() - 0.5F) * 0.5F,
            this.posY + height + 0.25D + this.rand.nextFloat() * 0.5F,
            this.posZ + (this.rand.nextFloat() - 0.5F) * 0.5F,
            stack);
        item.delayBeforeCanPickup = 10;
        this.worldObj.spawnEntityInWorld(item);
    }

    private void playBreakSound() {
        this.worldObj.playSoundAtEntity(this, "retromcrenewed:entity.armor_stand.break", 1, 1);
    }

    private void showParticles() {
        ((WorldServer) this.worldObj).func_147487_a(
            "blockcrack_" + Block.getIdFromBlock(Blocks.planks) + "_0",
            this.posX,
            this.posY + this.height * 2 / 3,
            this.posZ,
            10,
            this.width / 4,
            this.height / 4,
            this.width / 4,
            0.05D);
    }

    @Override
    public void handleHealthUpdate(byte event) {
        if (event == EVENT_HIT) {
            this.worldObj
                .playSound(this.posX, this.posY, this.posZ, "retromcrenewed:entity.armor_stand.hit", 0.3F, 1, false);
            this.lastHit = this.worldObj.getTotalWorldTime();
        } else {
            super.handleHealthUpdate(event);
        }
    }

    /** The sound of falling; it takes no damage from it. */
    @Override
    protected void fall(float distance) {
        if (distance > 3) this.playSound("retromcrenewed:entity.armor_stand.fall", 1, 1);
    }

    @Override
    public void onStruckByLightning(EntityLightningBolt bolt) {}

    @Override
    public boolean isPotionApplicable(PotionEffect effect) {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected String getHurtSound() {
        return "retromcrenewed:entity.armor_stand.hit";
    }

    @Override
    protected String getDeathSound() {
        return "retromcrenewed:entity.armor_stand.break";
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return new ItemStack(ArmorStandModule.armorStand);
    }
}
