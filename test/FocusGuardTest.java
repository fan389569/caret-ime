package com.zhufan.smartinputlite;

import java.util.Arrays;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.util.function.BooleanSupplier;
import com.sun.jna.platform.win32.WinUser.INPUT;

// No real key events are sent.
public class FocusGuardTest {
    static void check(boolean pass) {
        if (!pass) throw new AssertionError();
    }

    static void sequence(byte[] keys, int... expected) {
        check(FocusGuard.submit(() -> true, keys, events -> {
            int[] actual = new int[events.length];
            for (int i = 0; i < events.length; i++) {
                INPUT event = events[i];
                event.write();
                event.read();
                check(event.type.intValue() == INPUT.INPUT_KEYBOARD);
                int vk = event.input.ki.wVk.intValue();
                actual[i] = event.input.ki.dwFlags.intValue() == 2 ? -vk : vk;
            }
            check(Arrays.equals(expected, actual));
            return true;
        }));
    }

    public static void main(String[] args) throws Exception {
        byte[] shift = {16};
        byte[] fallback = {17, 32};
        sequence(shift, 135,-135,16,-16);
        sequence(fallback, 135,-135,17,32,-32,-17);
        boolean[] focus = {true};
        BooleanSupplier guard = () -> focus[0];
        check(guard.getAsBoolean());
        focus[0] = false;
        for (byte[] keys : new byte[][] {shift, fallback}) {
            check(!FocusGuard.submit(guard, keys, events -> { throw new AssertionError("sent after focus loss"); }));
        }
        check(!FocusGuard.submit(() -> true, shift, events -> false));
        check(!FocusGuard.ownsForeground(new JPanel()));
        SwingUtilities.invokeAndWait(() -> check(!FocusGuard.ownsForeground(new JPanel())));
        // Exercise the actual retry callback without ever allowing a native send.
        var schedule = Ime.class.getDeclaredMethod("scheduleVerify", int.class, BooleanSupplier.class);
        var target = Ime.class.getDeclaredField("desired");
        var timer = Ime.class.getDeclaredField("verifyTimer");
        schedule.setAccessible(true);
        target.setAccessible(true);
        timer.setAccessible(true);
        SwingUtilities.invokeAndWait(() -> {
            try {
                for (int round : new int[]{0, 1}) {
                    target.set(null, Boolean.TRUE);
                    schedule.invoke(null, round, guard);
                    var t = (javax.swing.Timer) timer.get(null);
                    t.getActionListeners()[0].actionPerformed(new java.awt.event.ActionEvent(t, 0, "test"));
                    check(timer.get(null) == null && target.get(null) == null);
                }
            } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
        });
        System.out.println("PASS: both retry rounds cancelled");
        System.out.println("PASS: 2 sequences, 2 focus-loss blocks, rejected send, off-EDT, hidden component");
    }
}
