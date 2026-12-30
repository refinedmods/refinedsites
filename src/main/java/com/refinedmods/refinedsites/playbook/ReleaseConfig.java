package com.refinedmods.refinedsites.playbook;

import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@Getter
public class ReleaseConfig {
    @Nullable
    private final List<String> github;
    @Nullable
    private final CurseForgeReleaseConfig curseforge;
    @Nullable
    private final String modrinth;
}
