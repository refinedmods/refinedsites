package com.refinedmods.refinedsites.playbook;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

final class Concurrency {
    private Concurrency() {
    }

    static <T> T join(final Future<T> future) {
        try {
            return future.get();
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (final ExecutionException e) {
            if (e.getCause() instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new RuntimeException(e.getCause());
        }
    }
}
