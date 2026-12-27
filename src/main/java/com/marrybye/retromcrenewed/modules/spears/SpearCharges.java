package com.marrybye.retromcrenewed.modules.spears;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import com.marrybye.retromcrenewed.common.entity.Offhand;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;

/** KineticWeapon of 26.4 on the server: whoever runs into the point of a lowered spear is hurt by the speed. */
public final class SpearCharges {

    private static final int CONTACT_COOLDOWN = 10;
    private static final double TICKS = 20;
    private static final double MOB_FACTOR = 0.2D;
    /** Nobody runs that far in a tick, it was a teleport. */
    private static final double MAX_STEP = 10;

    /** One player or mob with a lowered spear. */
    static final class Charge {

        private int ticks;
        private final Map<Entity, Long> stabbed = new HashMap<>();
    }

    /** What the game does not remember about players: their packets move them between the ticks. */
    private static final class Steps {

        private double x;
        private double y;
        private double z;
        private Vec3 last = Vec3.createVectorHelper(0, 0, 0);

        private void add(Entity entity) {
            Vec3 step = Vec3.createVectorHelper(entity.posX - this.x, entity.posY - this.y, entity.posZ - this.z);
            this.last = step.lengthVector() > MAX_STEP ? Vec3.createVectorHelper(0, 0, 0) : step;
            this.x = entity.posX;
            this.y = entity.posY;
            this.z = entity.posZ;
        }
    }

    private final Map<EntityPlayer, Charge> charges = new WeakHashMap<>();
    private final Map<Entity, Steps> steps = new WeakHashMap<>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side == Side.SERVER && event.phase == TickEvent.Phase.START) this.remember(event.player);
    }

    void remember(Entity entity) {
        this.steps.computeIfAbsent(entity, key -> new Steps())
            .add(entity);
    }

    /** getMotion: blocks a second. What is ridden moves by itself in 1.7.10, also under a player. */
    private Vec3 getMotion(Entity entity) {
        Entity root = SpearHits.getRoot(entity);
        Steps known = this.steps.get(root);
        Vec3 step = known != null ? known.last
            : Vec3.createVectorHelper(
                root.posX - root.lastTickPosX,
                root.posY - root.lastTickPosY,
                root.posZ - root.lastTickPosZ);
        return Vec3.createVectorHelper(step.xCoord * TICKS, step.yCoord * TICKS, step.zCoord * TICKS);
    }

    void tick(EntityPlayer player, ItemStack stack, int ticks) {
        Charge charge = this.charges.get(player);
        if (charge == null || charge.ticks >= ticks) {
            charge = new Charge();
            this.charges.put(player, charge);
        }
        this.tick(player, stack, ticks, charge);
        if (stack.stackSize > 0) return;
        player.clearItemInUse();
        if (Offhand.isActive(player)) Offhand.setItem(player, null);
        else player.destroyCurrentEquippedItem();
    }

    /** damageEntities. */
    void tick(EntityLivingBase attacker, ItemStack stack, int ticks, Charge charge) {
        charge.ticks = ticks;
        SpearStats stats = ItemSpear.of(stack).stats;
        if (ticks < stats.delay) return;
        int since = ticks - stats.delay;
        if (since > Math.max(stats.damageTime, Math.max(stats.knockbackTime, stats.dismountTime))) return;
        Vec3 look = attacker.getLook(1);
        double speed = look.dotProduct(this.getMotion(attacker));
        double factor = attacker instanceof EntityPlayer ? 1 : MOB_FACTOR;
        float base = (float) attacker.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .getBaseValue();
        long now = attacker.worldObj.getTotalWorldTime();
        boolean affected = false;
        for (Entity target : SpearHits.find(attacker, look, speed / TICKS, true)) {
            Entity whole = target instanceof EntityDragonPart part && part.entityDragonObj instanceof Entity dragon
                ? dragon
                : target;
            Long last = charge.stabbed.get(whole);
            if (last != null && now - last < CONTACT_COOLDOWN) continue;
            charge.stabbed.put(whole, now);
            double relative = Math.max(0, speed - look.dotProduct(this.getMotion(whole)));
            boolean dismounts = stats.dismounts(since, speed, factor);
            boolean knocksBack = stats.knocksBack(since, speed, factor);
            boolean hurts = stats.hurts(since, relative, factor);
            if (!dismounts && !knocksBack && !hurts) continue;
            float damage = base + MathHelper.floor_double(relative * stats.damageMultiplier);
            affected |= SpearHits.stab(attacker, stack, target, damage, 1, hurts, knocksBack, dismounts);
            if (stack.stackSize <= 0) break;
        }
        if (affected) SpearsNetwork.send(attacker, SpearsNetwork.HIT);
    }
}
