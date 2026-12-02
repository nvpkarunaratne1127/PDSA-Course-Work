package inventory.view;

import inventory.controller.InventoryController;
import inventory.controller.InventoryController.SearchMode;
import inventory.controller.InventoryController.SortMode;
import inventory.model.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Full product list with search, sort and add / edit / delete / sell / restock actions. */
public class InventoryPanel extends JPanel implements Refreshable {
    private final InventoryController c;
    private final Ui.SearchField search = new Ui.SearchField("Search products...", 22);
    private final JComboBox<SearchMode> searchMode = new JComboBox<>(SearchMode.values());
    private final JComboBox<SortMode> sortBox = new JComboBox<>(SortMode.values());
    private final Ui.SimpleTableModel model =
            new Ui.SimpleTableModel("SKU", "Product", "Category", "Price", "Stock", "Min", "Sold", "Status");
    private final JTable table = Ui.table(model);
    private final JLabel info = Ui.muted(" ");

    public InventoryPanel(InventoryController c) {
        this.c = c;
        setOpaque(false);
        setLayout(new BorderLayout(0, 10));

        Ui.PillButton add = Ui.primary("+ Add Product");
        Ui.PillButton edit = Ui.outline("Edit");
        Ui.PillButton del = Ui.danger("Delete");
        Ui.PillButton sell = Ui.outline("Record Sale");
        Ui.PillButton restock = Ui.outline("Request Restock");
        add.addActionListener(e -> productForm(null));
        edit.addActionListener(e -> withSelection(this::productForm));
        del.addActionListener(e -> withSelection(this::deleteProduct));
        sell.addActionListener(e -> withSelection(this::sellProduct));
        restock.addActionListener(e -> withSelection(p -> {
            try {
                inventory.model.RestockRequest r = c.requestRestock(p.getId());
                Ui.info(this, "Queued " + r.getQuantity() + " units of " + p.getName() + " (forecast-based quantity).");
            } catch (IllegalArgumentException ex) { Ui.warn(this, ex.getMessage()); }
        }));

        JPanel north = Ui.transparent(new BorderLayout());
        north.add(Ui.pageHeader("Inventory", "Search, sort and manage every product in one place.", sell, restock, edit, del, add), BorderLayout.NORTH);

        JPanel controls = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        for (JComboBox<?> cb : new JComboBox<?>[]{searchMode, sortBox}) { cb.setFont(Theme.BODY); cb.setPreferredSize(new Dimension(250, 38)); }
        searchMode.setPreferredSize(new Dimension(210, 38));
        controls.add(search);
        controls.add(searchMode);
        controls.add(Ui.muted("Sort by"));
        controls.add(sortBox);
        north.add(controls, BorderLayout.CENTER);
        north.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(north, BorderLayout.NORTH);

        table.getColumnModel().getColumn(7).setCellRenderer(new Ui.StatusRenderer());
        Ui.widths(table, 70, 240, 120, 110, 70, 60, 70, 130);
        Ui.Card card = new Ui.Card();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(6, 6, 6, 6));
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        info.setBorder(new EmptyBorder(2, 6, 0, 0));
        add(info, BorderLayout.SOUTH);

        Ui.onChange(search, this::apply);
        searchMode.addActionListener(e -> apply());
        sortBox.addActionListener(e -> apply());
        apply();
    }

    /** Called by the top-bar search box. */
    public void setSearch(String text) {
        searchMode.setSelectedItem(SearchMode.NAME_LINEAR);
        search.setText(text);
    }

    private void apply() {
        String selected = Ui.selectedId(table);
        List<Product> result = c.search(search.getText(), (SearchMode) searchMode.getSelectedItem());
        result = c.sort(result, (SortMode) sortBox.getSelectedItem());
        List<Object[]> rows = new ArrayList<>();
        for (Product p : result)
            rows.add(new Object[]{p.getId(), p.getName(), p.getCategory(), Theme.money(p.getPrice()),
                    p.getStock(), p.getMinStock(), p.getUnitsSold(), p.getStatus()});
        model.setRows(rows);
        Ui.selectId(table, selected);
        info.setText(c.getAlgorithmInfo() + "   |   " + result.size() + " of " + c.getProducts().size() + " products shown");
    }

    @Override public void refresh() { apply(); }

    private void withSelection(java.util.function.Consumer<Product> action) {
        String id = Ui.selectedId(table);
        Product p = id == null ? null : c.getProduct(id);     // HashMap lookup
        if (p == null) { Ui.warn(this, "Select a product in the table first."); return; }
        action.accept(p);
    }

    private void deleteProduct(Product p) {
        int ok = JOptionPane.showConfirmDialog(this, "Delete \"" + p.getName() + "\"? This cannot be undone.",
                "Delete product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.OK_OPTION) c.deleteProduct(p.getId());
    }

    private void sellProduct(Product p) {
        JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(new JLabel(p.getName() + "  -  " + p.getStock() + " in stock @ " + Theme.money(p.getPrice())));
        form.add(new JLabel("Quantity sold:"));
        form.add(qty);
        if (JOptionPane.showConfirmDialog(this, form, "Record sale", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                != JOptionPane.OK_OPTION) return;
        try { c.recordSale(p.getId(), (Integer) qty.getValue()); }
        catch (IllegalArgumentException ex) { Ui.warn(this, ex.getMessage()); }
    }

    private void productForm(Product existing) {
        JTextField name = new JTextField(existing == null ? "" : existing.getName(), 22);
        JComboBox<String> cat = new JComboBox<>(c.getCategories().toArray(new String[0]));
        cat.setEditable(true);
        cat.setSelectedItem(existing == null ? "" : existing.getCategory());
        JTextField price = new JTextField(existing == null ? "" : String.valueOf(existing.getPrice()));
        JTextField stock = new JTextField(existing == null ? "" : String.valueOf(existing.getStock()));
        JTextField min = new JTextField(existing == null ? "10" : String.valueOf(existing.getMinStock()));
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Product name")); form.add(name);
        form.add(new JLabel("Category")); form.add(cat);
        form.add(new JLabel("Price (Rs.)")); form.add(price);
        form.add(new JLabel("Stock quantity")); form.add(stock);
        form.add(new JLabel("Minimum stock level")); form.add(min);
        while (true) {
            int ok = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add product" : "Edit " + existing.getId(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) return;
            try {
                String category = String.valueOf(cat.getSelectedItem());
                if (existing == null) c.addProduct(name.getText(), category, price.getText(), stock.getText(), min.getText());
                else c.updateProduct(existing.getId(), name.getText(), category, price.getText(), stock.getText(), min.getText());
                return;
            } catch (IllegalArgumentException ex) { Ui.warn(this, ex.getMessage()); }
        }
    }
}
