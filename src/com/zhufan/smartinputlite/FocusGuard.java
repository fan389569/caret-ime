package com.zhufan.smartinputlite;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.DWORD;
import com.sun.jna.platform.win32.WinDef.WORD;
import com.sun.jna.platform.win32.WinUser.INPUT;
import com.sun.jna.platform.win32.WinUser.KEYBDINPUT;

import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Window;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

/** 只允许原编辑器所在的本机窗口接收切换。判断失败时不发送。 */
final class FocusGuard {
    private FocusGuard() {}

    static boolean ownsForeground(Component component) {
        if (!SwingUtilities.isEventDispatchThread() || !component.isShowing()
                || !component.isFocusOwner()) return false;
        Window window = SwingUtilities.getWindowAncestor(component);
        if (window == null || !window.isFocused() || !window.isActive()) return false;
        try {
            Pointer expected = Native.getWindowPointer(window);
            return expected != null && expected.equals(Ime.User32.INSTANCE.GetForegroundWindow());
        } catch (RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    // F24 和切换键一次提交，避免逐键调用之间夹入其他键盘事件。
    static boolean send(BooleanSupplier allowed, byte[] keys) {
        User32 api = User32.INSTANCE;
        return submit(allowed, keys, events ->
                api.SendInput(new DWORD(events.length), events, events[0].size()).intValue() == events.length);
    }

    static boolean submit(BooleanSupplier allowed, byte[] keys, Predicate<INPUT[]> sink) {
        INPUT[] events = (INPUT[]) new INPUT().toArray(2 + 2 * keys.length);
        fill(events[0], 0x87, false);
        fill(events[1], 0x87, true);
        for (int i = 0; i < keys.length; i++) {
            fill(events[2 + i], keys[i], false);
            fill(events[events.length - 1 - i], keys[i], true);
        }
        return allowed.getAsBoolean() && sink.test(events);
    }

    private static void fill(INPUT event, int vk, boolean up) {
        event.type = new DWORD(INPUT.INPUT_KEYBOARD);
        event.input.setType(KEYBDINPUT.class);
        event.input.ki = new KEYBDINPUT();
        event.input.ki.wVk = new WORD(vk);
        event.input.ki.wScan = new WORD(0);
        event.input.ki.dwFlags = new DWORD(up ? KEYBDINPUT.KEYEVENTF_KEYUP : 0);
    }
}
