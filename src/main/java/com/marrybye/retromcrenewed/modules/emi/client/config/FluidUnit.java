package com.marrybye.retromcrenewed.modules.emi.client.config;

import java.util.function.Function;

import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;

public enum FluidUnit implements ConfigEnum {

    LITERS("liters",
        a -> EmiPort
            .translatable("emi.fluid.amount.liters", EmiRenderHelper.TEXT_FORMAT.format((int) (a / literDivisor())))),
    MILLIBUCKETS("millibuckets", a -> EmiPort
        .translatable("emi.fluid.amount.millibuckets", EmiRenderHelper.TEXT_FORMAT.format((int) (a / literDivisor())))),
    DROPLETS("droplets",
        a -> EmiPort.translatable("emi.fluid.amount.droplets", EmiRenderHelper.TEXT_FORMAT.format((int) (double) a))),;

    public static final int BUCKET = 1000;
    public static final int BOTTLE = 250;

    private final String name;
    private final Text translation;
    private final Function<Double, Text> translator;

    private FluidUnit(String name, Function<Double, Text> translator) {
        this.name = name;
        translation = EmiPort.translatable("emi.unit." + name);
        this.translator = translator;
    }

    public static int literDivisor() {
        return 1;
    }

    @Override
    public String getName() {
        return name;
    }

    public Text translate(double amount) {
        return translator.apply(amount);
    }

    @Override
    public Text getText() {
        return translation;
    }
}
