package com.marrybye.retromcrenewed.modules.emi.client.runtime;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.marrybye.retromcrenewed.api.emi.shim.util.JsonHelper;
import com.marrybye.retromcrenewed.common.config.CacheFiles;
import com.marrybye.retromcrenewed.modules.emi.client.bom.BoM;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;

public class EmiPersistentData {

    /** It changes with every recipe that is looked up, so it is not in the folder of the options. */
    public static final File FILE = CacheFiles.get(
        "emi_data.json",
        EmiAgnos.getConfigDirectory()
            .resolve("emi_data.json")
            .toFile());
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting()
        .create();

    public static void save() {
        try {
            JsonObject json = new JsonObject();
            json.add("favorites", EmiFavorites.save());
            EmiSidebars.save(json);
            json.add("recipe_defaults", BoM.saveAdded());
            json.add("hidden_stacks", EmiHidden.save());
            FileWriter writer = new FileWriter(FILE);
            GSON.toJson(json, writer);
            writer.close();
        } catch (Exception e) {
            EmiLog.error("Failed to write persistent data", e);
        }
    }

    public static void load() {
        if (!FILE.exists()) {
            return;
        }
        try {
            JsonObject json = GSON.fromJson(new FileReader(FILE), JsonObject.class);
            if (JsonHelper.hasArray(json, "favorites")) {
                EmiFavorites.load(JsonHelper.getArray(json, "favorites"));
            }
            EmiSidebars.load(json);
            if (JsonHelper.hasJsonObject(json, "recipe_defaults")) {
                BoM.loadAdded(JsonHelper.getObject(json, "recipe_defaults"));
            }
            if (JsonHelper.hasArray(json, "hidden_stacks")) {
                EmiHidden.load(JsonHelper.getArray(json, "hidden_stacks"));
            }
        } catch (Exception e) {
            EmiLog.error("Failed to parse persistent data", e);
        }
    }
}
