package com.steroidsv2.client.module;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

public final class ModuleLifecycleTest {
    @Test
    public void scopeMustBeActiveAndCloseIsIdempotent() {
        final List<Object> registered = new ArrayList<Object>();
        final List<Object> unregistered = new ArrayList<Object>();
        ModuleSubscriptionScope scope = new ModuleSubscriptionScope(registrar(registered, unregistered, null));
        Object listener = new Object();
        try {
            scope.subscribe(listener);
            fail("Expected inactive scope to reject subscriptions");
        } catch (IllegalStateException expected) { }

        scope.activate();
        ModuleSubscriptionScope.Subscription subscription = scope.subscribe(listener);
        assertTrue(scope.isActive());
        assertEquals(1, registered.size());
        subscription.close();
        subscription.close();
        scope.close();
        scope.close();
        assertFalse(scope.isActive());
        assertEquals(1, unregistered.size());
    }

    @Test
    public void partialRegistrationFailureIsRolledBack() {
        final int[] removals = {0};
        ModuleSubscriptionScope scope = new ModuleSubscriptionScope(new ModuleSubscriptionScope.EventRegistrar() {
            @Override public void register(Object listener) {
                throw new IllegalStateException("registration failed after partial work");
            }
            @Override public void unregister(Object listener) { removals[0]++; }
        });
        scope.activate();
        try {
            scope.subscribe(new Object());
            fail("Expected registration failure");
        } catch (IllegalStateException expected) {
            assertEquals("registration failed after partial work", expected.getMessage());
        }
        assertEquals(1, removals[0]);
        assertTrue(scope.isActive());
        scope.close();
    }

    @Test
    public void closeAttemptsEverySubscriptionAfterOneCleanupFails() {
        final List<Object> registered = new ArrayList<Object>();
        final List<Object> unregistered = new ArrayList<Object>();
        Object failing = new Object();
        ModuleSubscriptionScope scope = new ModuleSubscriptionScope(registrar(registered, unregistered, failing));
        scope.activate();
        Object other = new Object();
        scope.subscribe(failing);
        scope.subscribe(other);
        try {
            scope.close();
            fail("Expected aggregated cleanup failure");
        } catch (IllegalStateException expected) {
            assertEquals("test cleanup failure", expected.getCause().getMessage());
        }
        assertEquals(2, unregistered.size());
        assertFalse(scope.isActive());
        scope.close();
        assertEquals(2, unregistered.size());
    }

    @Test
    public void reenabledScopeCanOwnFreshSubscriptions() {
        final List<Object> registered = new ArrayList<Object>();
        final List<Object> unregistered = new ArrayList<Object>();
        ModuleSubscriptionScope scope = new ModuleSubscriptionScope(registrar(registered, unregistered, null));
        Object first = new Object();
        scope.activate();
        scope.subscribe(first);
        scope.close();
        Object second = new Object();
        scope.activate();
        scope.subscribe(second);
        scope.close();
        assertEquals(2, registered.size());
        assertEquals(2, unregistered.size());
    }

    private static ModuleSubscriptionScope.EventRegistrar registrar(
            final List<Object> registered, final List<Object> unregistered, final Object failing) {
        return new ModuleSubscriptionScope.EventRegistrar() {
            @Override public void register(Object listener) { registered.add(listener); }
            @Override public void unregister(Object listener) {
                unregistered.add(listener);
                if (listener == failing) throw new IllegalStateException("test cleanup failure");
            }
        };
    }

    @Test
    public void notificationsSubscriptionFollowsEnableDisableAndReenable() {
        final List<Object> registered = new ArrayList<Object>();
        final List<Object> unregistered = new ArrayList<Object>();
        ModuleSubscriptionScope scope = new ModuleSubscriptionScope(registrar(registered, unregistered, null));
        final NotificationsModule module = new NotificationsModule(ModuleSource.S);
        ModuleDescriptor descriptor = new ModuleDescriptor("Notifications", ModuleCategory.RENDER,
                ModuleSource.S, new ModuleFactory() {
            @Override public ClientModule create(ModuleContext context) { return module; }
        });
        module.attachContext(new ModuleContext(descriptor, new ModuleManager(), scope));

        scope.activate();
        module.onEnable();
        assertEquals(1, registered.size());
        assertSame(module, registered.get(0));
        module.onDisable();
        scope.close();
        scope.close();
        assertEquals(1, unregistered.size());

        scope.activate();
        module.onEnable();
        assertEquals(2, registered.size());
        module.onDisable();
        scope.close();
        assertEquals(2, unregistered.size());
    }

    @Test
    public void setEnabledDeliversToggleEventsAcrossDisableAndReenable() {
        ModuleManager manager = new ModuleManager();
        ToggleListener listener = new ToggleListener();
        ClientModule source = new ClientModule("Lifecycle source", "Toggle producer",
                ModuleCategory.MISC, ModuleSource.CUSTOM) { };
        manager.register(listener);
        manager.register(source);

        listener.setEnabled(true);
        source.setEnabled(true);
        assertEquals(1, listener.receivedEvents);

        listener.setEnabled(false);
        source.setEnabled(false);
        assertEquals(1, listener.receivedEvents);

        listener.setEnabled(true);
        source.setEnabled(true);
        assertEquals(2, listener.receivedEvents);
        listener.setEnabled(false);
    }

    private static final class ToggleListener extends ClientModule {
        private int receivedEvents;
        private ToggleListener() {
            super("Lifecycle listener", "Receives module toggle events",
                    ModuleCategory.MISC, ModuleSource.CUSTOM);
        }
        @Override public void onEnable() { registerEventListener(this); }
        @Override public void onDisable() { unregisterEventListener(this); }
        @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
        public void onToggle(ModuleToggleEvent event) {
            if (event.module != this) receivedEvents++;
        }
    }

    @Test
    public void disableHookReleasesModuleOwnedTemporaryState() {
        CleanupModule module = new CleanupModule();
        module.onEnable();
        assertTrue(module.temporaryStateOwned);
        module.onDisable();
        assertFalse(module.temporaryStateOwned);
    }

    public static final class CleanupModule extends ClientModule {
        private boolean temporaryStateOwned;
        private CleanupModule() {
            super("Lifecycle test", "Test module cleanup contract", ModuleCategory.MISC, ModuleSource.CUSTOM);
        }
        @Override public void onEnable() { temporaryStateOwned = true; }
        @Override public void onDisable() { temporaryStateOwned = false; }
    }
}
