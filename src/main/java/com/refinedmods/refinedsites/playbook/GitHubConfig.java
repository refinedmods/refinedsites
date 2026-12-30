package com.refinedmods.refinedsites.playbook;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@Getter
class GitHubConfig {
    private final String organization;
    private final String repository;
    private final String minimumVersion;
    @Nullable
    private final String snapshotBranch;
    private final boolean snapshotIsLatest;

    public String getFullRepository() {
        return organization + "/" + repository;
    }
}
