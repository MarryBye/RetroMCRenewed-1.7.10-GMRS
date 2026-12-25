package com.marrybye.retromcrenewed.modules.menu.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiMultiplayerAccessor;

/** What appears on the icon of a server under the mouse, see ServerSelectionList.OnlineServerEntry. */
public final class ServerButtons {

    private static final int SIZE = 32;
    private static final GuiSprite[] JOIN = sprites("join");
    private static final GuiSprite[] UP = sprites("move_up");
    private static final GuiSprite[] DOWN = sprites("move_down");

    private ServerButtons() {}

    private static GuiSprite[] sprites(String name) {
        return new GuiSprite[] { GuiSprite.own("server_list/" + name, SIZE, SIZE, 0),
            GuiSprite.own("server_list/" + name + "_highlighted", SIZE, SIZE, 0) };
    }

    private static boolean isJoin(int x, int y) {
        return x >= SIZE / 2 && x < SIZE && y >= 0 && y < SIZE;
    }

    private static boolean isUp(int x, int y) {
        return x >= 0 && x < SIZE / 2 && y >= 0 && y < SIZE / 2;
    }

    private static boolean isDown(int x, int y) {
        return x >= 0 && x < SIZE / 2 && y >= SIZE / 2 && y < SIZE;
    }

    /** The texts that the list of 1.7.10 has in its code. */
    public static String translate(String text) {
        if (text == null) return null;
        String color = EnumChatFormatting.DARK_RED.toString();
        return switch (text.startsWith(color) ? text.substring(color.length()) : text) {
            case "Can't resolve hostname" -> color + ScreenAddon.text("multiplayer.status.cannot_resolve");
            case "Can't connect to server." -> color + ScreenAddon.text("multiplayer.status.cannot_connect");
            case "Client out of date!", "Server out of date!" -> ScreenAddon.text("multiplayer.status.incompatible");
            case "(no connection)" -> ScreenAddon.text("multiplayer.status.no_connection");
            case "Pinging..." -> ScreenAddon.text("multiplayer.status.pinging");
            default -> text;
        };
    }

    /** For servers that have no picture. */
    public static void drawIcon(int x, int y) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(WorldIcons.MISSING);
        Gui.func_146110_a(x, y, 0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE);
    }

    public static void draw(GuiMultiplayer screen, int index, int x, int y, int mouseX, int mouseY) {
        Gui.drawRect(x, y, x + SIZE, y + SIZE, 0xA0909090);
        draw(JOIN, isJoin(mouseX, mouseY), x, y);
        if (index > 0) draw(UP, isUp(mouseX, mouseY), x, y);
        if (index < servers(screen).countServers() - 1) draw(DOWN, isDown(mouseX, mouseY), x, y);
    }

    private static void draw(GuiSprite[] sprites, boolean highlighted, int x, int y) {
        sprites[highlighted ? 1 : 0].draw(x, y, SIZE, SIZE);
        if (highlighted) Cursors.requestClickable(true);
    }

    private static ServerList servers(GuiMultiplayer screen) {
        return screen.func_146795_p();
    }

    public static boolean press(GuiMultiplayer screen, int index, int x, int y) {
        if (isJoin(x, y)) {
            screen.func_146790_a(index);
            screen.func_146796_h();
        } else if (isUp(x, y) && index > 0) {
            swap(screen, index, index - 1);
        } else if (isDown(x, y) && index < servers(screen).countServers() - 1) {
            swap(screen, index, index + 1);
        } else {
            return false;
        }
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
        return true;
    }

    private static void swap(GuiMultiplayer screen, int from, int to) {
        servers(screen).swapServers(from, to);
        ServerSelectionList list = ((GuiMultiplayerAccessor) screen).menu$getList();
        list.func_148195_a(servers(screen));
        screen.func_146790_a(to);
        list.scrollBy((to - from) * list.getSlotHeight());
    }
}
