package inventory;

import inventory.controller.InventoryController;
import inventory.model.InventoryModel;
import inventory.model.SampleData;
import inventory.view.MainFrame;

import javax.swing.*;

/** Entry point: wires Model -> Controller -> View together (MVC). */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            InventoryModel model = new InventoryModel();
            SampleData.load(model);
            InventoryController controller = new InventoryController(model);
            new MainFrame(controller).setVisible(true);
        });
    }
}
