package com.aetherteam.aether.compat.event;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class EventFactory {
    private EventFactory() {}

    public static <T> Event<T> createArrayBacked(Class<? super T> type, Function<T[], T> invokerFactory) {
        return new ArrayBackedEvent<>(type, invokerFactory);
    }

    public static <T> Event<T> createArrayBacked(Class<T> type, T emptyInvoker, Function<T[], T> invokerFactory) {
        return new ArrayBackedEvent<>(type, invokerFactory);
    }

    private static class ArrayBackedEvent<T> extends Event<T> {
        private final Class<? super T> type;
        private final Function<T[], T> invokerFactory;
        private final List<T> handlers = new ArrayList<>();

        public ArrayBackedEvent(Class<? super T> type, Function<T[], T> invokerFactory) {
            this.type = type;
            this.invokerFactory = invokerFactory;
            update();
        }

        @Override
        public synchronized void register(T listener) {
            if (listener == null) return;
            handlers.add(listener);
            update();
        }

        @SuppressWarnings("unchecked")
        private void update() {
            T[] array = (T[]) Array.newInstance(type, handlers.size());
            this.invoker = invokerFactory.apply(handlers.toArray(array));
        }
    }
}

