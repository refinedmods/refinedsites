package com.refinedmods.refinedsites.playbook;

import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@Getter
class PlaybookConfig {
    private final String name;
    private final String url;
    private final List<ComponentConfig> components;
    @Nullable
    private final Map<String, ReleaseConfig> releases;
}
