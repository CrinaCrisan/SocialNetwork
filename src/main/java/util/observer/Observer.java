package util.observer;

/**
 * An object that wants to be told when an {@link Observable} changes.
 */
public interface Observer {
    /**
     * Called by the observable after every change of its data.
     */
    void update();
}
