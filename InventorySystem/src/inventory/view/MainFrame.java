package inventory.view;

import inventory.controller.InventoryController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Application shell: purple sidebar, top bar (global search + alerts) and a card layout of screens. */
public class MainFrame extends JFrame {
    private final InventoryController c;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, NavButton> nav = new LinkedHashMap<>();
    private final List<Refreshable> screens = new ArrayList<>();
    private final InventoryPanel inventoryPanel;
    private final Ui.PillButton alertsButton = new Ui.PillButton("Alerts: 0", Theme.GREEN, Theme.GREEN, true);
    private final JLabel alertBar = new JLabel();
    private Timer alertTimer;

    public MainFrame(InventoryController c) {
        super("StockWise - Inventory & Stock Management System");
        this.c = c;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 840);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);

        content.setOpaque(false);
        inventoryPanel = new InventoryPanel(c);
        addScreen("Dashboard", new DashboardPanel(c));
        addScreen("Inventory", inventoryPanel);
        addScreen("Sales", new SalesPanel(c));
        addScreen("Restock Queue", new RestockPanel(c));
        addScreen("Reports", new ReportsPanel(c));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setBackground(Theme.BG);
        main.setBorder(new EmptyBorder(18, 26, 14, 26));
        main.add(buildTopBar(), BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        alertBar.setOpaque(true);
        alertBar.setBackground(Theme.AMBER_BG);
        alertBar.setForeground(Theme.AMBER);
        alertBar.setFont(Theme.BOLD);
        alertBar.setBorder(new EmptyBorder(10, 16, 10, 16));
        alertBar.setVisible(false);
        main.add(alertBar, BorderLayout.SOUTH);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);

        c.addChangeListener(this::refreshAll);
        c.setAlertHandler(this::showAlert);
        refreshAll();
        show("Dashboard");
    }

    private void addScreen(String name, JPanel panel) {
        content.add(panel, name);
        screens.add((Refreshable) panel);
    }

    private void show(String name) {
        cards.show(content, name);
        nav.forEach((k, b) -> b.markSelected(k.equals(name)));
    }

    private JComponent buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Theme.PRIMARY);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(26, 16, 20, 16));
        side.setPreferredSize(new Dimension(236, 100));

        JLabel logo = new JLabel("StockWise");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logo.setForeground(Color.WHITE);
        logo.setBorder(new EmptyBorder(0, 10, 2, 0));
        logo.setAlignmentX(LEFT_ALIGNMENT);
        JLabel tag = new JLabel("Inventory & Stock Manager");
        tag.setFont(Theme.SMALL);
        tag.setForeground(new Color(255, 255, 255, 170));
        tag.setBorder(new EmptyBorder(0, 11, 28, 0));
        tag.setAlignmentX(LEFT_ALIGNMENT);
        side.add(logo);
        side.add(tag);

        for (String name : new String[]{"Dashboard", "Inventory", "Sales", "Restock Queue", "Reports"}) {
            NavButton b = new NavButton(name);
            b.addActionListener(e -> show(name));
            nav.put(name, b);
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }
        side.add(Box.createVerticalGlue());
        JLabel foot = new JLabel("v1.0  -  Java Swing, MVC");
        foot.setFont(Theme.SMALL);
        foot.setForeground(new Color(255, 255, 255, 150));
        foot.setBorder(new EmptyBorder(0, 10, 0, 0));
        side.add(foot);
        return side;
    }

    private JComponent buildTopBar() {
        JPanel bar = Ui.transparent(new BorderLayout());
        Ui.SearchField global = new Ui.SearchField("Search products by name...  (press Enter)", 32);
        global.addActionListener(e -> {
            inventoryPanel.setSearch(global.getText());
            show("Inventory");
        });
        bar.add(global, BorderLayout.WEST);
        alertsButton.addActionListener(e -> show("Restock Queue"));
        alertsButton.setToolTipText("Products below their minimum stock level");
        bar.add(alertsButton, BorderLayout.EAST);
        return bar;
    }

    private void refreshAll() {
        for (Refreshable r : screens) r.refresh();
        int n = c.lowStock().size();
        alertsButton.setText("Alerts: " + n);
        if (n > 0) alertsButton.recolor(Theme.AMBER, Theme.AMBER); else alertsButton.recolor(Theme.GREEN, Theme.GREEN);
    }

    /** Non-blocking notification banner at the bottom of the window. */
    private void showAlert(String message) {
        alertBar.setText("!  " + message);
        alertBar.setVisible(true);
        if (alertTimer != null) alertTimer.stop();
        alertTimer = new Timer(6000, e -> alertBar.setVisible(false));
        alertTimer.setRepeats(false);
        alertTimer.start();
    }

    private static class NavButton extends JButton {
        private boolean selected, hover;
        NavButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(LEFT);
            setFont(Theme.BOLD.deriveFont(14f));
            setBorder(new EmptyBorder(12, 14, 12, 14));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(new Color(255, 255, 255, 200));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }
        void markSelected(boolean s) { selected = s; setForeground(s ? Color.WHITE : new Color(255, 255, 255, 200)); repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected || hover) {
                g2.setColor(new Color(255, 255, 255, selected ? 55 : 25));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
