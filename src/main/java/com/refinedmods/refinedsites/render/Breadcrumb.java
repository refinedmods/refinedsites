package com.refinedmods.refinedsites.render;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@Getter
class Breadcrumb {
    private final String name;
    @Nullable
    private final String url;
    @Setter
    private boolean active;
    @Nullable
    private final String icon;
}
