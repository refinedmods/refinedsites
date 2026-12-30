package com.refinedmods.refinedsites.model;

import java.nio.file.Path;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class NavigationItem {
    @Nullable
    private final Path path;
    @Nullable
    private final List<NavigationItem> children;
    @Setter
    @Nullable
    private String name;
    @Setter
    @Nullable
    private String url;
    @Nullable
    private String icon;
    private boolean releases;
}
