package com.refinedmods.refinedsites.render;

import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

// The Asciidoctor extensions are registered once, so they get the page that is being rendered from here.
class PageContextHolder implements Supplier<PageContext> {
    @Nullable
    private PageContext current;

    void set(final PageContext context) {
        this.current = context;
    }

    void clear() {
        this.current = null;
    }

    @Override
    public PageContext get() {
        if (current == null) {
            throw new IllegalStateException("No page is being rendered");
        }
        return current;
    }
}
