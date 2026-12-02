package inventory.view;

import inventory.controller.InventoryController;
import inventory.model.Product;
import inventory.model.SaleRecord;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Point-of-sale form plus the transaction history (a linked list, newest first). */
public class SalesPanel extends JPanel implements Refreshable {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private final InventoryController c;
    private final JComboBox<Product> products = new JComboBox<>();
    private final JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JLabel preview = Ui.label(" ", Theme.BOLD, Theme.PRIMARY);
    private final Ui.SimpleTableModel model = new Ui.SimpleTableModel("Sale ID", "Date & time", "Product", "Qty", "Total");
    private final JTable table = Ui.table(model);
    private final JLabel summary = Ui.muted(" ");
    private boolean loading;

    public SalesPanel(InventoryController c) {
        this.c = c;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        add(Ui.pageHeader("Sales", "Record a sale - stock, history and alerts update instantly."), BorderLayout.NORTH);

        Ui.Card form = new Ui.Card();
        form.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));
        products.setPreferredSize(new Dimension(340, 38));
        products.setFont(Theme.BODY);
        products.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                Product p = (Product) v;
                return super.getListCellRendererComponent(l, p == null ? "" : p.getId() + "  -  " + p.getName() + "   (" + p.getStock() + " in stock)", i, s, f);
            }
        });
        qty.setPreferredSize(new Dimension(80, 38));
        Ui.PillButton sell = Ui.primary("Complete Sale");
        form.add(Ui.muted("Product"));
        form.add(products);
        form.add(Ui.muted("Quantity"));
        form.add(qty);
        form.add(sell);
        form.add(preview);

        Ui.Card history = new Ui.Card();
        history.setLayout(new BorderLayout(0, 8));
        history.add(Ui.heading("Transaction History"), BorderLayout.NORTH);
        Ui.widths(table, 90, 190, 300, 70, 140);
        history.add(Ui.scroll(table), BorderLayout.CENTER);
        history.add(summary, BorderLayout.SOUTH);

        JPanel center = Ui.transparent(new BorderLayout(0, 14));
        center.add(form, BorderLayout.NORTH);
        center.add(history, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        products.addActionListener(e -> updatePreview());
        qty.addChangeListener(e -> updatePreview());
        sell.addActionListener(e -> {
            Product p = (Product) products.getSelectedItem();
            if (p == null) { Ui.warn(this, "Choose a product first."); return; }
            try {
                SaleRecord s = c.recordSale(p.getId(), (Integer) qty.getValue());
                qty.setValue(1);
                summary.setText("Sale " + s.getSaleId() + " completed: " + s.getQuantity() + " x " + s.getProductName() + " = " + Theme.money(s.getTotal()));
            } catch (IllegalArgumentException ex) { Ui.warn(this, ex.getMessage()); }
        });
        refresh();
    }

    private void updatePreview() {
        if (loading) return;
        Product p = (Product) products.getSelectedItem();
        if (p == null) { preview.setText(" "); return; }
        preview.setText("Total: " + Theme.money(p.getPrice() * (Integer) qty.getValue()));
    }

    @Override public void refresh() {
        loading = true;
        Product prev = (Product) products.getSelectedItem();
        products.removeAllItems();
        Product reselect = null;
        for (Product p : c.getProducts()) {
            products.addItem(p);
            if (prev != null && p.getId().equals(prev.getId())) reselect = p;
        }
        if (reselect != null) products.setSelectedItem(reselect);
        loading = false;
        updatePreview();

        List<Object[]> rows = new ArrayList<>();
        for (SaleRecord s : c.getSales())
            rows.add(new Object[]{s.getSaleId(), s.getTime().format(FMT), s.getProductName(), s.getQuantity(), Theme.money(s.getTotal())});
        model.setRows(rows);
    }
}
