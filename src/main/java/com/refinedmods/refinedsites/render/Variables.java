package com.refinedmods.refinedsites.render;

import com.refinedmods.refinedsites.model.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

// The variables exported by a mod (variables.json), such as its config defaults. They can be nested in
// objects and are referred to by a dotted path, like config.controller.energyCapacity.
class Variables {
    static final Variables EMPTY = new Variables(new JsonObject());

    private final JsonObject root;

    private Variables(final JsonObject root) {
        this.root = root;
    }

    static Variables load(final Component component) {
        final Path variablesPath = component.getVariablesPath();
        if (variablesPath == null || !Files.exists(variablesPath)) {
            return EMPTY;
        }
        try {
            return new Variables(JsonParser.parseString(Files.readString(variablesPath)).getAsJsonObject());
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }

    Optional<String> get(final String path) {
        JsonElement current = root;
        for (final String key : path.split("\\.")) {
            if (!current.isJsonObject() || !current.getAsJsonObject().has(key)) {
                return Optional.empty();
            }
            current = current.getAsJsonObject().get(key);
        }
        if (!current.isJsonPrimitive()) {
            return Optional.empty();
        }
        if (current.getAsJsonPrimitive().isBoolean()) {
            return Optional.of(current.getAsBoolean() ? "Yes" : "No");
        }
        return Optional.of(current.getAsString());
    }
}
