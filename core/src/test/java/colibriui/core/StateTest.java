package colibriui.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class StateTest {

    @Test
    void notifiesOnChange() {
        State<Integer> count = State.of(0);
        AtomicInteger notifications = new AtomicInteger();
        count.observe(notifications::incrementAndGet);

        count.set(1);
        count.set(2);

        assertEquals(2, notifications.get());
        assertEquals(2, count.get());
    }

    @Test
    void doesNotNotifyWhenValueIsEqual() {
        State<String> state = State.of("hola");
        AtomicInteger notifications = new AtomicInteger();
        state.observe(notifications::incrementAndGet);

        state.set(new String("hola"));

        assertEquals(0, notifications.get());
    }

    @Test
    void updateAppliesFunction() {
        State<Integer> count = State.of(10);
        count.update(n -> n + 5);
        assertEquals(15, count.get());
    }

    @Test
    void unsubscribeStopsNotifications() {
        State<Integer> count = State.of(0);
        AtomicInteger notifications = new AtomicInteger();
        Runnable listener = notifications::incrementAndGet;
        count.observe(listener);
        count.set(1);
        count.unsubscribe(listener);
        count.set(2);
        assertEquals(1, notifications.get());
    }
}
