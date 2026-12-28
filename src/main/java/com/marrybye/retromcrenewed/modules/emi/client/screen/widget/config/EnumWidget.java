package com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.ButtonWidget;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.config.ConfigEnum;
import com.marrybye.retromcrenewed.modules.emi.client.screen.ConfigEnumScreen;
import com.marrybye.retromcrenewed.modules.emi.client.screen.ConfigScreen;
import com.marrybye.retromcrenewed.modules.emi.client.screen.ConfigScreen.Mutator;

public class EnumWidget extends ConfigEntryWidget {

    private final Mutator<ConfigEnum> mutator;
    private ButtonWidget button;

    public EnumWidget(Text name, List<TooltipComponent> tooltip, Supplier<String> search, Mutator<ConfigEnum> mutator,
        Predicate<ConfigEnum> filter) {
        super(name, tooltip, search, 20);
        this.mutator = mutator;

        button = EmiPort.newButton(0, 0, 150, 20, getText(), button -> { page(mutator.get(), filter, mutator::set); });
        this.setChildren(Immutable.listOf(button));
    }

    public static void page(ConfigEnum original, Predicate<ConfigEnum> filter, Consumer<ConfigEnum> consumer) {
        Enum<?> e = (Enum<?>) original;
        Enum<?>[] values = e.getClass()
            .getEnumConstants();
        Minecraft client = Minecraft.getMinecraft();
        if (client.currentScreen instanceof ConfigScreen cs) {
            client.displayGuiScreen(
                new ConfigEnumScreen<ConfigEnum>(
                    cs,
                    Stream.of(values)
                        .filter(f -> filter.test((ConfigEnum) f))
                        .map(v -> {
                            ConfigEnum en = (ConfigEnum) v;
                            return new ConfigEnumScreen.Entry<ConfigEnum>(en, en.getText(), Immutable.listOf());
                        })
                        .collect(Collectors.toList()),
                    consumer));
        }
    }

    public Text getText() {
        return mutator.get()
            .getText();
    }

    @Override
    public void update(int y, int x, int width, int height) {
        button.x = x + width - button.getWidth();
        button.y = y;
    }
}
