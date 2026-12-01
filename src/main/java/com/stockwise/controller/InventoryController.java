package controller;

import model.Inventory;
import model.Product;
import view.MainView;

import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLLER: connects the View and the Model.
 * It reads what the user typed from the view, validates the numbers,
 * calls the model, then tells the view what to display.
 */
public class InventoryController {
    private final Inventory model;
    private final MainView view;

    public InventoryController(Inventory model, MainView view) {
        this.model = model;
        this.view = view;
        attachListeners();
        refreshAll();
    }

    private void attachListeners() {
        view.onAdd(e -> guard(() -> {
            model.addProduct(view.getIdInput(), view.getNameInput(),
                    Double.parseDouble(view.getPriceInput()), Integer.parseInt(view.getQtyInput()));
            view.clearProductForm();
            refreshAll();
            view.setStatus("Product added.");
        }));

        view.onUpdate(e -> guard(() -> {
            model.updateStock(view.getIdInput(), Integer.parseInt(view.getQtyInput()));
            refreshAll();
            view.setStatus("Stock updated.");
        }));

        view.onDelete(e -> guard(() -> {
            if (!view.confirm("Delete product " + view.getIdInput().trim().toUpperCase() + "?")) return;
            model.deleteProduct(view.getIdInput());
            view.clearProductForm();
            refreshAll();
            view.setStatus("Product deleted.");
        }));

        view.onSearch(e -> guard(() -> {
            String q = view.getSearchInput();
            if (q.trim().isEmpty()) { refreshAll(); return; }
            Product byId = model.searchById(q);               // O(1) HashMap lookup first
            List<Product> results = new ArrayList<>();
            if (byId != null) results.add(byId);
            else results = model.searchByName(q);              // otherwise linear name search
            view.showProducts(results);
            view.setStatus(results.size() + " match(es) found.");
        }));

        view.onShowAll(e -> guard(() -> { refreshAll(); view.setStatus("Showing all products."); }));

        view.onAddRequest(e -> guard(() -> {
            model.addStockRequest(view.getRequestIdInput(), Integer.parseInt(view.getRequestAmountInput()));
            refreshAll();
            view.setStatus("Request added to the queue.");
        }));

        view.onProcessRequest(e -> guard(() -> {
            String result = model.processNextRequest();
            refreshAll();
            view.setStatus(result);
        }));

        view.onRecordSale(e -> guard(() -> {
            model.recordSale(view.getSaleIdInput(), Integer.parseInt(view.getSaleUnitsInput()));
            refreshAll();
            view.setStatus("Sale recorded.");
        }));

        view.onLowStock(e -> guard(() -> {
            List<Product> low = model.lowStockAlert(Integer.parseInt(view.getThresholdInput()));
            view.showLowStock(low);
            view.setStatus(low.isEmpty() ? "All products are above the threshold." : low.size() + " product(s) low on stock.");
        }));

        view.onPredict(e -> guard(() -> {
            var predictions = model.predictRestock(
                    Integer.parseInt(view.getLeadTimeInput()), Integer.parseInt(view.getCoverDaysInput()));
            view.showPredictions(predictions);
            view.setStatus(predictions.isEmpty() ? "No products need restocking in that time." : predictions.size() + " product(s) need restocking.");
        }));
    }

    private void refreshAll() {
        List<Product> all = model.getAllProducts();
        int totalUnits = 0;
        for (Product p : all) totalUnits += p.getQuantity();
        int pending = model.getPendingRequests().size();
        view.showProducts(all);
        view.showPendingRequests(model.getPendingRequests());
        view.showSummary(all.size(), totalUnits, pending);
    }

    /** Runs an action and turns bad input into a friendly error message. */
    private void guard(Runnable action) {
        try {
            action.run();
        } catch (NumberFormatException ex) {
            view.showError("Please enter valid numbers in the numeric fields.");
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        }
    }
}
