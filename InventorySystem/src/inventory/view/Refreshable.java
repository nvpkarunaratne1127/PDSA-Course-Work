package inventory.view;

/** Implemented by every screen so the frame can re-sync it whenever the model changes. */
public interface Refreshable {
    void refresh();
}
