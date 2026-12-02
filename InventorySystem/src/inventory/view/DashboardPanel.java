package inventory.view;

import inventory.algorithms.Analytics;
import inventory.controller.InventoryController;
import inventory.model.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Overview screen: KPI cards, monthly demand chart, stock distribution and the "needs attention" list. */
public class DashboardPanel extends JPanel implements Refreshable {
    private final InventoryController c;
    private final JLabel lblProducts = value(), lblUnits = value(), lblLow = value(), lblRevenue = value();
    private final BarChart bar = new BarChart();
    private final DonutChart donut = new DonutChart();
    private final Ui.SimpleTableModel model =
            new Ui.SimpleTableModel("SKU", "Product", "Category", "Stock", "Reorder Point", "Status", "Forecast / mo", "Suggested Qty");
    private final JTable table = Ui.table(model);
    private final JLabel attentionCount = new JLabel();

    public DashboardPanel(InventoryController c) {
        this.c = c;
        setOpaque(false);
        setLayout(new BorderLayout());

        JPanel body = Ui.transparent(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.weightx = 1;
        body.add(Ui.pageHeader("Dashboard", "A live overview of your stock, sales and what needs action today."), g);

        JPanel stats = Ui.transparent(new GridLayout(1, 4, 16, 0));
        stats.add(statCard("Total Products", lblProducts, "SKU", Theme.PRIMARY_SOFT, Theme.PRIMARY));
        stats.add(statCard("Units In Stock", lblUnits, "QTY", Theme.GREEN_BG, Theme.GREEN));
        stats.add(statCard("Low / Out of Stock", lblLow, "!", Theme.AMBER_BG, Theme.AMBER));
        stats.add(statCard("Sales Revenue", lblRevenue, "Rs", new Color(0xDBEAFE), new Color(0x1D4ED8)));
        g.gridy = 1; g.insets = new Insets(0, 0, 16, 0);
        body.add(stats, g);

        Ui.Card barCard = new Ui.Card();
        barCard.setLayout(new BorderLayout(0, 6));
        barCard.add(Ui.heading("Monthly Sales Volume"), BorderLayout.NORTH);
        barCard.add(bar, BorderLayout.CENTER);
        Ui.Card donutCard = new Ui.Card();
        donutCard.setLayout(new BorderLayout(0, 6));
        donutCard.add(Ui.heading("Stock Distribution"), BorderLayout.NORTH);
        donutCard.add(donut, BorderLayout.CENTER);
        g.gridy = 2; g.gridwidth = 1; g.weightx = 0.62; g.weighty = 0; g.insets = new Insets(0, 0, 16, 16);
        body.add(barCard, g);
        g.gridx = 1; g.weightx = 0.38; g.insets = new Insets(0, 0, 16, 0);
        body.add(donutCard, g);

        Ui.Card att = new Ui.Card();
        att.setLayout(new BorderLayout(0, 10));
        JPanel head = Ui.transparent(new BorderLayout());
        JPanel hl = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        hl.add(Ui.heading("Needs Attention"));
        attentionCount.setFont(Theme.TINY_BOLD);
        hl.add(attentionCount);
        head.add(hl, BorderLayout.WEST);
        JPanel hr = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Ui.PillButton req = Ui.primary("Request Restock");
        Ui.PillButton all = Ui.outline("Queue All Low Stock");
        req.addActionListener(e -> requestSelected());
        all.addActionListener(e -> {
            int n = c.queueAllLowStock();
            Ui.info(this, n == 0 ? "Everything that needs stock is already in the restock queue."
                                 : n + " restock request(s) added to the queue.");
        });
        hr.add(all); hr.add(req);
        head.add(hr, BorderLayout.EAST);
        att.add(head, BorderLayout.NORTH);
        table.getColumnModel().getColumn(5).setCellRenderer(new Ui.StatusRenderer());
        Ui.widths(table, 70, 230, 110, 70, 100, 130, 100, 110);
        JScrollPane sp = Ui.scroll(table);
        sp.setPreferredSize(new Dimension(100, 260));
        att.add(sp, BorderLayout.CENTER);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.weightx = 1; g.weighty = 1; g.insets = new Insets(0, 0, 8, 0);
        body.add(att, g);

        JScrollPane page = new JScrollPane(body);
        page.setBorder(null);
        page.setOpaque(false);
        page.getViewport().setOpaque(false);
        page.getVerticalScrollBar().setUnitIncrement(18);
        add(page, BorderLayout.CENTER);
        refresh();
    }

    private void requestSelected() {
        String id = Ui.selectedId(table);
        if (id == null) { Ui.warn(this, "Select a product in the table first."); return; }
        try {
            inventory.model.RestockRequest r = c.requestRestock(id);
            Ui.info(this, "Queued " + r.getQuantity() + " units of " + r.getProductName() + " (" + r.getRequestId() + ").");
        } catch (IllegalArgumentException ex) { Ui.warn(this, ex.getMessage()); }
    }

    private static JLabel value() {
        JLabel l = new JLabel("0");
        l.setFont(Theme.BIG);
        l.setForeground(Theme.TEXT);
        return l;
    }

    private JComponent statCard(String title, JLabel val, String glyph, Color chipBg, Color chipFg) {
        Ui.Card card = new Ui.Card();
        card.setLayout(new BorderLayout(0, 6));
        JPanel top = Ui.transparent(new BorderLayout());
        top.add(Ui.muted(title), BorderLayout.WEST);
        top.add(new Ui.Chip(glyph, chipBg, chipFg), BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    @Override public void refresh() {
        List<Product> all = c.getProducts();
        int units = 0, healthy = 0, low = 0, out = 0;
        for (Product p : all) {
            units += p.getStock();
            switch (p.getStatus()) { case HEALTHY: healthy++; break; case LOW: low++; break; default: out++; }
        }
        lblProducts.setText(String.valueOf(all.size()));
        lblUnits.setText(String.format("%,d", units));
        lblLow.setText(String.valueOf(low + out));
        lblRevenue.setText(Theme.money(c.totalRevenue()).replace(".00", ""));
        bar.setData(Analytics.lastMonthLabels(6), Analytics.monthlyDemand(all));
        donut.setData(healthy, low, out);

        String selected = Ui.selectedId(table);
        List<Product> needs = c.lowStock();
        List<Object[]> rows = new ArrayList<>();
        for (Product p : needs)
            rows.add(new Object[]{p.getId(), p.getName(), p.getCategory(), p.getStock(), p.getMinStock(),
                    p.getStatus(), c.forecast(p) + " units", c.suggestedQty(p)});
        model.setRows(rows);
        Ui.selectId(table, selected);
        attentionCount.setText(needs.size() + " items");
        attentionCount.setForeground(Theme.AMBER);
    }
}
