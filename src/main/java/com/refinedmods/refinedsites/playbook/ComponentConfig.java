package com.refinedmods.refinedsites.playbook;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@Getter
@Builder
class ComponentConfig {
    private final String name;
    private final String version;
    @Nullable
    private final String path;
    @Nullable
    private final GitHubConfig github;
}
