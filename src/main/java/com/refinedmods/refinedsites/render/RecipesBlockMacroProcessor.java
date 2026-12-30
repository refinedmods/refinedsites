package com.refinedmods.refinedsites.render;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringEscapeUtils;
import org.asciidoctor.ast.StructuralNode;
import org.asciidoctor.extension.BlockMacroProcessor;
import org.jspecify.annotations.Nullable;

// Renders the recipes that produce an item: recipes::refinedstorage:controller[]
@Slf4j
class RecipesBlockMacroProcessor extends BlockMacroProcessor {
    private static final int CRAFTING_GRID_SIZE = 3;
    private static final int TICKS_PER_SECOND = 20;

    private final Supplier<PageContext> context;

    RecipesBlockMacroProcessor(final Supplier<PageContext> context) {
        super("recipes");
        this.context = context;
    }

    @Override
    public StructuralNode process(final StructuralNode parent,
                                  final String target,
                                  final Map<String, Object> attributes) {
        final PageContext page = context.get();
        final List<RecipeBook.Recipe> recipes = page.data().recipeBook().getRecipesProducing(target);
        if (recipes.isEmpty()) {
            log.warn("No recipes found for {} on page {}", target, page.pagePath());
            return createBlock(parent, "pass", "");
        }
        final StringBuilder html = new StringBuilder("<div class=\"recipes\">");
        recipes.forEach(recipe -> renderRecipe(page, recipe, html));
        html.append("</div>");
        return createBlock(parent, "pass", html.toString());
    }

    private void renderRecipe(final PageContext page, final RecipeBook.Recipe recipe, final StringBuilder html) {
        html.append("<figure class=\"recipe recipe-").append(escape(recipe.type())).append("\">");
        renderCaption(page, recipe, html);
        html.append("<div class=\"recipe-body\">");
        switch (recipe.type()) {
            case "shaped" -> renderShapedGrid(page, recipe, html);
            case "shapeless" -> renderShapelessGrid(page, recipe, html);
            case "cooking" -> {
                html.append("<div class=\"recipe-cooking-input\">");
                renderSlot(page, recipe.ingredients().getFirst(), html);
                html.append("<i class=\"bi bi-fire recipe-flame\" aria-hidden=\"true\"></i>");
                html.append("</div>");
            }
            default -> {
                html.append("<div class=\"recipe-row\">");
                recipe.ingredients().forEach(slot -> renderSlot(page, slot, html));
                html.append("</div>");
            }
        }
        html.append("<i class=\"bi bi-arrow-right recipe-arrow\" aria-hidden=\"true\"></i>");
        html.append("<div class=\"recipe-result\">");
        renderSlot(page, recipe.result(), html);
        html.append("</div>");
        html.append("</div>");
        html.append("</figure>");
    }

    private void renderShapedGrid(final PageContext page, final RecipeBook.Recipe recipe, final StringBuilder html) {
        final int width = recipe.width() == null ? CRAFTING_GRID_SIZE : recipe.width();
        final int height = recipe.height() == null ? CRAFTING_GRID_SIZE : recipe.height();
        html.append("<div class=\"recipe-grid\">");
        for (int y = 0; y < CRAFTING_GRID_SIZE; ++y) {
            for (int x = 0; x < CRAFTING_GRID_SIZE; ++x) {
                final boolean inPattern = x < width && y < height;
                renderSlot(page, inPattern ? recipe.ingredients().get(y * width + x) : null, html);
            }
        }
        html.append("</div>");
    }

    private void renderShapelessGrid(final PageContext page,
                                     final RecipeBook.Recipe recipe,
                                     final StringBuilder html) {
        html.append("<div class=\"recipe-grid\">");
        for (int i = 0; i < CRAFTING_GRID_SIZE * CRAFTING_GRID_SIZE; ++i) {
            renderSlot(page, i < recipe.ingredients().size() ? recipe.ingredients().get(i) : null, html);
        }
        html.append("</div>");
    }

    private void renderCaption(final PageContext page, final RecipeBook.Recipe recipe, final StringBuilder html) {
        final RecipeBook recipeBook = page.data().recipeBook();
        html.append("<figcaption class=\"recipe-caption\">");
        getIconPath(page, recipe.station()).ifPresent(icon -> html
            .append("<img width=\"16\" height=\"16\" alt=\"\" src=\"").append(escape(icon)).append("\">"));
        html.append(escape(recipeBook.getName(recipe.station())));
        if ("shapeless".equals(recipe.type())) {
            html.append(" &middot; Shapeless");
        }
        if (recipe.cookingTime() != null) {
            html.append(" &middot; ")
                .append(String.format(Locale.ROOT, "%.1f", recipe.cookingTime() / (double) TICKS_PER_SECOND)
                    .replace(".0", ""))
                .append(" s");
        }
        html.append("</figcaption>");
    }

    private void renderSlot(final PageContext page, final RecipeBook.@Nullable Slot slot, final StringBuilder html) {
        html.append("<span class=\"recipe-slot\">");
        if (slot != null) {
            for (int i = 0; i < slot.items().size(); ++i) {
                renderItem(page, slot.items().get(i), i > 0, html);
            }
            if (slot.count() != null) {
                html.append("<span class=\"recipe-count\">").append(slot.count()).append("</span>");
            }
        }
        html.append("</span>");
    }

    private void renderItem(final PageContext page,
                            final String itemId,
                            final boolean hidden,
                            final StringBuilder html) {
        final String name = escape(page.data().recipeBook().getName(itemId));
        final Optional<String> url = page.data().recipeBook().getMapping(itemId).map(RecipeBook.ItemMapping::url);
        final Optional<String> link = url.isPresent() ? url : getPageLink(page, itemId);
        html.append(link.isPresent() ? "<a" : "<span");
        html.append(" class=\"recipe-item\" title=\"").append(name).append("\"");
        link.ifPresent(href -> html.append(" href=\"").append(escape(href)).append("\""));
        if (url.isPresent()) {
            html.append(" target=\"_blank\" rel=\"noopener\"");
        }
        if (hidden) {
            html.append(" hidden");
        }
        html.append(">");
        final Optional<String> icon = getIconPath(page, itemId);
        if (icon.isPresent()) {
            html.append("<img width=\"32\" height=\"32\" alt=\"").append(name).append("\" src=\"")
                .append(escape(icon.get())).append("\">");
        } else {
            html.append("<span class=\"recipe-missing-icon\">?</span>");
        }
        html.append(link.isPresent() ? "</a>" : "</span>");
    }

    private Optional<String> getIconPath(final PageContext page, final String itemId) {
        final Optional<String> icon = page.data().recipeBook().getMapping(itemId).map(RecipeBook.ItemMapping::icon);
        if (icon.isEmpty()) {
            log.warn("No icon mapped for {}", itemId);
            return Optional.empty();
        }
        final Path assetsPath = Objects.requireNonNull(page.component().getAssetsPath(),
            "Component with recipes must have an assets path");
        final Path sourcePath = assetsPath.resolve(icon.get()).normalize();
        final Path destinationPath = page.sourceToDestinationAssets().get(sourcePath);
        if (destinationPath == null) {
            throw new RuntimeException("Icon " + sourcePath + " of " + itemId + " not found");
        }
        final Path relativePath = page.getPageOutputPath(page.pagePath()).getParent().relativize(destinationPath);
        return Optional.of(relativePath.toString().replace("\\", "/"));
    }

    private Optional<String> getPageLink(final PageContext page, final String itemId) {
        final Optional<String> itemPage = page.data().recipeBook().getMapping(itemId).map(RecipeBook.ItemMapping::page);
        if (itemPage.isEmpty()) {
            return Optional.empty();
        }
        final Path pagesPath = Objects.requireNonNull(page.component().getPagesPath(),
            "Component with pages must have a pages path");
        final Path itemPagePath = pagesPath.resolve(itemPage.get()).normalize();
        if (page.component().getPages().stream().noneMatch(path -> path.normalize().equals(itemPagePath))) {
            throw new RuntimeException("Page " + itemPagePath + " of " + itemId + " not found");
        }
        if (itemPagePath.equals(page.pagePath().normalize())) {
            return Optional.empty();
        }
        return Optional.of(page.component().getRelativePagePath(page.pagePath().normalize().getParent(), itemPagePath)
            .replace("\\", "/"));
    }

    private static String escape(final String value) {
        return StringEscapeUtils.escapeHtml4(value);
    }
}
