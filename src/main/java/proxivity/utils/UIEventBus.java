package proxivity.utils;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class UIEventBus {

    public interface Listener {
        void onEvent(String topic);
    }

    private static final List<Listener> listeners = new CopyOnWriteArrayList<>();

    public static void register(Listener l) {
        if (l != null) listeners.add(l);
    }

    public static void unregister(Listener l) {
        if (l != null) listeners.remove(l);
    }

    public static void publish(String topic) {
        for (Listener l : listeners) {
            try {
                l.onEvent(topic);
            } catch (Exception ignored) {}
        }
    }
}
