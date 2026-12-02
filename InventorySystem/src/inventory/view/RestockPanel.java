package inventory.view;

import inventory.controller.InventoryController;
import inventory.model.RestockRequest;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** The FIFO restocking queue: oldest request is always processed first. */
public class RestockPanel extends JPanel implements Refreshable {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM, HH:mm");
    private final InventoryController c;
    private final Ui.SimpleTableModel queueModel = new Ui.SimpleTableModel("Position", "Request ID", "Product", "Quantity", "Requested", "Status");
    private final Ui.SimpleTableModel doneModel = new Ui.SimpleTableModel("Request ID", "Product", "Quantity", "Completed");
    private final JLabel queueTitle = Ui.heading("Pending Requests");

    public RestockPanel(InventoryController c) {
        this.c = c;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        Ui.PillButton auto = Ui.outline("Auto-Queue Low Stock");
        Ui.PillButton next = Ui.primary("Process Next (FIFO)");
        Ui.PillButton all = Ui.outline("Process All");
        auto.addActionListener(e -> {
            int n = c.queueAllLowStock();
            Ui.info(this, n == 0 ? "Nothing new to queue - every low-stock item already has a request."
                                 : n + " request(s) added, quantities based on the 3-month moving-average forecast.");
        });
        next.addActionListener(e -> {
            try {
                RestockRequest r = c.processNextRestock();
                Ui.info(this, r.getRequestId() + " received: +" + r.getQuantity() + " units of " + r.getProductName() + ".");
            } catch (IllegalArgumentException ex) { Ui.warn(this, ex.getMessage()); }
        });
        all.addActionListener(e -> {
            int n = c.processAllRestocks();
            if (n == 0) Ui.warn(this, "The restock queue is empty."); else Ui.info(this, n + " request(s) processed in FIFO order.");
        });
        add(Ui.pageHeader("Restock Queue", "First in, first out: the oldest request is received first.", auto, all, next), BorderLayout.NORTH);

        Ui.Card q = new Ui.Card();
        q.setLayout(new BorderLayout(0, 8));
        q.add(queueTitle, BorderLayout.NORTH);
        JTable qt = Ui.table(queueModel);
        Ui.widths(qt, 70, 90, 280, 90, 120, 100);
        q.add(Ui.scroll(qt), BorderLayout.CENTER);

        Ui.Card d = new Ui.Card();
        d.setLayout(new BorderLayout(0, 8));
        d.add(Ui.heading("Recently Completed"), BorderLayout.NORTH);
        JTable dt = Ui.table(doneModel);
        Ui.widths(dt, 90, 280, 90, 140);
        d.add(Ui.scroll(dt), BorderLayout.CENTER);

        JPanel center = Ui.transparent(new GridLayout(2, 1, 0, 14));
        center.add(q);
        center.add(d);
        add(center, BorderLayout.CENTER);
        refresh();
    }

    @Override public void refresh() {
        List<Object[]> rows = new ArrayList<>();
        int pos = 1;
        for (RestockRequest r : c.getQueue())
            rows.add(new Object[]{"#" + pos++, r.getRequestId(), r.getProductName(), r.getQuantity(), r.getRequestedAt().format(FMT), "Pending"});
        queueModel.setRows(rows);
        queueTitle.setText("Pending Requests (" + rows.size() + ")");

        List<Object[]> done = new ArrayList<>();
        List<RestockRequest> completed = c.getCompleted();
        for (int i = completed.size() - 1; i >= 0; i--) {
            RestockRequest r = completed.get(i);
            done.add(new Object[]{r.getRequestId(), r.getProductName(), r.getQuantity(), r.getProcessedAt().format(FMT)});
        }
        doneModel.setRows(done);
    }
}
