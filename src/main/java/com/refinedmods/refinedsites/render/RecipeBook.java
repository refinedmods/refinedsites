package com.refinedmods.refinedsites.render;

import com.refinedmods.refinedsites.model.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;

// The recipes exported by a mod (recipes.json) together with the hand-maintained mapping of
// item IDs to an icon and a page or an external URL (items.json).
@Slf4j
class RecipeBook {
    static final RecipeBook EMPTY = new RecipeBook(new Recipes(Map.of(), List.of()), Map.of());

    private static final Gson GSON = new Gson();

    private final Recipes recipes;
    private final Map<String, ItemMapping> mapping;

    private RecipeBook(final Recipes recipes, final Map<String, ItemMapping> mapping) {
        this.recipes = recipes;
        this.mapping = mapping;
    }

    static RecipeBook load(final Component component) {
        final Path recipesPath = component.getRecipesPath();
        if (recipesPath == null || !Files.exists(recipesPath)) {
            return EMPTY;
        }
        try {
            final Recipes recipes = GSON.fromJson(Files.readString(recipesPath), Recipes.class);
            final Path itemsPath = component.getItemsPath();
            final Map<String, ItemMapping> mapping = itemsPath != null && Files.exists(itemsPath)
                ? GSON.fromJson(Files.readString(itemsPath), new TypeToken<Map<String, ItemMapping>>() {
                }.getType())
                : Collections.emptyMap();
            log.info("Loaded {} recipes and {} item mappings for component {}",
                recipes.recipes().size(), mapping.size(), component);
            return new RecipeBook(recipes, mapping);
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }

    List<Recipe> getRecipesProducing(final String itemId) {
        return recipes.recipes().stream()
            .filter(recipe -> recipe.result().items().contains(itemId))
            .toList();
    }

    String getName(final String itemId) {
        final Item item = recipes.items().get(itemId);
        return item == null ? itemId : item.name();
    }

    Optional<ItemMapping> getMapping(final String itemId) {
        return Optional.ofNullable(mapping.get(itemId));
    }

    record Recipes(Map<String, Item> items, List<Recipe> recipes) {
    }

    record Item(String name) {
    }

    record Recipe(String id,
                  String type,
                  String station,
                  @Nullable Integer width,
                  @Nullable Integer height,
                  List<@Nullable Slot> ingredients,
                  Slot result,
                  @Nullable Integer cookingTime,
                  @Nullable Float experience) {
    }

    record Slot(List<String> items, @Nullable String tag, @Nullable Integer count) {
    }

    record ItemMapping(@Nullable String icon, @Nullable String page, @Nullable String url) {
    }
}
