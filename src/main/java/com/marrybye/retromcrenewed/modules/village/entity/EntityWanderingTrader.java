package com.marrybye.retromcrenewed.modules.village.entity;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.INpc;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.common.leash.ILeashable;
import com.marrybye.retromcrenewed.modules.village.trade.WanderingTrades;

/** WanderingTrader of 26.4, without its llamas, which the mod does not have. */
public class EntityWanderingTrader extends EntityAgeable implements IMerchant, INpc, ILeashable {

    private static final int UPDATE_SOUND_REST = 20;
    private static final int HOME_RADIUS = 16;

    private MerchantRecipeList offers;
    private EntityPlayer customer;
    private int despawnDelay;
    /** Where it wants to go, or null. */
    private ChunkCoordinates target;

    public EntityWanderingTrader(World world) {
        super(world);
        this.setSize(0.6F, 1.95F);
        this.getNavigator()
            .setBreakDoors(false);
        this.getNavigator()
            .setAvoidsWater(true);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(
            0,
            new TraderGoals.UseItem(
                this,
                new ItemStack(Items.potionitem, 1, TraderGoals.INVISIBILITY),
                sound("disappeared"),
                () -> !this.worldObj.isDaytime() && !this.isInvisible()));
        this.tasks.addTask(
            0,
            new TraderGoals.UseItem(
                this,
                new ItemStack(Items.milk_bucket),
                sound("reappeared"),
                () -> this.worldObj.isDaytime() && this.isInvisible()));
        this.tasks.addTask(1, new TraderGoals.Trade(this));
        this.fear(EntityZombie.class, 8);
        this.fear(EntityEvoker.class, 12);
        this.fear(EntityVindicator.class, 8);
        this.fear(EntityVex.class, 8);
        this.fear(EntityPillager.class, 15);
        this.tasks.addTask(1, new EntityAIPanic(this, 0.5D));
        this.tasks.addTask(1, new TraderGoals.LookAtCustomer(this));
        this.tasks.addTask(2, new TraderGoals.WanderToPosition(this, 0.35D));
        this.tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.35D));
        this.tasks.addTask(8, new EntityAIWander(this, 0.35D));
        this.tasks.addTask(9, new EntityAIWatchClosest2(this, EntityPlayer.class, 3, 1));
        this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8));
    }

    /** Lets it run away from a kind of mob. */
    public final void fear(Class<? extends EntityLivingBase> type, float distance) {
        this.tasks.addTask(1, new EntityAIAvoidEntity(this, type, distance, 0.5D, 0.5D));
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    // What the spawner decides

    /** Stays near this place, goes there first and leaves after some time. */
    void visit(ChunkCoordinates place, int ticks) {
        this.despawnDelay = ticks;
        this.target = place;
        this.setHomeArea(place.posX, place.posY, place.posZ, HOME_RADIUS);
    }

    public static EntityWanderingTrader createVisitor(World world, ChunkCoordinates place, int ticks) {
        EntityWanderingTrader trader = new EntityWanderingTrader(world);
        trader.visit(place, ticks);
        return trader;
    }

    ChunkCoordinates getTarget() {
        return this.target;
    }

    void forgetTarget() {
        this.target = null;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote && this.despawnDelay > 0 && this.customer == null && --this.despawnDelay == 0)
            this.setDead();
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean allowLeashing() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("DespawnDelay", this.despawnDelay);
        if (this.offers != null) tag.setTag("Offers", this.offers.getRecipiesAsTags());
        if (this.target != null)
            tag.setIntArray("wander_target", new int[] { this.target.posX, this.target.posY, this.target.posZ });
        if (this.hasHome()) {
            ChunkCoordinates home = this.getHomePosition();
            tag.setIntArray("home_pos", new int[] { home.posX, home.posY, home.posZ });
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.despawnDelay = tag.getInteger("DespawnDelay");
        if (tag.hasKey("Offers")) this.offers = new MerchantRecipeList(tag.getCompoundTag("Offers"));
        this.target = readPlace(tag.getIntArray("wander_target"));
        ChunkCoordinates home = readPlace(tag.getIntArray("home_pos"));
        if (home != null) this.setHomeArea(home.posX, home.posY, home.posZ, HOME_RADIUS);
    }

    private static ChunkCoordinates readPlace(int[] place) {
        return place.length == 3 ? new ChunkCoordinates(place[0], place[1], place[2]) : null;
    }

    // Trading

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.interactWithEntity(player, this)) return true;
        if (!this.isEntityAlive() || this.customer != null || this.isChild() || player.isSneaking())
            return super.interact(player);
        if (!this.worldObj.isRemote && !this.getRecipes(player)
            .isEmpty()) {
            this.setCustomer(player);
            player.displayGUIMerchant(this, this.getCommandSenderName());
        }
        return true;
    }

    @Override
    public void setCustomer(EntityPlayer player) {
        this.customer = player;
    }

    @Override
    public EntityPlayer getCustomer() {
        return this.customer;
    }

    @Override
    public MerchantRecipeList getRecipes(EntityPlayer player) {
        if (this.offers == null) this.offers = WanderingTrades.create(this.rand);
        return this.offers;
    }

    /** The server sends them. */
    @Override
    public void setRecipes(MerchantRecipeList offers) {
        this.offers = offers;
    }

    @Override
    public void useRecipe(MerchantRecipe offer) {
        offer.incrementToolUses();
        this.livingSoundTime = -this.getTalkInterval();
        this.playSound(sound("yes"), this.getSoundVolume(), this.getSoundPitch());
        if (!this.worldObj.isRemote) this.worldObj.spawnEntityInWorld(
            new EntityXPOrb(this.worldObj, this.posX, this.posY + 0.5D, this.posZ, 3 + this.rand.nextInt(4)));
    }

    /** The item for a trade was put in or taken out. */
    @Override
    public void func_110297_a_(ItemStack result) {
        if (this.worldObj.isRemote || this.livingSoundTime <= -this.getTalkInterval() + UPDATE_SOUND_REST) return;
        this.livingSoundTime = -this.getTalkInterval();
        this.playSound(sound(result != null ? "yes" : "no"), this.getSoundVolume(), this.getSoundPitch());
    }

    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        return null;
    }

    // Sounds

    static String sound(String event) {
        return "retromcrenewed:entity.wandering_trader." + event;
    }

    @Override
    protected String getLivingSound() {
        return sound(this.customer != null ? "trade" : "ambient");
    }

    @Override
    protected String getHurtSound() {
        return sound("hurt");
    }

    @Override
    protected String getDeathSound() {
        return sound("death");
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }
}
