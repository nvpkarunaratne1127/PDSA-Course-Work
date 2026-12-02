package inventory.view;

import inventory.algorithms.Analytics;
import inventory.controller.InventoryController;
import inventory.model.Product;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Product performance analysis, demand forecast and CSV export. */
public class ReportsPanel extends JPanel implements Refreshable {
    private final InventoryController c;
    private final JLabel kRevenue = kpi(), kTop = kpi(), kLow = kpi(), kCat = kpi();
    private final Ui.SimpleTableModel model = new Ui.SimpleTableModel(
            "Rank", "Product", "Units Sold", "Revenue", "Share", "Stock", "Status", "Forecast / mo", "Suggested Reorder");
    private final JTable table = Ui.table(model);

    public ReportsPanel(InventoryController c) {
        this.c = c;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        Ui.PillButton summary = Ui.outline("View Summary");
        Ui.PillButton export = Ui.primary("Export CSV");
        summary.addActionListener(e -> {
            JTextArea ta = new JTextArea(c.generateSummary(), 20, 56);
            ta.setEditable(false);
            ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Inventory summary", JOptionPane.PLAIN_MESSAGE);
        });
        export.addActionListener(e -> exportCsv());

        JPanel north = Ui.transparent(new BorderLayout());
        north.add(Ui.pageHeader("Reports", "Sales analysis ranks products; the moving average predicts next month's demand.", summary, export), BorderLayout.NORTH);
        JPanel kpis = Ui.transparent(new GridLayout(1, 4, 16, 0));
        kpis.add(kpiCard("Total Revenue (all products)", kRevenue));
        kpis.add(kpiCard("Best Seller", kTop));
        kpis.add(kpiCard("Needs Restock", kLow));
        kpis.add(kpiCard("Top Category by Revenue", kCat));
        north.add(kpis, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        Ui.Card card = new Ui.Card();
        card.setLayout(new BorderLayout(0, 8));
        card.add(Ui.heading("Product Performance"), BorderLayout.NORTH);
        table.getColumnModel().getColumn(6).setCellRenderer(new Ui.StatusRenderer());
        Ui.widths(table, 70, 220, 100, 130, 70, 60, 120, 130, 150);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
        refresh();
    }

    private static JLabel kpi() { return Ui.label(" ", new Font("Segoe UI", Font.BOLD, 18), Theme.TEXT); }

    private JComponent kpiCard(String title, JLabel value) {
        Ui.Card card = new Ui.Card();
        card.setLayout(new BorderLayout(0, 4));
        card.add(Ui.muted(title), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private void exportCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("inventory_report.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            c.exportReport(fc.getSelectedFile());
            Ui.info(this, "Report saved to " + fc.getSelectedFile().getAbsolutePath());
        } catch (Exception ex) { Ui.warn(this, "Could not save the file: " + ex.getMessage()); }
    }

    @Override public void refresh() {
        List<Analytics.Performance> perf = c.analyse();
        List<Object[]> rows = new ArrayList<>();
        double total = 0;
        for (Analytics.Performance r : perf) {
            Product p = r.product;
            total += r.revenue;
            rows.add(new Object[]{r.rank, p.getName(), p.getUnitsSold(), Theme.money(r.revenue),
                    String.format("%.1f%%", r.sharePercent), p.getStock(), p.getStatus(),
                    c.forecast(p) + " units", c.lowStock().contains(p) ? c.suggestedQty(p) + " units" : "-"});
        }
        model.setRows(rows);
        kRevenue.setText(Theme.money(total).replace(".00", ""));
        kTop.setText(perf.isEmpty() ? "-" : perf.get(0).product.getName());
        kLow.setText(c.lowStock().size() + " products");
        String best = "-";
        double bestVal = -1;
        for (Map.Entry<String, Double> e : c.revenueByCategory().entrySet())
            if (e.getValue() > bestVal) { bestVal = e.getValue(); best = e.getKey(); }
        kCat.setText(best);
    }
}
