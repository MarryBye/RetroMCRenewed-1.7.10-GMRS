package com.marrybye.retromcrenewed.modules.combat.network;

import java.nio.charset.StandardCharsets;

import com.marrybye.retromcrenewed.modules.combat.CombatConfig;
import com.marrybye.retromcrenewed.modules.combat.CombatModule;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Server to client runtime configuration override. It never writes to the client's local configuration file; the
 * client stores the original values and restores them when disconnecting.
 */
public class PacketSyncConfig implements IMessage {

    public boolean enableAttackCooldown;
    public boolean enableDamageScaling;
    public boolean enableKnockbackScaling;
    public boolean enableSweepAttack;
    public boolean enableAirSwingCooldown;
    public boolean enableItemSwitchCooldown;
    public boolean enableWeaponDamageRebalance;
    public boolean disableSwordBlocking;
    public boolean enableShield;
    public boolean enableShieldTuckAway;
    public boolean enableSwingThroughGrass;
    public boolean swingThroughLeaves;
    public boolean axeAlwaysDisablesShield;
    public int shieldBlockDelayTicks;
    public int shieldDisableDurationTicks;
    public float shieldDamageReduction;
    public String[] customWeaponSpeeds = new String[0];
    public String[] customWeaponDamages = new String[0];
    public String[] customSweepItems = new String[0];
    public String[] customTwoHandedWeapons = new String[0];
    public String[] customRangedWeapons = new String[0];
    public String[] swingThroughCustomBlocks = new String[0];

    public PacketSyncConfig() {}

    public static PacketSyncConfig fromConfig() {
        PacketSyncConfig packet = new PacketSyncConfig();
        packet.enableAttackCooldown = CombatConfig.enableAttackCooldown;
        packet.enableDamageScaling = CombatConfig.enableDamageScaling;
        packet.enableKnockbackScaling = CombatConfig.enableKnockbackScaling;
        packet.enableSweepAttack = CombatConfig.enableSweepAttack;
        packet.enableAirSwingCooldown = CombatConfig.enableAirSwingCooldown;
        packet.enableItemSwitchCooldown = CombatConfig.enableItemSwitchCooldown;
        packet.enableWeaponDamageRebalance = CombatConfig.enableWeaponDamageRebalance;
        packet.disableSwordBlocking = CombatConfig.disableSwordBlocking;
        packet.enableShield = CombatConfig.enableShield;
        packet.enableShieldTuckAway = CombatConfig.enableShieldTuckAway;
        packet.enableSwingThroughGrass = CombatConfig.enableSwingThroughGrass;
        packet.swingThroughLeaves = CombatConfig.swingThroughLeaves;
        packet.axeAlwaysDisablesShield = CombatConfig.axeAlwaysDisablesShield;
        packet.shieldBlockDelayTicks = CombatConfig.shieldBlockDelayTicks;
        packet.shieldDisableDurationTicks = CombatConfig.shieldDisableDurationTicks;
        packet.shieldDamageReduction = CombatConfig.shieldDamageReduction;
        packet.customWeaponSpeeds = CombatConfig.customWeaponSpeeds != null ? CombatConfig.customWeaponSpeeds.clone()
            : new String[0];
        packet.customWeaponDamages = CombatConfig.customWeaponDamages != null ? CombatConfig.customWeaponDamages.clone()
            : new String[0];
        packet.customSweepItems = CombatConfig.customSweepItems != null ? CombatConfig.customSweepItems.clone()
            : new String[0];
        packet.customTwoHandedWeapons = CombatConfig.customTwoHandedWeapons != null
            ? CombatConfig.customTwoHandedWeapons.clone()
            : new String[0];
        packet.customRangedWeapons = CombatConfig.customRangedWeapons != null ? CombatConfig.customRangedWeapons.clone()
            : new String[0];
        packet.swingThroughCustomBlocks = CombatConfig.swingThroughCustomBlocks != null
            ? CombatConfig.swingThroughCustomBlocks.clone()
            : new String[0];
        return packet;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.enableAttackCooldown = buf.readBoolean();
        this.enableDamageScaling = buf.readBoolean();
        this.enableKnockbackScaling = buf.readBoolean();
        this.enableSweepAttack = buf.readBoolean();
        this.enableAirSwingCooldown = buf.readBoolean();
        this.enableItemSwitchCooldown = buf.readBoolean();
        this.enableWeaponDamageRebalance = buf.readBoolean();
        this.disableSwordBlocking = buf.readBoolean();
        this.enableShield = buf.readBoolean();
        this.enableShieldTuckAway = buf.readBoolean();
        this.enableSwingThroughGrass = buf.readBoolean();
        this.swingThroughLeaves = buf.readBoolean();
        this.axeAlwaysDisablesShield = buf.readBoolean();
        this.shieldBlockDelayTicks = buf.readInt();
        this.shieldDisableDurationTicks = buf.readInt();
        this.shieldDamageReduction = buf.readFloat();
        this.customWeaponSpeeds = readStringArray(buf);
        this.customWeaponDamages = readStringArray(buf);
        this.customSweepItems = readStringArray(buf);
        this.customTwoHandedWeapons = readStringArray(buf);
        this.customRangedWeapons = readStringArray(buf);
        this.swingThroughCustomBlocks = readStringArray(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.enableAttackCooldown);
        buf.writeBoolean(this.enableDamageScaling);
        buf.writeBoolean(this.enableKnockbackScaling);
        buf.writeBoolean(this.enableSweepAttack);
        buf.writeBoolean(this.enableAirSwingCooldown);
        buf.writeBoolean(this.enableItemSwitchCooldown);
        buf.writeBoolean(this.enableWeaponDamageRebalance);
        buf.writeBoolean(this.disableSwordBlocking);
        buf.writeBoolean(this.enableShield);
        buf.writeBoolean(this.enableShieldTuckAway);
        buf.writeBoolean(this.enableSwingThroughGrass);
        buf.writeBoolean(this.swingThroughLeaves);
        buf.writeBoolean(this.axeAlwaysDisablesShield);
        buf.writeInt(this.shieldBlockDelayTicks);
        buf.writeInt(this.shieldDisableDurationTicks);
        buf.writeFloat(this.shieldDamageReduction);
        writeStringArray(buf, this.customWeaponSpeeds);
        writeStringArray(buf, this.customWeaponDamages);
        writeStringArray(buf, this.customSweepItems);
        writeStringArray(buf, this.customTwoHandedWeapons);
        writeStringArray(buf, this.customRangedWeapons);
        writeStringArray(buf, this.swingThroughCustomBlocks);
    }

    private static void writeStringArray(ByteBuf buf, String[] values) {
        String[] safe = values != null ? values : new String[0];
        buf.writeInt(safe.length);
        for (String value : safe) {
            byte[] bytes = (value != null ? value : "").getBytes(StandardCharsets.UTF_8);
            buf.writeInt(bytes.length);
            buf.writeBytes(bytes);
        }
    }

    private static String[] readStringArray(ByteBuf buf) {
        int count = buf.readInt();
        if (count < 0 || count > 4096) {
            return new String[0];
        }
        String[] values = new String[count];
        for (int i = 0; i < count; i++) {
            int length = buf.readInt();
            if (length < 0 || length > 65536) {
                return new String[0];
            }
            byte[] bytes = new byte[length];
            buf.readBytes(bytes);
            values[i] = new String(bytes, StandardCharsets.UTF_8);
        }
        return values;
    }

    public static class Handler implements IMessageHandler<PacketSyncConfig, IMessage> {

        @Override
        public IMessage onMessage(PacketSyncConfig message, MessageContext ctx) {
            CombatModule.get()
                .handleSyncConfig(message);
            return null;
        }
    }
}
