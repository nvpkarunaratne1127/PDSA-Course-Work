package view;

import model.Prediction;
import model.Product;
import model.StockRequest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * VIEW: Swing window only. It never touches the Inventory model's logic.
 * It shows data it is given, exposes the user's input as text, and lets the
 * controller attach listeners to its buttons. All colours, fonts and layout live here.
 */
public class MainView extends JFrame {

    // ------------------------------------------------------------- theme
    private static final Color PRIMARY = new Color(0x1F3A5F);
    private static final Color ACCENT = new Color(0x2A9D8F);
    private static final Color GREEN = new Color(0x2E9E5B);
    private static final Color BLUE = new Color(0x2F6FDE);
    private static final Color RED = new Color(0xD64550);
    private static final Color ORANGE = new Color(0xE08A1E);
    private static final Color GRAY = new Color(0x6B7280);
    private static final Color BG = new Color(0xF3F5F9);
    private static final Color BORDER = new Color(0xD9DEE7);
    private static final Color ROW_ALT = new Color(0xF6F9FC);
    private static final Color TEXT = new Color(0x1F2937);

    /** Call once before creating the window (done in Main). */
    public static void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
            UIManager.put("nimbusSelectionBackground", ACCENT);
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }
    }

    // --------------------------------------------------------- Products tab
    private final JTextField idField = field(9);
    private final JTextField nameField = field(16);
    private final JTextField priceField = field(9);
    private final JTextField qtyField = field(7);
    private final HintField searchField = new HintField("Search by ID or product name...", 22);
    private final JButton addBtn = new ActionButton("Add Product", GREEN);
    private final JButton updateBtn = new ActionButton("Update Stock", BLUE);
    private final JButton deleteBtn = new ActionButton("Delete", RED);
    private final JButton clearBtn = new ActionButton("Clear Form", GRAY);
    private final JButton searchBtn = new ActionButton("Search", BLUE);
    private final JButton showAllBtn = new ActionButton("Show All", GRAY);
    private final DefaultTableModel productModel = table("ID", "Name", "Price (Rs.)", "Stock");
    private final JTable productTable = new JTable(productModel);

    // ------------------------------------------------ Requests & sales tab
    private final JTextField reqIdField = field(9);
    private final JTextField reqAmountField = field(7);
    private final JButton addReqBtn = new ActionButton("Add Request", GREEN);
    private final JButton processReqBtn = new ActionButton("Process Next", BLUE);
    private final DefaultTableModel pendingModel = table("Queue position", "Product ID", "Amount");
    private final JTable pendingTable = new JTable(pendingModel);
    private final JTextField saleIdField = field(9);
    private final JTextField saleUnitsField = field(7);
    private final JButton saleBtn = new ActionButton("Record Sale", GREEN);

    // ------------------------------------------------------- Low stock tab
    private final JTextField thresholdField = field("20", 7);
    private final JButton lowBtn = new ActionButton("Check Low Stock", ORANGE);
    private final DefaultTableModel lowModel = table("ID", "Name", "Stock");
    private final JTable lowTable = new JTable(lowModel);

    // ------------------------------------------------------ Prediction tab
    private final JTextField leadField = field("7", 7);
    private final JTextField coverField = field("14", 7);
    private final JButton predictBtn = new ActionButton("Predict Restock", ACCENT);
    private final DefaultTableModel predModel =
            table("Priority", "Product", "Avg sales/day", "Stock lasts (days)", "Suggested order");
    private final JTable predTable = new JTable(predModel);

    // --------------------------------------------------- summary + status
    private final JLabel productsValue = new JLabel("0");
    private final JLabel unitsValue = new JLabel("0");
    private final JLabel pendingValue = new JLabel("0");
    private final JLabel statusLabel = new JLabel("Ready");

    public MainView() {
        super("Inventory & Stock Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 740);
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);

        JPanel north = new JPanel(new BorderLayout());
        north.add(buildHeader(), BorderLayout.NORTH);
        north.add(buildSummary(), BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 13f));
        tabs.addTab("Products", buildProductsTab());
        tabs.addTab("Requests & Sales", buildRequestsTab());
        tabs.addTab("Low Stock Alert", buildLowStockTab());
        tabs.addTab("Restock Prediction", buildPredictionTab());

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BG);
        center.setBorder(new EmptyBorder(0, 14, 6, 14));
        center.add(tabs, BorderLayout.CENTER);

        statusLabel.setForeground(TEXT);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER), new EmptyBorder(7, 14, 7, 14)));

        getContentPane().setBackground(BG);
        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        styleTables();
        wireUiShortcuts();
    }

    // ------------------------------------------------------------ layout
    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, PRIMARY, getWidth(), 0, new Color(0x2B5C8A)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, ACCENT), new EmptyBorder(14, 18, 14, 18)));

        JLabel title = new JLabel("Inventory & Stock Management");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Track stock, handle supplier requests and predict what to reorder");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 13f));
        subtitle.setForeground(new Color(0xCFE0F2));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);
        header.add(text, BorderLayout.WEST);
        return header;
    }

    private JComponent buildSummary() {
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setBackground(BG);
        row.setBorder(new EmptyBorder(12, 14, 10, 14));
        row.add(statCard("Products", productsValue, BLUE));
        row.add(statCard("Total units in stock", unitsValue, GREEN));
        row.add(statCard("Pending stock requests", pendingValue, ORANGE));
        return row;
    }

    private JPanel statCard(String caption, JLabel value, Color accent) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 5, 0, 0, accent), new EmptyBorder(8, 12, 8, 12))));
        value.setFont(value.getFont().deriveFont(Font.BOLD, 24f));
        value.setForeground(accent);
        JLabel cap = new JLabel(caption);
        cap.setForeground(GRAY);
        p.add(value);
        p.add(cap);
        return p;
    }

    private JPanel buildProductsTab() {
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        fields.setOpaque(false);
        fields.add(labeled("Product ID", idField));
        fields.add(labeled("Name", nameField));
        fields.add(labeled("Price (Rs.)", priceField));
        fields.add(labeled("Stock quantity", qtyField));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(addBtn); actions.add(updateBtn); actions.add(deleteBtn); actions.add(clearBtn);

        JPanel details = card("Product details  (click a row below to edit it)");
        details.setLayout(new BorderLayout(0, 10));
        details.add(fields, BorderLayout.CENTER);
        details.add(actions, BorderLayout.SOUTH);

        JPanel searchRow = card("Find products");
        searchRow.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.add(searchField); searchRow.add(searchBtn); searchRow.add(showAllBtn);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(details);
        top.add(Box.createVerticalStrut(8));
        top.add(searchRow);

        return tabPage(top, tableCard("Available stock", productTable));
    }

    private JPanel buildRequestsTab() {
        JPanel reqRow = card("Stock requests  (handled first in, first out)");
        reqRow.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        reqRow.add(labeled("Product ID", reqIdField));
        reqRow.add(labeled("Amount to add", reqAmountField));
        reqRow.add(buttonBelowLabel(addReqBtn));
        reqRow.add(buttonBelowLabel(processReqBtn));

        JPanel saleRow = card("Record a day's sale  (this feeds the restock prediction)");
        saleRow.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        saleRow.add(labeled("Product ID", saleIdField));
        saleRow.add(labeled("Units sold", saleUnitsField));
        saleRow.add(buttonBelowLabel(saleBtn));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(reqRow);
        top.add(Box.createVerticalStrut(8));
        top.add(saleRow);

        return tabPage(top, tableCard("Pending requests (front of the queue is first)", pendingTable));
    }

    private JPanel buildLowStockTab() {
        JPanel row = card("Low stock alert");
        row.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        row.add(labeled("Alert when stock is below", thresholdField));
        row.add(buttonBelowLabel(lowBtn));
        return tabPage(row, tableCard("Products running low", lowTable));
    }

    private JPanel buildPredictionTab() {
        JPanel row = card("Sales-based restock prediction");
        row.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        row.add(labeled("Supplier lead time (days)", leadField));
        row.add(labeled("Days of stock to hold", coverField));
        row.add(buttonBelowLabel(predictBtn));

        JLabel legend = new JLabel("Red = stock lasts under 3 days, orange = under 6 days. Most urgent products are listed first.");
        legend.setForeground(GRAY);
        legend.setFont(legend.getFont().deriveFont(Font.ITALIC, 12f));
        legend.setBorder(new EmptyBorder(0, 4, 0, 0));

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(row, BorderLayout.CENTER);
        top.add(legend, BorderLayout.SOUTH);
        return tabPage(top, tableCard("Restock priority", predTable));
    }

    // ------------------------------------------------------ layout helpers
    private static JPanel tabPage(JComponent top, JComponent center) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(12, 4, 4, 4));
        p.add(top, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    private static JPanel card(String title) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        javax.swing.border.TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER), " " + title + " ");
        tb.setTitleColor(PRIMARY);
        tb.setTitleFont(p.getFont().deriveFont(Font.BOLD, 12f));
        p.setBorder(BorderFactory.createCompoundBorder(tb, new EmptyBorder(6, 8, 8, 8)));
        return p;
    }

    private static JPanel tableCard(String title, JTable t) {
        JPanel p = card(title);
        p.setLayout(new BorderLayout());
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private static JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setForeground(GRAY);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 12f));
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    /** Lines a button up with the text fields that have a label above them. */
    private static JPanel buttonBelowLabel(JButton b) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.add(new JLabel(" "), BorderLayout.NORTH);
        p.add(b, BorderLayout.CENTER);
        return p;
    }

    private static JTextField field(int columns) { return field("", columns); }

    private static JTextField field(String text, int columns) {
        JTextField f = new JTextField(text, columns);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private static DefaultTableModel table(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    // ----------------------------------------------------------- table styling
    private void styleTables() {
        for (JTable t : new JTable[]{productTable, pendingTable, lowTable, predTable}) {
            t.setRowHeight(28);
            t.setShowGrid(false);
            t.setIntercellSpacing(new Dimension(0, 0));
            t.setFillsViewportHeight(true);
            t.setSelectionBackground(new Color(0xCFE8E5));
            t.setSelectionForeground(TEXT);
            t.getTableHeader().setReorderingAllowed(false);
            t.getTableHeader().setDefaultRenderer(new HeaderRenderer());
            t.setDefaultRenderer(Object.class, new ZebraRenderer());
        }
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // low stock: the stock number is shown in red
        lowTable.getColumnModel().getColumn(2).setCellRenderer(new ZebraRenderer() {
            @Override protected void customize(Object v, boolean selected) {
                setForeground(RED);
                setFont(getFont().deriveFont(Font.BOLD));
            }
        });

        // prediction: colour "Stock lasts (days)" by urgency
        predTable.getColumnModel().getColumn(3).setCellRenderer(new ZebraRenderer() {
            @Override protected void customize(Object v, boolean selected) {
                try {
                    double days = Double.parseDouble(String.valueOf(v));
                    if (days < 3) setForeground(RED);
                    else if (days < 6) setForeground(ORANGE);
                    setFont(getFont().deriveFont(Font.BOLD));
                } catch (NumberFormatException ignored) { }
            }
        });

        // clicking a product row fills the form so Update / Delete are easy
        productTable.getSelectionModel().addListSelectionListener(e -> {
            int row = productTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                idField.setText(String.valueOf(productModel.getValueAt(row, 0)));
                nameField.setText(String.valueOf(productModel.getValueAt(row, 1)));
                priceField.setText(String.valueOf(productModel.getValueAt(row, 2)));
                qtyField.setText(String.valueOf(productModel.getValueAt(row, 3)));
            }
        });
    }

    private void wireUiShortcuts() {
        // pressing Enter in these fields clicks the matching button
        searchField.addActionListener(e -> searchBtn.doClick());
        reqAmountField.addActionListener(e -> addReqBtn.doClick());
        saleUnitsField.addActionListener(e -> saleBtn.doClick());
        thresholdField.addActionListener(e -> lowBtn.doClick());
        coverField.addActionListener(e -> predictBtn.doClick());
        clearBtn.addActionListener(e -> clearProductForm());

        addBtn.setToolTipText("Add a new product using the details above");
        updateBtn.setToolTipText("Change the stock quantity of the product with this ID");
        deleteBtn.setToolTipText("Remove the product with this ID");
        processReqBtn.setToolTipText("Apply the oldest request in the queue");
        lowBtn.setToolTipText("List products below the entered quantity");
        predictBtn.setToolTipText("Estimate which products will run out soon");
    }

    // ---------------------------------------------- input (read by controller)
    public String getIdInput() { return idField.getText(); }
    public String getNameInput() { return nameField.getText(); }
    public String getPriceInput() { return priceField.getText().trim(); }
    public String getQtyInput() { return qtyField.getText().trim(); }
    public String getSearchInput() { return searchField.getText(); }
    public String getRequestIdInput() { return reqIdField.getText(); }
    public String getRequestAmountInput() { return reqAmountField.getText().trim(); }
    public String getSaleIdInput() { return saleIdField.getText(); }
    public String getSaleUnitsInput() { return saleUnitsField.getText().trim(); }
    public String getThresholdInput() { return thresholdField.getText().trim(); }
    public String getLeadTimeInput() { return leadField.getText().trim(); }
    public String getCoverDaysInput() { return coverField.getText().trim(); }

    public void clearProductForm() {
        idField.setText(""); nameField.setText(""); priceField.setText(""); qtyField.setText("");
        productTable.clearSelection();
    }

    // -------------------------------------------- output (called by controller)
    public void showProducts(List<Product> products) {
        productModel.setRowCount(0);
        for (Product p : products)
            productModel.addRow(new Object[]{p.getId(), p.getName(), String.format("%.2f", p.getPrice()), p.getQuantity()});
    }

    public void showPendingRequests(List<StockRequest> requests) {
        pendingModel.setRowCount(0);
        int pos = 1;
        for (StockRequest r : requests)
            pendingModel.addRow(new Object[]{pos++, r.getProductId(), r.getAmount()});
    }

    public void showLowStock(List<Product> products) {
        lowModel.setRowCount(0);
        for (Product p : products)
            lowModel.addRow(new Object[]{p.getId(), p.getName(), p.getQuantity()});
    }

    public void showPredictions(List<Prediction> predictions) {
        predModel.setRowCount(0);
        int rank = 1;
        for (Prediction p : predictions)
            predModel.addRow(new Object[]{rank++, p.getProduct().getName(),
                    String.format("%.1f", p.getAvgDailySales()),
                    String.format("%.1f", p.getDaysLeft()), p.getSuggestedOrder()});
    }

    /** Numbers for the three cards at the top. */
    public void showSummary(int productCount, int totalUnits, int pendingRequests) {
        productsValue.setText(String.valueOf(productCount));
        unitsValue.setText(String.valueOf(totalUnits));
        pendingValue.setText(String.valueOf(pendingRequests));
    }

    public void setStatus(String message) {
        statusLabel.setForeground(new Color(0x1B6B4F));
        statusLabel.setText("  " + message);
    }

    public void showError(String message) {
        statusLabel.setForeground(RED);
        statusLabel.setText("  " + message);
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    /** Yes / No question; returns true when the user chooses Yes. */
    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ------------------------------- listener hooks (controller attaches here)
    public void onAdd(java.awt.event.ActionListener l) { addBtn.addActionListener(l); }
    public void onUpdate(java.awt.event.ActionListener l) { updateBtn.addActionListener(l); }
    public void onDelete(java.awt.event.ActionListener l) { deleteBtn.addActionListener(l); }
    public void onSearch(java.awt.event.ActionListener l) { searchBtn.addActionListener(l); }
    public void onShowAll(java.awt.event.ActionListener l) { showAllBtn.addActionListener(l); }
    public void onAddRequest(java.awt.event.ActionListener l) { addReqBtn.addActionListener(l); }
    public void onProcessRequest(java.awt.event.ActionListener l) { processReqBtn.addActionListener(l); }
    public void onRecordSale(java.awt.event.ActionListener l) { saleBtn.addActionListener(l); }
    public void onLowStock(java.awt.event.ActionListener l) { lowBtn.addActionListener(l); }
    public void onPredict(java.awt.event.ActionListener l) { predictBtn.addActionListener(l); }

    // ========================================================= custom widgets
    /** Rounded coloured button with a hover effect. */
    private static class ActionButton extends JButton {
        private final Color base;
        private boolean hover;

        ActionButton(String text, Color base) {
            super(text);
            this.base = base;
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(Font.BOLD, 13f));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 16, 8, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = getModel().isPressed() ? base.darker().darker() : hover ? base.darker() : base;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Text field that shows grey hint text while empty. */
    private static class HintField extends JTextField {
        private final String hint;

        HintField(String hint, int columns) {
            super(columns);
            this.hint = hint;
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 8, 5, 8)));
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x9CA3AF));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }
    }

    /** Table header: dark blue with white bold text. */
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() { setOpaque(true); }

        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                                 boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, false, false, row, col);
            setBackground(PRIMARY);
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(Font.BOLD, 13f));
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(LEFT);
            return this;
        }
    }

    /** Table cells with alternating row colours; subclasses can tweak a cell via customize(). */
    private static class ZebraRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                                 boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(LEFT);
            setFont(t.getFont());
            setForeground(TEXT);
            if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
            customize(v, sel);
            return this;
        }

        protected void customize(Object value, boolean selected) { }
    }
}
