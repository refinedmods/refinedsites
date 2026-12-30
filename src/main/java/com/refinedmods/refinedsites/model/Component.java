package com.refinedmods.refinedsites.model;

import java.nio.file.Path;
import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Builder
@Getter
public class Component {
    private final String name;
    private final boolean root;
    private final Version version;
    private final boolean snapshotIsLatest;
    private final List<Path> pages;
    private final List<NavigationItem> navigationItems;
    @Nullable
    private final Path rootPath;
    @Nullable
    private final Path pagesPath;
    @Nullable
    private final Path assetsPath;
    @Nullable
    private final Path changelogPath;
    @Nullable
    private final Path recipesPath;
    @Nullable
    private final Path itemsPath;
    @Nullable
    private final Path variablesPath;
    @Setter
    private boolean latest;
    @Setter
    private String slug;

    public String getAssetsOutputPath() {
        return slug + "." + version.friendlyName();
    }

    public String getRelativePagePath(final Path from, final Path to) {
        return from.relativize(to).toString().replace(".adoc", ".html");
    }

    @Override
    public String toString() {
        return name + "@" + version;
    }
}
