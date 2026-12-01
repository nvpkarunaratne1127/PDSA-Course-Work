import controller.InventoryController;
import model.Inventory;
import view.MainView;

import javax.swing.SwingUtilities;

/** Entry point: builds the Model, View and Controller and connects them. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainView.applyLookAndFeel();
            Inventory model = new Inventory();
            model.loadSampleData();
            MainView view = new MainView();
            new InventoryController(model, view);
            view.setVisible(true);
        });
    }
}
