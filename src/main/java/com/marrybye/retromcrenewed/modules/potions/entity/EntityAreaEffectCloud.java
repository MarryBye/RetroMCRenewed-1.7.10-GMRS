package com.marrybye.retromcrenewed.modules.potions.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import com.marrybye.retromcrenewed.modules.potions.PotionNames;
import com.marrybye.retromcrenewed.modules.potions.PotionType;
import com.marrybye.retromcrenewed.modules.potions.PotionsModule;

/** AreaEffectCloud of 26.4. */
public class EntityAreaEffectCloud extends Entity {

    /** Instead of a colour: the particles of the breath of the dragon. */
    public static final int DRAGON_BREATH = -1;

    private static final int DATA_RADIUS = 10;
    private static final int DATA_COLOR = 11;
    private static final int DATA_WAITING = 12;
    private static final float HEIGHT = 0.5F;
    private static final float MIN_RADIUS = 0.5F;
    private static final float MAX_RADIUS = 32;
    private static final int INTERVAL = 5;

    private List<PotionEffect> effects = new ArrayList<>();
    private final Map<Entity, Integer> victims = new HashMap<>();
    private int duration = -1;
    private int waitTime = 20;
    private int reapplicationDelay = 20;
    private int durationOnUse;
    private float radiusOnUse;
    private float radiusPerTick;
    private int age;
    private EntityLivingBase owner;
    private UUID ownerId;

    public EntityAreaEffectCloud(World world) {
        super(world);
        this.noClip = true;
        this.isImmuneToFire = true;
        this.setSize(6, HEIGHT);
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(DATA_RADIUS, 3F);
        this.dataWatcher.addObject(DATA_COLOR, 0xFFFFFF);
        this.dataWatcher.addObject(DATA_WAITING, (byte) 0);
    }

    public float getRadius() {
        return this.dataWatcher.getWatchableObjectFloat(DATA_RADIUS);
    }

    public void setRadius(float radius) {
        this.dataWatcher.updateObject(DATA_RADIUS, Math.max(0, Math.min(MAX_RADIUS, radius)));
        this.updateSize();
    }

    /** Around the same place, unlike setSize, which moves the corner. */
    private void updateSize() {
        float width = this.getRadius() * 2;
        if (this.width == width) return;
        this.width = width;
        this.setPosition(this.posX, this.posY, this.posZ);
    }

    public int getColor() {
        return this.dataWatcher.getWatchableObjectInt(DATA_COLOR);
    }

    public void setColor(int color) {
        this.dataWatcher.updateObject(DATA_COLOR, color);
    }

    private boolean isWaiting() {
        return this.dataWatcher.getWatchableObjectByte(DATA_WAITING) != 0;
    }

    public void setPotion(ItemStack potion, float durationScale) {
        if (potion == null) return;
        this.effects = PotionType.getEffects(potion, durationScale);
        this.setColor(PotionNames.getColor(this.effects));
    }

    public void addEffect(PotionEffect effect) {
        this.effects.add(effect);
        if (this.getColor() != DRAGON_BREATH) this.setColor(PotionNames.getColor(this.effects));
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setWaitTime(int waitTime) {
        this.waitTime = waitTime;
    }

    public void setRadiusOnUse(float radiusOnUse) {
        this.radiusOnUse = radiusOnUse;
    }

    public void setRadiusPerTick(float radiusPerTick) {
        this.radiusPerTick = radiusPerTick;
    }

    public void setOwner(EntityLivingBase owner) {
        this.owner = owner;
        this.ownerId = owner == null ? null : owner.getUniqueID();
    }

    public EntityLivingBase getOwner() {
        if (this.owner == null && this.ownerId != null) {
            for (Object entity : this.worldObj.loadedEntityList) {
                if (entity instanceof EntityLivingBase living && this.ownerId.equals(living.getUniqueID()))
                    this.owner = living;
            }
        }
        return this.owner;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        ++this.age;
        this.updateSize();
        if (this.worldObj.isRemote) this.showParticles();
        else this.spread();
    }

    private void showParticles() {
        boolean waiting = this.isWaiting();
        if (waiting && this.rand.nextBoolean()) return;
        float radius = waiting ? 0.2F : this.getRadius();
        int count = waiting ? 2 : MathHelper.ceiling_float_int((float) Math.PI * radius * radius);
        int color = this.getColor();
        for (int i = 0; i < count; ++i) {
            float angle = this.rand.nextFloat() * (float) Math.PI * 2;
            float distance = MathHelper.sqrt_float(this.rand.nextFloat()) * radius;
            double x = this.posX + MathHelper.cos(angle) * distance;
            double z = this.posZ + MathHelper.sin(angle) * distance;
            if (color == DRAGON_BREATH) {
                PotionsModule.get()
                    .showBreath(
                        this.worldObj,
                        x,
                        this.posY,
                        z,
                        waiting ? 0 : (0.5D - this.rand.nextDouble()) * 0.15D,
                        waiting ? 0 : 0.01D,
                        waiting ? 0 : (0.5D - this.rand.nextDouble()) * 0.15D);
                continue;
            }
            int tint = waiting && this.rand.nextBoolean() ? 0xFFFFFF : color;
            this.worldObj.spawnParticle(
                "mobSpell",
                x,
                this.posY,
                z,
                (tint >> 16 & 255) / 255D,
                (tint >> 8 & 255) / 255D,
                (tint & 255) / 255D);
        }
    }

    private void spread() {
        if (this.duration != -1 && this.age - this.waitTime >= this.duration) {
            this.setDead();
            return;
        }
        boolean waiting = this.age < this.waitTime;
        if (this.isWaiting() != waiting) this.dataWatcher.updateObject(DATA_WAITING, (byte) (waiting ? 1 : 0));
        if (waiting) return;
        float radius = this.getRadius() + this.radiusPerTick;
        if (radius < MIN_RADIUS) {
            this.setDead();
            return;
        }
        if (this.radiusPerTick != 0) this.setRadius(radius);
        if (this.age % INTERVAL != 0) return;
        this.victims.values()
            .removeIf(until -> this.age >= until);
        if (this.effects.isEmpty()) return;
        List<?> near = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox);
        for (Object object : near) {
            EntityLivingBase entity = (EntityLivingBase) object;
            double x = entity.posX - this.posX;
            double z = entity.posZ - this.posZ;
            if (this.victims.containsKey(entity) || x * x + z * z > radius * radius || !this.affects(entity)) continue;
            this.victims.put(entity, this.age + this.reapplicationDelay);
            this.apply(entity);
            if (this.radiusOnUse != 0) {
                radius += this.radiusOnUse;
                if (radius < MIN_RADIUS) {
                    this.setDead();
                    return;
                }
                this.setRadius(radius);
            }
            if (this.durationOnUse != 0 && this.duration != -1) {
                this.duration += this.durationOnUse;
                if (this.duration <= 0) {
                    this.setDead();
                    return;
                }
            }
        }
    }

    private boolean affects(EntityLivingBase entity) {
        for (PotionEffect effect : this.effects) {
            if (entity.isPotionApplicable(effect)) return true;
        }
        return false;
    }

    private void apply(EntityLivingBase entity) {
        for (PotionEffect effect : this.effects) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion.isInstant()) potion.affectEntity(this.getOwner(), entity, effect.getAmplifier(), 0.5D);
            else entity.addPotionEffect(new PotionEffect(effect));
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.age = tag.getInteger("Age");
        this.duration = tag.hasKey("Duration") ? tag.getInteger("Duration") : -1;
        this.waitTime = tag.hasKey("WaitTime") ? tag.getInteger("WaitTime") : 20;
        this.reapplicationDelay = tag.hasKey("ReapplicationDelay") ? tag.getInteger("ReapplicationDelay") : 20;
        this.durationOnUse = tag.getInteger("DurationOnUse");
        this.radiusOnUse = tag.getFloat("RadiusOnUse");
        this.radiusPerTick = tag.getFloat("RadiusPerTick");
        this.setRadius(tag.hasKey("Radius") ? tag.getFloat("Radius") : 3);
        if (tag.hasKey("Color")) this.setColor(tag.getInteger("Color"));
        if (tag.hasKey("OwnerMost")) this.ownerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));
        NBTTagList list = tag.getTagList("Effects", Constants.NBT.TAG_COMPOUND);
        this.effects.clear();
        for (int i = 0; i < list.tagCount(); ++i) {
            PotionEffect effect = PotionEffect.readCustomPotionEffectFromNBT(list.getCompoundTagAt(i));
            if (effect != null) this.effects.add(effect);
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("Age", this.age);
        tag.setInteger("Duration", this.duration);
        tag.setInteger("WaitTime", this.waitTime);
        tag.setInteger("ReapplicationDelay", this.reapplicationDelay);
        tag.setInteger("DurationOnUse", this.durationOnUse);
        tag.setFloat("RadiusOnUse", this.radiusOnUse);
        tag.setFloat("RadiusPerTick", this.radiusPerTick);
        tag.setFloat("Radius", this.getRadius());
        tag.setInteger("Color", this.getColor());
        if (this.ownerId != null) {
            tag.setLong("OwnerMost", this.ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", this.ownerId.getLeastSignificantBits());
        }
        NBTTagList list = new NBTTagList();
        for (PotionEffect effect : this.effects) {
            list.appendTag(effect.writeCustomPotionEffectToNBT(new NBTTagCompound()));
        }
        tag.setTag("Effects", list);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }
}
