package com.marrybye.retromcrenewed.modules.commands.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiPlayerInfo;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.commands.network.CommandsNetwork;
import com.marrybye.retromcrenewed.modules.commands.network.SpectatorAction;

/**
 * The menu of spectators: SpectatorMenu of 26.4 with its categories. The client of 1.7.10 does not know the modes of
 * other players, so the list also has the other spectators.
 */
final class SpectatorMenu {

    /** What can be selected. A category is an item as well. */
    abstract static class Item {

        final String name;
        final boolean enabled;

        Item(String name, boolean enabled) {
            this.name = name;
            this.enabled = enabled;
        }

        abstract void select(SpectatorMenu menu);

        /** Draws 16x16 pixels at the origin. */
        abstract void draw(float brightness, float alpha);
    }

    private abstract static class SpriteItem extends Item {

        private final ResourceLocation sprite;

        SpriteItem(String name, String sprite, boolean enabled) {
            super(I18n.format("retromcrenewed.spectatorMenu." + name), enabled);
            this.sprite = new ResourceLocation("retromcrenewed", "textures/gui/sprites/spectator/" + sprite + ".png");
        }

        @Override
        void draw(float brightness, float alpha) {
            GL11.glColor4f(brightness, brightness, brightness, alpha);
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(this.sprite);
            Gui.func_146110_a(0, 0, 0.0F, 0.0F, 16, 16, 16.0F, 16.0F);
        }
    }

    private static final class CategoryItem extends SpriteItem {

        private final Category category;

        CategoryItem(String name, String sprite, List<Item> items) {
            super(name, sprite, !items.isEmpty());
            this.category = new Category(name + ".prompt", items);
        }

        @Override
        void select(SpectatorMenu menu) {
            menu.open(this.category);
        }
    }

    private static final class ScrollItem extends SpriteItem {

        private final int direction;

        ScrollItem(int direction, boolean enabled) {
            super(
                direction < 0 ? "previous_page" : "next_page",
                direction < 0 ? "scroll_left" : "scroll_right",
                enabled);
            this.direction = direction;
        }

        @Override
        void select(SpectatorMenu menu) {
            menu.page += this.direction;
        }
    }

    private static final class CloseItem extends SpriteItem {

        CloseItem() {
            super("close", "close", true);
        }

        @Override
        void select(SpectatorMenu menu) {
            menu.closed = true;
        }
    }

    private static final class PlayerItem extends Item {

        PlayerItem(String player) {
            super(player, true);
        }

        @Override
        void select(SpectatorMenu menu) {
            CommandsNetwork.INSTANCE.sendToServer(SpectatorAction.teleport(this.name));
        }

        @Override
        void draw(float brightness, float alpha) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
            drawFace(this.name);
        }
    }

    private static final class TeamItem extends Item {

        private final List<String> players;
        private final int color;

        TeamItem(ScorePlayerTeam team, List<String> players) {
            super(team.func_96669_c(), true);
            this.players = players;
            this.color = getColor(team.getColorPrefix());
        }

        @Override
        void select(SpectatorMenu menu) {
            menu.open(new Category("teleport.prompt", toItems(this.players)));
        }

        @Override
        void draw(float brightness, float alpha) {
            if (this.color >= 0) {
                Gui.drawRect(1, 1, 15, 15, (int) (alpha * 255.0F) << 24 | this.color);
                GL11.glEnable(GL11.GL_BLEND);
            }
            GL11.glColor4f(brightness, brightness, brightness, alpha);
            drawFace(this.players.get(0));
        }

        /** The colour at the end of the prefix, or -1. */
        private static int getColor(String prefix) {
            for (EnumChatFormatting color : EnumChatFormatting.values()) {
                if (!color.isColor() || !prefix.endsWith(color.toString())) continue;
                int code = color.ordinal();
                int light = (code >> 3 & 1) * 85;
                int red = (code >> 2 & 1) * 170 + light + (code == 6 ? 85 : 0);
                return red << 16 | (code >> 1 & 1) * 170 + light << 8 | (code & 1) * 170 + light;
            }
            return -1;
        }
    }

    static final class Category {

        final String prompt;
        private final List<Item> items;

        Category(String prompt, List<Item> items) {
            this.prompt = I18n.format("retromcrenewed.spectatorMenu." + prompt);
            this.items = items;
        }
    }

    private static final int ITEMS_PER_PAGE = 6;

    Category category;
    int selected = -1;
    boolean closed;
    private int page;

    SpectatorMenu() {
        List<Item> items = new ArrayList<>();
        items.add(new CategoryItem("teleport", "teleport_to_player", toItems(getPlayers())));
        items.add(new CategoryItem("team_teleport", "teleport_to_team", getTeams()));
        this.category = new Category("root.prompt", items);
    }

    /** Null for an empty slot. */
    Item get(int slot) {
        int index = slot + this.page * ITEMS_PER_PAGE;
        int size = this.category.items.size();
        if (this.page > 0 && slot == 0) return new ScrollItem(-1, true);
        if (slot == 7) return new ScrollItem(1, index < size);
        if (slot == 8) return new CloseItem();
        return index >= 0 && index < size ? this.category.items.get(index) : null;
    }

    void select(int slot) {
        Item item = get(slot);
        if (item == null) return;
        if (this.selected == slot && item.enabled) item.select(this);
        else this.selected = slot;
    }

    private void open(Category category) {
        this.category = category;
        this.selected = -1;
        this.page = 0;
    }

    private static List<String> getPlayers() {
        Minecraft minecraft = Minecraft.getMinecraft();
        List<String> names = new ArrayList<>();
        for (Object info : minecraft.thePlayer.sendQueue.playerInfoList) {
            String name = EnumChatFormatting.getTextWithoutFormattingCodes(((GuiPlayerInfo) info).name);
            if (!name.equals(minecraft.thePlayer.getCommandSenderName())) names.add(name);
        }
        Collections.sort(names);
        return names;
    }

    private static List<Item> toItems(List<String> players) {
        List<Item> items = new ArrayList<>();
        for (String player : players) items.add(new PlayerItem(player));
        return items;
    }

    private static List<Item> getTeams() {
        List<String> online = getPlayers();
        List<Item> items = new ArrayList<>();
        for (Object entry : Minecraft.getMinecraft().theWorld.getScoreboard()
            .getTeams()) {
            ScorePlayerTeam team = (ScorePlayerTeam) entry;
            List<String> players = new ArrayList<>();
            for (Object name : team.getMembershipCollection()) if (online.contains(name)) players.add((String) name);
            if (!players.isEmpty()) items.add(new TeamItem(team, players));
        }
        return items;
    }

    /** Only the skins of players nearby are loaded in 1.7.10. */
    private static void drawFace(String name) {
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.theWorld.getPlayerEntityByName(name);
        minecraft.getTextureManager()
            .bindTexture(
                player instanceof AbstractClientPlayer loaded ? loaded.getLocationSkin()
                    : AbstractClientPlayer.locationStevePng);
        Gui.func_152125_a(2, 2, 8.0F, 8.0F, 8, 8, 12, 12, 64.0F, 32.0F);
        Gui.func_152125_a(2, 2, 40.0F, 8.0F, 8, 8, 12, 12, 64.0F, 32.0F);
    }
}
