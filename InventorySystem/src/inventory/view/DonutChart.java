package inventory.view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;

/** Custom-painted donut chart showing the stock distribution. */
public class DonutChart extends JPanel {
    private final int[] v = new int[3];
    private final String[] names = {"In Stock", "Low Stock", "Out of Stock"};
    private final Color[] colors = {new Color(0x22C55E), new Color(0xF59E0B), new Color(0xEF4444)};

    public DonutChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(300, 240));
    }

    public void setData(int healthy, int low, int out) {
        v[0] = healthy; v[1] = low; v[2] = out;
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int total = v[0] + v[1] + v[2];
        int legendH = 28;
        int size = Math.min(getWidth() - 20, getHeight() - legendH - 10);
        if (size < 60) { g2.dispose(); return; }
        int x = (getWidth() - size) / 2, y = 4;
        float stroke = size * 0.15f;
        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        double d = size - stroke;

        if (total == 0) {
            g2.setColor(Theme.BORDER);
            g2.draw(new Arc2D.Double(x + stroke / 2, y + stroke / 2, d, d, 0, 360, Arc2D.OPEN));
        } else {
            double start = 90;
            for (int i = 0; i < 3; i++) {
                if (v[i] == 0) continue;
                double ext = -360.0 * v[i] / total;
                g2.setColor(colors[i]);
                g2.draw(new Arc2D.Double(x + stroke / 2, y + stroke / 2, d, d, start, ext, Arc2D.OPEN));
                start += ext;
            }
        }

        g2.setStroke(new BasicStroke(1));
        g2.setFont(Theme.BIG);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.TEXT);
        String t = String.valueOf(total);
        int cy = y + size / 2;
        g2.drawString(t, getWidth() / 2 - fm.stringWidth(t) / 2, cy + 6);
        g2.setFont(Theme.SMALL);
        fm = g2.getFontMetrics();
        g2.setColor(Theme.MUTED);
        String s = "products";
        g2.drawString(s, getWidth() / 2 - fm.stringWidth(s) / 2, cy + 24);

        // legend
        int totalW = 0;
        String[] items = new String[3];
        for (int i = 0; i < 3; i++) { items[i] = names[i] + " " + v[i]; totalW += fm.stringWidth(items[i]) + 26; }
        int lx = (getWidth() - totalW) / 2, ly = getHeight() - 10;
        for (int i = 0; i < 3; i++) {
            g2.setColor(colors[i]);
            g2.fillOval(lx, ly - 9, 10, 10);
            g2.setColor(Theme.TEXT);
            g2.drawString(items[i], lx + 15, ly);
            lx += fm.stringWidth(items[i]) + 26;
        }
        g2.dispose();
    }
}
