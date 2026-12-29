package com.refinedmods.refinedsites.render.release;

import com.refinedmods.refinedsites.model.release.Platform;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@Getter
public class ParsedReleasePlatform {
    private final Platform platform;
    @Nullable
    private final String curseforgeUrl;
    @Nullable
    private final String modrinthUrl;
}
