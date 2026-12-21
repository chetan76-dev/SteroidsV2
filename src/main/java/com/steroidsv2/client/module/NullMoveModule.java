package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Resolves opposing movement key states during input dispatch, before the player samples them. */
public final class NullMoveModule extends ClientModule {
    private boolean previousForward;
    private boolean previousBack;
    private boolean previousLeft;
    private boolean previousRight;
    private boolean preferForward = true;
    private boolean preferLeft = true;

    public NullMoveModule(ModuleSource source) {
        super("Null Move", "Resolves opposing movement keys using the most recently pressed direction.",
                ModuleCategory.MOVEMENT, source);
    }

    @Override
    public void onEnable() {
        resetTracking();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        restorePhysicalKeyStates();
        resetTracking();
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;
        if (Keyboard.getEventKeyState()) {
            updatePreference(mc, Keyboard.getEventKey());
        }
        resolveMovementKeys(mc);
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;
        int button = Mouse.getEventButton();
        if (button >= 0 && Mouse.getEventButtonState()) {
            updatePreference(mc, button - 100);
        }
        resolveMovementKeys(mc);
    }

    private void updatePreference(Minecraft mc, int pressedKeyCode) {
        if (pressedKeyCode == mc.gameSettings.keyBindForward.getKeyCode()) preferForward = true;
        if (pressedKeyCode == mc.gameSettings.keyBindBack.getKeyCode()) preferForward = false;
        if (pressedKeyCode == mc.gameSettings.keyBindLeft.getKeyCode()) preferLeft = true;
        if (pressedKeyCode == mc.gameSettings.keyBindRight.getKeyCode()) preferLeft = false;
    }

    private void resolveMovementKeys(Minecraft mc) {
        if (mc.currentScreen != null) {
            restorePhysicalKeyStates(mc);
            resetTracking();
            return;
        }

        KeyBinding forward = mc.gameSettings.keyBindForward;
        KeyBinding back = mc.gameSettings.keyBindBack;
        KeyBinding left = mc.gameSettings.keyBindLeft;
        KeyBinding right = mc.gameSettings.keyBindRight;
        boolean forwardDown = isPhysicallyDown(forward);
        boolean backDown = isPhysicallyDown(back);
        boolean leftDown = isPhysicallyDown(left);
        boolean rightDown = isPhysicallyDown(right);

        if (forwardDown && !previousForward) preferForward = true;
        if (backDown && !previousBack) preferForward = false;
        if (leftDown && !previousLeft) preferLeft = true;
        if (rightDown && !previousRight) preferLeft = false;
        previousForward = forwardDown;
        previousBack = backDown;
        previousLeft = leftDown;
        previousRight = rightDown;

        boolean[] forwardState = resolvePair(forwardDown, backDown, preferForward);
        boolean[] strafeState = resolvePair(leftDown, rightDown, preferLeft);
        KeyBinding.setKeyBindState(forward.getKeyCode(), forwardState[0]);
        KeyBinding.setKeyBindState(back.getKeyCode(), forwardState[1]);
        KeyBinding.setKeyBindState(left.getKeyCode(), strafeState[0]);
        KeyBinding.setKeyBindState(right.getKeyCode(), strafeState[1]);
    }

    static boolean[] resolvePair(boolean firstDown, boolean secondDown, boolean preferFirst) {
        if (firstDown && secondDown) {
            return preferFirst ? new boolean[]{true, false} : new boolean[]{false, true};
        }
        return new boolean[]{firstDown, secondDown};
    }

    private boolean isPhysicallyDown(KeyBinding binding) {
        int keyCode = binding.getKeyCode();
        if (keyCode >= 0) return keyCode != 0 && Keyboard.isKeyDown(keyCode);
        int mouseButton = keyCode + 100;
        return mouseButton >= 0 && Mouse.isButtonDown(mouseButton);
    }

    private void restorePhysicalKeyStates() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) restorePhysicalKeyStates(mc);
    }

    private void restorePhysicalKeyStates(Minecraft mc) {
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(),
                isPhysicallyDown(mc.gameSettings.keyBindForward));
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(),
                isPhysicallyDown(mc.gameSettings.keyBindBack));
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindLeft.getKeyCode(),
                isPhysicallyDown(mc.gameSettings.keyBindLeft));
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindRight.getKeyCode(),
                isPhysicallyDown(mc.gameSettings.keyBindRight));
    }

    private void resetTracking() {
        previousForward = previousBack = previousLeft = previousRight = false;
        preferForward = true;
        preferLeft = true;
    }
}
