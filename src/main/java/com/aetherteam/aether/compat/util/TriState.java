package com.aetherteam.aether.compat.util;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public enum TriState {
    FALSE,
    DEFAULT,
    TRUE;

    public static TriState of(boolean bool) {
        return bool ? TRUE : FALSE;
    }

    public static TriState of(Boolean bool) {
        return bool == null ? DEFAULT : of(bool.booleanValue());
    }

    public boolean get() {
        return this == TRUE;
    }

    public Boolean getBoxed() {
        return this == DEFAULT ? null : this.get();
    }

    public boolean asBoolean(boolean fallback) {
        return this == DEFAULT ? fallback : this.get();
    }

    public boolean orElse(boolean fallback) {
        return asBoolean(fallback);
    }

    public boolean orElseGet(BooleanSupplier supplier) {
        return this == DEFAULT ? supplier.getAsBoolean() : this.get();
    }

    public <X extends Throwable> boolean orElseThrow(Supplier<X> exceptionSupplier) throws X {
        if (this != DEFAULT) {
            return this.get();
        }
        throw exceptionSupplier.get();
    }
}

