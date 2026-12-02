package inventory.view;

import inventory.model.Product;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** Reusable, consistently-styled UI building blocks. */
public final class Ui {
    private Ui() {}

    // ------------------------------------------------------------------ containers
    /** White rounded card with a soft border. */
    public static class Card extends JPanel {
        public Card() {
            setOpaque(false);
            setBackground(Theme.CARD);
            setBorder(new EmptyBorder(16, 18, 16, 18));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 22, 22));
            g2.setColor(Theme.BORDER);
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 22, 22));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Small rounded badge, e.g. the glyph on a stat card. */
    public static class Chip extends JLabel {
        private final Color bg;
        public Chip(String text, Color bg, Color fg) {
            super(text, SwingConstants.CENTER);
            this.bg = bg;
            setForeground(fg);
            setFont(Theme.TINY_BOLD);
            setOpaque(false);
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ buttons & inputs
    public static class PillButton extends JButton {
        private Color bg, fg;
        private final boolean outlined;
        private boolean hover;

        public PillButton(String text, Color bg, Color fg, boolean outlined) {
            super(text);
            this.bg = bg; this.fg = fg; this.outlined = outlined;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(fg);
            setFont(Theme.BOLD);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }

        public void recolor(Color bg, Color fg) { this.bg = bg; this.fg = fg; setForeground(fg); repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = getHeight();
            if (outlined) {
                g2.setColor(hover ? Theme.PRIMARY_SOFT : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.setColor(bg);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            } else {
                Color c = getModel().isPressed() ? bg.darker().darker() : hover ? bg.darker() : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            }
            g2.dispose();
            setForeground(isEnabled() ? fg : Theme.MUTED);
            super.paintComponent(g);
        }
    }

    public static PillButton primary(String t) { return new PillButton(t, Theme.PRIMARY, Color.WHITE, false); }
    public static PillButton outline(String t) { return new PillButton(t, Theme.PRIMARY, Theme.PRIMARY, true); }
    public static PillButton danger(String t)  { return new PillButton(t, Theme.RED, Theme.RED, true); }

    /** Rounded text field with built-in placeholder text. */
    public static class SearchField extends JTextField {
        private final String placeholder;
        public SearchField(String placeholder, int columns) {
            super(columns);
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(Theme.BODY);
            setBorder(new EmptyBorder(10, 16, 10, 16));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.setColor(isFocusOwner() ? Theme.PRIMARY : Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D p = (Graphics2D) g.create();
                p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                p.setColor(Theme.MUTED);
                p.setFont(getFont());
                p.drawString(placeholder, getInsets().left, (getHeight() + p.getFontMetrics().getAscent() - p.getFontMetrics().getDescent()) / 2);
                p.dispose();
            }
        }
    }

    // ------------------------------------------------------------------ labels & headers
    public static JLabel title(String t)   { return label(t, Theme.H1, Theme.TEXT); }
    public static JLabel heading(String t) { return label(t, Theme.H2, Theme.TEXT); }
    public static JLabel muted(String t)   { return label(t, Theme.SMALL, Theme.MUTED); }
    public static JLabel label(String t, Font f, Color c) {
        JLabel l = new JLabel(t);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    /** Page title + subtitle on the left, action buttons on the right. */
    public static JPanel pageHeader(String title, String subtitle, Component... actions) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(4, 0, 14, 0));
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title(title));
        JLabel sub = muted(subtitle);
        sub.setBorder(new EmptyBorder(2, 1, 0, 0));
        left.add(sub);
        p.add(left, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        for (Component c : actions) right.add(c);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ------------------------------------------------------------------ tables
    public static class SimpleTableModel extends javax.swing.table.AbstractTableModel {
        private final String[] cols;
        private List<Object[]> rows = new ArrayList<>();
        public SimpleTableModel(String... cols) { this.cols = cols; }
        public void setRows(List<Object[]> r) { rows = r; fireTableDataChanged(); }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Object getValueAt(int r, int c) { return rows.get(r)[c]; }
        @Override public boolean isCellEditable(int r, int c) { return false; }
    }

    private static final Border CELL_BORDER = new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(0xF0EEF8)), new EmptyBorder(0, 12, 0, 12));

    public static JTable table(TableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(42);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFont(Theme.BODY);
        t.setForeground(Theme.TEXT);
        t.setSelectionBackground(Theme.PRIMARY_SOFT);
        t.setSelectionForeground(Theme.TEXT);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                setBackground(sel ? Theme.PRIMARY_SOFT : Color.WHITE);
                setForeground(Theme.TEXT);
                setBorder(CELL_BORDER);
                return this;
            }
        });

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 40));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setBackground(new Color(0xFAF9FE));
                setForeground(Theme.MUTED);
                setFont(Theme.TINY_BOLD);
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });
        return t;
    }

    public static void widths(JTable t, int... w) {
        for (int i = 0; i < w.length && i < t.getColumnCount(); i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        if (c instanceof JTable) sp.setColumnHeaderView(((JTable) c).getTableHeader());
        return sp;
    }

    /** Draws the coloured "In Stock / Low Stock / Out of Stock" pill inside a table cell. */
    public static class StatusRenderer extends JPanel implements TableCellRenderer {
        private Product.Status status;
        public StatusRenderer() { setOpaque(true); setBorder(new MatteBorder(0, 0, 1, 0, new Color(0xF0EEF8))); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            status = v instanceof Product.Status ? (Product.Status) v : null;
            setBackground(sel ? Theme.PRIMARY_SOFT : Color.WHITE);
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (status == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(Theme.TINY_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            String text = status.getLabel();
            int w = fm.stringWidth(text) + 24, h = 24, x = 12, y = (getHeight() - h) / 2;
            g2.setColor(Theme.statusBg(status));
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(Theme.statusFg(status));
            g2.drawString(text, x + 12, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ misc helpers
    public static void onChange(JTextComponent c, Runnable r) {
        c.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }

    public static void warn(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "StockWise", JOptionPane.INFORMATION_MESSAGE);
    }

    /** ID stored in column 0 of the selected row, or null. */
    public static String selectedId(JTable t) {
        int r = t.getSelectedRow();
        return r < 0 ? null : String.valueOf(t.getValueAt(r, 0));
    }

    public static void selectId(JTable t, String id) {
        if (id == null) return;
        for (int i = 0; i < t.getRowCount(); i++)
            if (id.equals(String.valueOf(t.getValueAt(i, 0)))) { t.setRowSelectionInterval(i, i); return; }
    }

    public static JPanel transparent(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }
}
