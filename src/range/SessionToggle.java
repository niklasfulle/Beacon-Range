package range;

import java.lang.ref.WeakReference;

/** Only the connection that opted in may display the overlay. */
public final class SessionToggle<T> {
    private WeakReference<T> active = new WeakReference<>(null);

    public boolean enabled(T connection) {
        return connection != null && active.get() == connection;
    }

    public boolean toggle(T connection) {
        active = new WeakReference<>(enabled(connection) ? null : connection);
        return enabled(connection);
    }
}
