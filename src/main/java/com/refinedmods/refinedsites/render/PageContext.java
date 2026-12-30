package com.refinedmods.refinedsites.render;

import com.refinedmods.refinedsites.model.Component;

import java.nio.file.Path;
import java.util.Map;

record PageContext(Component component,
                   Path pagePath,
                   Path componentOutputPath,
                   Map<Path, Path> sourceToDestinationAssets,
                   PageAttributeCache attributeCache,
                   IconReferences icons,
                   RecipeBook recipeBook) {
    Path getPageOutputPath(final Path sourcePagePath) {
        return componentOutputPath.resolve(component.getRelativePagePath(component.getPagesPath(), sourcePagePath));
    }
}
