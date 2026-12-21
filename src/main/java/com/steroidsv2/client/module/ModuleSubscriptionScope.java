package com.steroidsv2.client.module;

import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Owns event-bus registrations for one or more enabled lifetimes of a module. */
public final class ModuleSubscriptionScope implements AutoCloseable {
    interface EventRegistrar {
        void register(Object listener);
        void unregister(Object listener);
    }

    private static final EventRegistrar FORGE = new EventRegistrar() {
        @Override public void register(Object listener) { MinecraftForge.EVENT_BUS.register(listener); }
        @Override public void unregister(Object listener) { MinecraftForge.EVENT_BUS.unregister(listener); }
    };

    private final EventRegistrar registrar;
    private final List<Subscription> subscriptions = new ArrayList<Subscription>();
    private final Map<Object, Subscription> byListener = new IdentityHashMap<Object, Subscription>();
    private boolean active;

    public ModuleSubscriptionScope() { this(FORGE); }

    ModuleSubscriptionScope(EventRegistrar registrar) {
        if (registrar == null) throw new IllegalArgumentException("Event registrar is required");
        this.registrar = registrar;
    }

    synchronized void activate() {
        if (active) throw new IllegalStateException("Subscription scope is already active");
        active = true;
    }

    public synchronized boolean isActive() { return active; }

    public Subscription subscribe(Object listener) {
        if (listener == null) throw new IllegalArgumentException("Listener is required");
        synchronized (this) {
            if (!active) throw new IllegalStateException("Subscription scope is not active");
            if (byListener.containsKey(listener)) {
                throw new IllegalArgumentException("Listener is already subscribed in this scope");
            }
            try {
                registrar.register(listener);
            } catch (Throwable registrationFailure) {
                try { registrar.unregister(listener); }
                catch (Throwable cleanupFailure) { registrationFailure.addSuppressed(cleanupFailure); }
                if (registrationFailure instanceof RuntimeException) throw (RuntimeException) registrationFailure;
                if (registrationFailure instanceof Error) throw (Error) registrationFailure;
                throw new IllegalStateException("Event subscription failed", registrationFailure);
            }
            Subscription subscription = new Subscription(listener);
            subscriptions.add(subscription);
            byListener.put(listener, subscription);
            return subscription;
        }
    }

    public void unsubscribe(Object listener) {
        if (listener == null) return;
        Subscription subscription;
        synchronized (this) { subscription = byListener.get(listener); }
        if (subscription != null) subscription.close();
    }

    @Override
    public void close() {
        List<Subscription> closing;
        synchronized (this) {
            if (!active) return;
            active = false;
            closing = new ArrayList<Subscription>(subscriptions);
            subscriptions.clear();
            byListener.clear();
        }

        Throwable failure = null;
        for (int i = closing.size() - 1; i >= 0; i--) {
            try {
                closing.get(i).closeRegistration();
            } catch (Throwable cleanupFailure) {
                if (failure == null) failure = cleanupFailure;
                else failure.addSuppressed(cleanupFailure);
            }
        }
        if (failure != null) {
            throw new IllegalStateException("One or more event subscriptions could not be removed", failure);
        }
    }

    public final class Subscription implements AutoCloseable {
        private final Object listener;
        private boolean closed;

        private Subscription(Object listener) { this.listener = listener; }

        @Override public void close() {
            synchronized (ModuleSubscriptionScope.this) {
                if (closed) return;
                closed = true;
                subscriptions.remove(this);
                byListener.remove(listener);
            }
            registrar.unregister(listener);
        }

        private void closeRegistration() {
            synchronized (ModuleSubscriptionScope.this) {
                if (closed) return;
                closed = true;
            }
            registrar.unregister(listener);
        }
    }
}
