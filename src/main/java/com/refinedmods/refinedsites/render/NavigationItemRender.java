package com.refinedmods.refinedsites.render;

import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@Getter
public class NavigationItemRender {
    private final String name;
    private final String nameSlug;
    @Nullable
    private final String url;
    @Nullable
    private final List<NavigationItemRender> children;
    private final String key;
    @Nullable
    private final String icon;
    private final boolean active;
}
