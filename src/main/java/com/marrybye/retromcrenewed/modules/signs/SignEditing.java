package com.marrybye.retromcrenewed.modules.signs;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.shape.IShapeTile;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeHangingSign;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeHangingSign;
import com.marrybye.retromcrenewed.common.sign.SignData;
import com.marrybye.retromcrenewed.common.sign.SignKind;
import com.marrybye.retromcrenewed.common.text.StyledText;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.copper.CopperModule;

/** SignBlock, SignBlockEntity and the items of 26.4 that can be used on signs. */
public final class SignEditing {

    private static final String SOUND = RetroMCRenewed.MODID + ":";
    private static final int BLACK = DyeColors.COUNT - 1;
    /** The reach of a player and four blocks more. */
    private static final double MAX_DISTANCE = 8.5D;

    private SignEditing() {}

    /** @return whether the click is used, on both sides */
    public static boolean onUse(World world, int x, int y, int z, EntityPlayer player, int face) {
        // Signs of other mods can have their own ideas about clicks.
        if (!SignsConfig.editing || !(world.getTileEntity(x, y, z) instanceof TileEntitySign sign)
            || sign.getClass() != TileEntitySign.class && !(sign instanceof IShapeTile)) return false;
        SignKind kind = SignKind.of(world.getBlock(x, y, z));
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemShapeHangingSign
            && kind == SignKind.HANGING
            && BlockShapeHangingSign.extendsAt(world, x, y, z, face)) return false;
        if (world.isRemote) return true;
        SignData data = SignData.of(sign);
        int side = kind.getSide(world.getBlockMetadata(x, y, z), player.posX - x, player.posZ - z);
        boolean free = !data.isWaxed() && !isUsedByAnother(player, sign) && player.canPlayerEdit(x, y, z, face, held);
        if (free && held != null && apply(world, sign, side, held)) {
            if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) player.destroyCurrentEquippedItem();
            sync(sign);
        } else if (data.isWaxed()) {
            play(sign, "block.sign.waxed_interact_fail");
        } else if (free) open(player, sign, side);
        return true;
    }

    /** SignApplicator: dyes, the ink sac and the honeycomb. */
    private static boolean apply(World world, TileEntitySign sign, int side, ItemStack held) {
        SignData data = SignData.of(sign);
        if (held.getItem() == AnimalItems.honeycomb) {
            data.setWaxed(true);
            play(sign, CopperModule.Change.WAX_ON.sound.substring(SOUND.length()));
            return true;
        }
        int color = DyeColors.ofDye(held);
        if (color < 0 || !SignData.hasText(sign, side)) return false;
        // In 1.7.10 the ink sac is the black dye.
        if (held.getItem() == Items.dye && color == BLACK && data.isGlowing(side)) {
            data.setGlowing(side, false);
            play(sign, "item.ink_sac.use");
            return true;
        }
        if (data.getColor(side) == color) return false;
        data.setColor(side, color);
        play(sign, "item.dye.use");
        return true;
    }

    private static void play(TileEntitySign sign, String sound) {
        sign.getWorldObj()
            .playSoundEffect(sign.xCoord + 0.5D, sign.yCoord + 0.5D, sign.zCoord + 0.5D, SOUND + sound, 1.0F, 1.0F);
    }

    private static boolean isUsedByAnother(EntityPlayer player, TileEntitySign sign) {
        EntityPlayer editor = sign.func_145911_b();
        return editor != null && editor != player && !editor.isDead && isNear(editor, sign);
    }

    private static boolean isNear(EntityPlayer player, TileEntitySign sign) {
        return player.worldObj == sign.getWorldObj()
            && sign.getDistanceFrom(player.posX, player.posY + player.getEyeHeight(), player.posZ)
                < MAX_DISTANCE * MAX_DISTANCE;
    }

    /** Also for signs that have just been placed. */
    public static void open(EntityPlayer player, TileEntitySign sign, int side) {
        if (!(player instanceof EntityPlayerMP online)) return;
        sign.func_145912_a(player);
        SignsNetwork.open(online, sign, side);
    }

    static void update(EntityPlayerMP player, TileEntitySign sign, int side, String[] lines, boolean glowing) {
        SignData data = SignData.of(sign);
        if (sign.func_145911_b() != player || data.isWaxed() || !isNear(player, sign)) return;
        player.func_143004_u();
        sign.func_145912_a(null);
        String[] text = SignData.getLines(sign, side);
        for (int i = 0; i < SignData.LINES; i++) text[i] = clean(lines[i]);
        data.setGlowing(side, glowing && SignsConfig.styles);
        sync(sign);
    }

    /** Leaves nothing but letters and the codes that they need. */
    private static String clean(String line) {
        if (line.length() > SignData.MAX_LENGTH) return "";
        StyledText text = StyledText.parse(line);
        if (text.length() > SignData.MAX_LETTERS) text = text.substring(0, SignData.MAX_LETTERS);
        for (int i = 0; i < text.length(); i++) {
            if (!ChatAllowedCharacters.isAllowedCharacter(text.plain.charAt(i))) return "";
        }
        return (SignsConfig.styles ? text : text.withoutStyles(0, text.length())).toCodes();
    }

    private static void sync(TileEntitySign sign) {
        sign.markDirty();
        sign.getWorldObj()
            .markBlockForUpdate(sign.xCoord, sign.yCoord, sign.zCoord);
    }
}
