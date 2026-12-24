package com.marrybye.retromcrenewed.modules.combat.enchantment;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.enchantment.EnchantmentIds;
import com.marrybye.retromcrenewed.modules.combat.CombatModule;

/** Remembers which enchantments did not get the id of the config, to tell the players about it. */
public final class EnchantmentIdReport {

    private static final class Conflict {

        private final String nameKey;
        private final int configuredId;
        private final int assignedId;
        /** Null when the configured id does not exist. */
        private final String occupantKey;

        private Conflict(String nameKey, int configuredId, int assignedId, String occupantKey) {
            this.nameKey = nameKey;
            this.configuredId = configuredId;
            this.assignedId = assignedId;
            this.occupantKey = occupantKey;
        }

        private IChatComponent message() {
            IChatComponent name = new ChatComponentTranslation(this.nameKey);
            if (this.assignedId < 0) {
                return new ChatComponentTranslation("chat.retromcrenewed.enchant_id_none", name, this.configuredId);
            }
            if (this.occupantKey == null) {
                return new ChatComponentTranslation(
                    "chat.retromcrenewed.enchant_id_invalid",
                    name,
                    this.configuredId,
                    this.assignedId);
            }
            return new ChatComponentTranslation(
                "chat.retromcrenewed.enchant_id_conflict",
                name,
                this.configuredId,
                new ChatComponentTranslation(this.occupantKey),
                this.assignedId);
        }
    }

    private final List<Conflict> conflicts = new ArrayList<>();

    /** An id for the enchantment, or -1 when every id is taken. */
    public int allocate(String name, int configuredId) {
        int id = EnchantmentIds.allocate(configuredId);
        if (id < 0) {
            CombatModule.LOG.error("No free enchantment id for {}, the enchantment is not available.", name);
        } else if (id != configuredId) {
            CombatModule.LOG.warn("Enchantment id {} of {} is taken or invalid, it uses {}.", configuredId, name, id);
        }
        if (id < 0 || id != configuredId) {
            String occupant = EnchantmentIds.isValid(configuredId)
                ? Enchantment.enchantmentsList[configuredId].getName()
                : null;
            this.conflicts.add(new Conflict("enchantment.retromcrenewed." + name, configuredId, id, occupant));
        }
        return id;
    }

    public boolean isEmpty() {
        return this.conflicts.isEmpty();
    }

    public void tell(EntityPlayer player) {
        for (Conflict conflict : this.conflicts) player.addChatMessage(conflict.message());
    }
}
