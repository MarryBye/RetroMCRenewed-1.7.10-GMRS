package com.marrybye.retromcrenewed.modules.emi.client.registry;

import com.github.bsideup.jabel.Desugar;
import com.marrybye.retromcrenewed.api.emi.EmiPlugin;

@Desugar
public record EmiPluginContainer(EmiPlugin plugin, String id) {}
