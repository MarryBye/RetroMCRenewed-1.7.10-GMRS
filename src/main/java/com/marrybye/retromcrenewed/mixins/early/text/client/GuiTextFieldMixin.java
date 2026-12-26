package com.marrybye.retromcrenewed.mixins.early.text.client;

import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;

import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.text.ModernTextField;
import com.marrybye.retromcrenewed.common.client.text.TextSelection;
import com.marrybye.retromcrenewed.common.text.FormatCodes;
import com.marrybye.retromcrenewed.modules.text.client.TextConfig;

/**
 * Lets text fields behave like the {@code EditBox} of 26.4. In 1.7.10 {@code cursorPosition} is the fixed end of the
 * selection and {@code selectionEnd} the one that moves; in 26.4 the cursor is the end that moves.
 */
@Mixin(GuiTextField.class)
public abstract class GuiTextFieldMixin implements ModernTextField {

    @Unique
    private static final int TEXT$SUGGESTION_COLOR = 0xFF808080;

    @Shadow
    @Final
    private FontRenderer field_146211_a;
    @Shadow
    public int xPosition;
    @Shadow
    public int yPosition;
    @Shadow
    public int width;
    @Shadow
    public int height;
    @Shadow
    private String text;
    @Shadow
    private int maxStringLength;
    @Shadow
    private boolean enableBackgroundDrawing;
    @Shadow
    private boolean isEnabled;
    @Shadow
    private int lineScrollOffset;
    @Shadow
    private int cursorPosition;
    @Shadow
    private int selectionEnd;
    @Shadow
    private int enabledColor;
    @Shadow
    private int disabledColor;

    @Unique
    private Formatter text$formatter;
    @Unique
    private Consumer<String> text$responder;
    @Unique
    private String text$suggestion;
    @Unique
    private int text$anchor;
    @Unique
    private boolean text$swapped;

    @Shadow
    public abstract void setCursorPosition(int position);

    @Shadow
    public abstract void setSelectionPos(int position);

    @Shadow
    public abstract int func_146197_a(int words, int from, boolean skipSpaces);

    @Shadow
    public abstract int getWidth();

    @Shadow
    public abstract boolean getVisible();

    @Override
    public void text$setFormatter(Formatter formatter) {
        this.text$formatter = formatter;
    }

    @Override
    public void text$setResponder(Consumer<String> responder) {
        this.text$responder = responder;
    }

    @Override
    public void text$setSuggestion(String suggestion) {
        this.text$suggestion = suggestion;
    }

    @Override
    public int text$getScreenX(int index) {
        return index > this.text.length() ? this.xPosition
            : this.xPosition + this.field_146211_a.getStringWidth(text$protect(this.text.substring(0, index)));
    }

    @Inject(method = { "setText", "writeText", "deleteFromCursor" }, at = @At("RETURN"))
    private void text$respond(CallbackInfo ci) {
        if (this.text$responder != null) this.text$responder.accept(this.text);
    }

    // Mouse

    @WrapOperation(
        method = "mouseClicked",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiTextField;setCursorPosition(I)V"))
    private void text$click(GuiTextField field, int position, Operation<Void> original, int mouseX, int mouseY,
        int button) {
        if (!TextConfig.textSelection) {
            original.call(field, position);
            return;
        }
        // The field of the chat always has the focus, wherever the click is.
        if (mouseX < this.xPosition || mouseX >= this.xPosition + this.width
            || mouseY < this.yPosition
            || mouseY >= this.yPosition + this.height) return;
        if (TextSelection.click(this, mouseX)) {
            int start = func_146197_a(-1, position, true);
            int end = func_146197_a(1, position, true);
            original.call(field, start);
            setSelectionPos(end);
        } else if (GuiScreen.isShiftKeyDown()) {
            setSelectionPos(position);
        } else {
            original.call(field, position);
        }
    }

    @Unique
    private void text$drag() {
        int x = TextSelection.mouseX() - this.xPosition - (this.enableBackgroundDrawing ? 4 : 0);
        String visible = this.text.substring(this.lineScrollOffset);
        setSelectionPos(this.lineScrollOffset + text$trim(visible, Math.min(x, getWidth())).length());
    }

    // "&c" in a command is no colour, see FormatCodes. Texts without a formatter stay as other mods want them.

    @Unique
    private String text$protect(String part) {
        return this.text$formatter == null || part.indexOf('&') < 0 || this.text$formatter.format("", 0) == null ? part
            : FormatCodes.protect(part);
    }

    @Unique
    private String text$trim(String part, int width) {
        String text = text$protect(part);
        String visible = this.field_146211_a.trimStringToWidth(text, width);
        return text.equals(part) ? visible : EnumChatFormatting.getTextWithoutFormattingCodes(visible);
    }

    @WrapOperation(
        method = { "mouseClicked", "drawTextBox", "setSelectionPos" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;trimStringToWidth(Ljava/lang/String;I)Ljava/lang/String;"))
    private String text$trimCommand(FontRenderer font, String part, int width, Operation<String> original) {
        return text$protect(part).equals(part) ? original.call(font, part, width) : text$trim(part, width);
    }

    @WrapOperation(
        method = "drawTextBox",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I"))
    private int text$measureCommand(FontRenderer font, String part, Operation<Integer> original) {
        return original.call(font, text$protect(part));
    }

    // Keyboard

    /**
     * Copying and pasting with every keyboard layout: the game looks for the letters that Ctrl makes of C and V, which
     * other alphabets do not have.
     */
    @ModifyVariable(method = "textboxKeyTyped", at = @At("HEAD"), argsOnly = true)
    private char text$ignoreLayout(char typed, char same, int key) {
        if (!GuiScreen.isCtrlKeyDown() || Keyboard.isKeyDown(Keyboard.KEY_RMENU)) return typed;
        return switch (key) {
            case Keyboard.KEY_A -> 1;
            case Keyboard.KEY_C -> 3;
            case Keyboard.KEY_V -> 22;
            case Keyboard.KEY_X -> 24;
            default -> typed;
        };
    }

    /** The game ignores the position and always starts at the cursor. */
    @ModifyExpressionValue(
        method = "getNthWordFromPos",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiTextField;getCursorPosition()I"))
    private int text$startOfWord(int cursor, int words, int from) {
        return TextConfig.textSelection ? from : cursor;
    }

    @ModifyExpressionValue(
        method = "getNthWordFromCursor",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiTextField;getCursorPosition()I"))
    private int text$startOfWord(int cursor) {
        return TextConfig.textSelection ? this.selectionEnd : cursor;
    }

    /** Ctrl+A puts the cursor to the end of the text. */
    @Inject(method = "textboxKeyTyped", at = @At("RETURN"))
    private void text$selectAll(char typed, int key, CallbackInfoReturnable<Boolean> cir) {
        if (typed == 1 && cir.getReturnValueZ() && TextConfig.textSelection) {
            setCursorPosition(0);
            this.selectionEnd = this.text.length();
        }
    }

    /** The game miscounts the free space if the selection was made from right to left. */
    @Inject(method = "writeText", at = @At("HEAD"))
    private void text$orderSelection(CallbackInfo ci) {
        if (this.selectionEnd < this.cursorPosition) {
            int end = this.cursorPosition;
            this.cursorPosition = this.selectionEnd;
            this.selectionEnd = end;
        }
    }

    // Drawing

    @Inject(method = "drawTextBox", at = @At("HEAD"))
    private void text$beforeDrawing(CallbackInfo ci) {
        if (!TextConfig.textSelection) return;
        if (TextSelection.isDragged(this)) text$drag();
        if (this.cursorPosition != this.selectionEnd) {
            this.text$swapped = true;
            this.text$anchor = this.cursorPosition;
            this.cursorPosition = this.selectionEnd;
            this.selectionEnd = Math.max(this.text$anchor, this.lineScrollOffset);
        }
    }

    @Inject(method = "drawTextBox", at = @At("RETURN"))
    private void text$afterDrawing(CallbackInfo ci) {
        if (this.text$suggestion != null && getVisible()
            && this.cursorPosition >= this.text.length()
            && this.text.length() < this.maxStringLength) {
            int x = this.xPosition + (this.enableBackgroundDrawing ? 4 : 0);
            int y = this.enableBackgroundDrawing ? this.yPosition + (this.height - 8) / 2 : this.yPosition;
            String visible = text$trim(this.text.substring(this.lineScrollOffset), getWidth());
            if (!visible.isEmpty()) x += this.field_146211_a.getStringWidth(text$protect(visible)) + 1;
            this.field_146211_a
                .drawStringWithShadow(FormatCodes.protect(this.text$suggestion), x - 1, y, TEXT$SUGGESTION_COLOR);
        }
        if (this.text$swapped) {
            this.text$swapped = false;
            this.selectionEnd = this.cursorPosition;
            this.cursorPosition = this.text$anchor;
        }
    }

    @WrapOperation(
        method = "drawTextBox",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I",
            ordinal = 0))
    private int text$formatBeforeCursor(FontRenderer font, String part, int x, int y, int color,
        Operation<Integer> original) {
        return original.call(font, text$format(part, this.lineScrollOffset), x, y, color);
    }

    @WrapOperation(
        method = "drawTextBox",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I",
            ordinal = 1))
    private int text$formatAfterCursor(FontRenderer font, String part, int x, int y, int color,
        Operation<Integer> original) {
        return original.call(font, text$format(part, this.cursorPosition), x, y, color);
    }

    @Unique
    private String text$format(String part, int offset) {
        String formatted = this.text$formatter == null ? null : this.text$formatter.format(part, offset);
        return formatted == null ? part : formatted;
    }

    /** The cursor between letters has the colour of the text. */
    @ModifyArg(
        method = "drawTextBox",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;drawRect(IIIII)V"),
        index = 4)
    private int text$cursorColor(int color) {
        return TextConfig.textSelection ? 0xFF000000 | (this.isEnabled ? this.enabledColor : this.disabledColor)
            : color;
    }
}
