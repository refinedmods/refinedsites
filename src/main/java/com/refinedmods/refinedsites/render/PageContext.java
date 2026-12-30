package com.refinedmods.refinedsites.render;

import com.refinedmods.refinedsites.model.Component;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

record PageContext(Component component,
                   Path pagePath,
                   Path componentOutputPath,
                   Map<Path, Path> sourceToDestinationAssets,
                   PageAttributeCache attributeCache,
                   IconReferences icons,
                   ComponentData data) {
    Path getPageOutputPath(final Path sourcePagePath) {
        final Path pagesPath = Objects.requireNonNull(component.getPagesPath(),
            "Component with pages must have a pages path");
        return componentOutputPath.resolve(component.getRelativePagePath(pagesPath, sourcePagePath));
    }
}
