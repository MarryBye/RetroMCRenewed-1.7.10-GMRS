package com.marrybye.retromcrenewed.common.sign;

import java.util.Arrays;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraftforge.common.util.Constants;

import com.marrybye.retromcrenewed.common.util.DyeColors;

/**
 * What SignBlockEntity and SignText of 26.4 save beyond the four lines of 1.7.10: the text on the back, the dyes and
 * the
 * wax. The front stays in {@code signText}, where all mods look for it.
 */
public final class SignData {

    public static final int FRONT = 0;
    public static final int BACK = 1;
    public static final int LINES = 4;
    /** Of 26.4; the codes of styles are not counted. */
    public static final int MAX_LETTERS = 384;
    /** Enough for a full board with a colour for every letter. */
    public static final int MAX_LENGTH = 4096;

    private static final int BLACK = DyeColors.COUNT - 1;
    private static final String[] SIDES = { "front_text", "back_text" };

    private String[] back = { "", "", "", "" };
    private final int[] colors = { BLACK, BLACK };
    private final boolean[] glowing = new boolean[SIDES.length];
    private boolean waxed;

    public static SignData of(TileEntitySign sign) {
        return ((ISignTile) sign).common$getSignData();
    }

    /** The array itself, so changes of it change the sign. */
    public static String[] getLines(TileEntitySign sign, int side) {
        return side == FRONT ? sign.signText : of(sign).back;
    }

    /** SignText.hasMessage */
    public static boolean hasText(TileEntitySign sign, int side) {
        for (String line : getLines(sign, side)) if (line != null && !line.isEmpty()) return true;
        return false;
    }

    /** The dye in the order of wool. */
    public int getColor(int side) {
        return this.colors[side];
    }

    public void setColor(int side, int color) {
        this.colors[side] = color & BLACK;
    }

    public boolean isGlowing(int side) {
        return this.glowing[side];
    }

    public void setGlowing(int side, boolean glowing) {
        this.glowing[side] = glowing;
    }

    /** Nobody can change it any more. */
    public boolean isWaxed() {
        return this.waxed;
    }

    public void setWaxed(boolean waxed) {
        this.waxed = waxed;
    }

    public void read(NBTTagCompound tag) {
        this.back = new String[] { "", "", "", "" };
        for (int side = 0; side < SIDES.length; side++) {
            NBTTagCompound text = tag.getCompoundTag(SIDES[side]);
            int color = DyeColors.byName(text.getString("color"));
            this.colors[side] = color < 0 ? BLACK : color;
            this.glowing[side] = text.getBoolean("has_glowing_text");
            if (side == FRONT) continue;
            NBTTagList messages = text.getTagList("messages", Constants.NBT.TAG_STRING);
            for (int i = 0; i < Math.min(LINES, messages.tagCount()); i++) this.back[i] = messages.getStringTagAt(i);
        }
        this.waxed = tag.getBoolean("is_waxed");
    }

    /** Signs that use nothing of it are saved like before. */
    public void write(NBTTagCompound tag) {
        for (int side = 0; side < SIDES.length; side++) {
            boolean written = side == BACK && !Arrays.stream(this.back)
                .allMatch(String::isEmpty);
            if (!written && !this.glowing[side] && this.colors[side] == BLACK) continue;
            NBTTagCompound text = new NBTTagCompound();
            text.setString("color", DyeColors.getName(this.colors[side]));
            text.setBoolean("has_glowing_text", this.glowing[side]);
            if (side == BACK) {
                NBTTagList messages = new NBTTagList();
                for (String line : this.back) messages.appendTag(new NBTTagString(line));
                text.setTag("messages", messages);
            }
            tag.setTag(SIDES[side], text);
        }
        if (this.waxed) tag.setBoolean("is_waxed", true);
    }
}
