package inventory.view;

import javax.swing.*;
import java.awt.*;

/** Custom-painted bar chart (units sold per month). */
public class BarChart extends JPanel {
    private String[] labels = {};
    private int[] values = {};

    public BarChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 240));
    }

    public void setData(String[] labels, int[] values) {
        this.labels = labels;
        this.values = values;
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int left = 44, right = 8, top = 16, bottom = 28;
        int w = getWidth() - left - right, h = getHeight() - top - bottom;
        if (values.length == 0 || w <= 0 || h <= 0) { g2.dispose(); return; }

        int max = 0, maxIdx = 0;
        for (int i = 0; i < values.length; i++) if (values[i] > max) { max = values[i]; maxIdx = i; }
        int scale = Math.max(20, ((max + 19) / 20) * 20);

        g2.setFont(Theme.SMALL);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = top + h - h * i / 4;
            g2.setColor(Theme.BORDER);
            g2.drawLine(left, y, left + w, y);
            g2.setColor(Theme.MUTED);
            String s = String.valueOf(scale * i / 4);
            g2.drawString(s, left - 8 - fm.stringWidth(s), y + 4);
        }

        double slot = (double) w / values.length;
        int barW = (int) Math.min(44, slot * 0.5);
        for (int i = 0; i < values.length; i++) {
            int bh = (int) Math.round((double) h * values[i] / scale);
            int x = (int) (left + slot * i + (slot - barW) / 2);
            int y = top + h - bh;
            g2.setColor(i == maxIdx ? Theme.PRIMARY : Theme.PRIMARY_LIGHT);
            g2.fillRoundRect(x, y, barW, bh, 10, 10);
            g2.fillRect(x, y + Math.min(bh, 10), barW, Math.max(0, bh - Math.min(bh, 10)));   // square bottom corners
            g2.setColor(Theme.TEXT);
            String v = String.valueOf(values[i]);
            g2.drawString(v, x + (barW - fm.stringWidth(v)) / 2, y - 5);
            g2.setColor(Theme.MUTED);
            String lbl = i < labels.length ? labels[i] : "";
            g2.drawString(lbl, x + (barW - fm.stringWidth(lbl)) / 2, top + h + 18);
        }
        g2.dispose();
    }
}
