package com.stockwise;

import com.stockwise.controller.InventoryController;
import com.stockwise.util.DataStore;
import com.stockwise.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }
        DataStore store = new DataStore();
        InventoryController controller = new InventoryController(store);
        SwingUtilities.invokeLater(() -> new MainFrame(controller).setVisible(true));
    }
}
