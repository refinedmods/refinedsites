package com.refinedmods.refinedsites.model.release;

import java.util.Date;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
@Getter
public abstract class AbstractSourceData {
    protected final String source;
    protected final transient String name;
    protected final String url;
    @Nullable
    protected final Platform platform;
    protected final Date createdAt;

    public abstract long getDownloads();
}
