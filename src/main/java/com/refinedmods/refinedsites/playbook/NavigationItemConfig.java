package com.refinedmods.refinedsites.playbook;

import com.refinedmods.refinedsites.model.NavigationItem;

import java.nio.file.Path;
import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@Getter
class NavigationItemConfig {
    @Nullable
    private final String title;
    @Nullable
    private final String icon;
    @Nullable
    private final String ref;
    private final boolean releases;
    @Nullable
    private final List<NavigationItemConfig> children;

    public NavigationItem toNavigationItem(final Path pagesPath) {
        return NavigationItem.builder()
            .name(title)
            .path(ref != null ? pagesPath.resolve(ref) : null)
            .children(children == null
                ? null
                : children.stream().map(child -> child.toNavigationItem(pagesPath)).toList())
            .icon(icon)
            .releases(releases)
            .build();
    }
}
