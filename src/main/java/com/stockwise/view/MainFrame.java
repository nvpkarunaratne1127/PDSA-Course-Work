package com.stockwise.view;

import com.stockwise.controller.InventoryController;
import com.stockwise.model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final InventoryController c;
    private final Color navy=new Color(24,39, sixty()), green=new Color(28,160,115), bg=new Color(245,247,250);
    private JTable inventoryTable, salesTable, queueTable, reportTable;
    private DefaultTableModel inventoryModel, salesModel, queueModel, reportModel;
    private JLabel productsValue, stockValue, revenueValue, alertsValue;
    private JTextField searchField;
    private JComboBox<String> sortBox;
    private static int sixty(){return 60;}

    public MainFrame(InventoryController controller){
        this.c=controller; setTitle("StockWise | Inventory Management");setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180,760);setMinimumSize(new Dimension(980,650));setLocationRelativeTo(null);
        getContentPane().setBackground(bg);setLayout(new BorderLayout());
        add(header(),BorderLayout.NORTH);add(sidebar(),BorderLayout.WEST);
        JTabbedPane tabs=new JTabbedPane();tabs.setFont(new Font("Segoe UI",Font.BOLD,13));
        tabs.addTab("Dashboard",dashboard());tabs.addTab("Inventory",inventory());
        tabs.addTab("Sales",sales());tabs.addTab("Restock Queue",restock());tabs.addTab("Reports",reports());
        add(tabs,BorderLayout.CENTER);refreshAll();
    }
    private JPanel header(){
        JPanel p=new JPanel(new BorderLayout());p.setBackground(navy);p.setBorder(new EmptyBorder(15,22,15,22));
        JLabel brand=new JLabel("STOCKWISE");brand.setForeground(Color.WHITE);brand.setFont(new Font("Segoe UI",Font.BOLD,22));
        JLabel sub=new JLabel("  INVENTORY & STOCK CONTROL");sub.setForeground(new Color(190,205,218));sub.setFont(new Font("Segoe UI",Font.PLAIN,11));
        JPanel left=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));left.setOpaque(false);left.add(brand);left.add(sub);
        JLabel status=new JLabel("●  SYSTEM ONLINE");status.setForeground(new Color(130,230,190));status.setFont(new Font("Segoe UI",Font.BOLD,11));
        p.add(left,BorderLayout.WEST);p.add(status,BorderLayout.EAST);return p;
    }
    private JPanel sidebar(){
        JPanel p=new JPanel();p.setPreferredSize(new Dimension(190,10));p.setBackground(new Color(31,49,69));
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBorder(new EmptyBorder(22,15,15,15));
        JLabel label=new JLabel("WORKSPACE");label.setForeground(new Color(155,175,195));label.setFont(new Font("Segoe UI",Font.BOLD,11));label.setBorder(new EmptyBorder(0,5,15,0));p.add(label);
        for(String s:List.of("Overview","Products","Sales","Restocking","Analytics")){
            JLabel item=new JLabel("  •   "+s);item.setForeground(Color.WHITE);item.setFont(new Font("Segoe UI",Font.PLAIN,14));
            item.setBorder(new EmptyBorder(11,5,11,5));p.add(item);
        }
        p.add(Box.createVerticalGlue());
        JLabel footer=new JLabel("<html><font color='#9BAFC1'>STOCKWISE v1.0<br>Java Swing • MVC</font></html>");
        p.add(footer);return p;
    }
    private JPanel page(){JPanel p=new JPanel(new BorderLayout(12,12));p.setBackground(bg);p.setBorder(new EmptyBorder(22,22,22,22));return p;}
    private JPanel dashboard(){
        JPanel p=page();JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        top.add(title("Dashboard","Your business inventory at a glance"),BorderLayout.WEST);
        JButton refresh=button("Refresh",green);refresh.addActionListener(e->refreshAll());top.add(refresh,BorderLayout.EAST);
        JPanel cards=new JPanel(new GridLayout(1,4,12,0));cards.setOpaque(false);
        productsValue=new JLabel("0");stockValue=new JLabel("0");revenueValue=new JLabel("0");alertsValue=new JLabel("0");
        cards.add(metric("TOTAL PRODUCTS",productsValue,"Items in catalogue",new Color(46,119,194)));
        cards.add(metric("STOCK VALUE",stockValue,"Current inventory value",green));
        cards.add(metric("SALES REVENUE",revenueValue,"Recorded sales",new Color(142,99,190)));
        cards.add(metric("LOW STOCK ALERTS",alertsValue,"Need attention",new Color(220,145,48)));
        JPanel content=new JPanel(new GridLayout(1,2,12,0));content.setOpaque(false);
        content.add(infoPanel("Inventory health", "Products at or below their minimum stock level are flagged automatically. Open the Inventory tab to search and sort the catalogue, or the Restock Queue tab to process replenishment requests."));
        content.add(infoPanel("Quick workflow","1. Add or update products.\n2. Record a sale to deduct stock automatically.\n3. Review low-stock alerts.\n4. Process replenishment requests.\n5. Use Reports to review product performance."));
        JPanel center=new JPanel(new BorderLayout(0,15));center.setOpaque(false);center.add(cards,BorderLayout.NORTH);center.add(content,BorderLayout.CENTER);
        p.add(top,BorderLayout.NORTH);p.add(center,BorderLayout.CENTER);return p;
    }
    private JPanel metric(String heading,JLabel value,String hint,Color accent){
        JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(Color.WHITE);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,4,0,0,accent),new EmptyBorder(17,17,17,17)));
        JLabel h=new JLabel(heading);h.setForeground(new Color(105,119,135));h.setFont(new Font("Segoe UI",Font.BOLD,11));
        value.setForeground(navy);value.setFont(new Font("Segoe UI",Font.BOLD,25));JLabel t=new JLabel(hint);t.setForeground(Color.GRAY);
        p.add(h);p.add(Box.createVerticalStrut(12));p.add(value);p.add(Box.createVerticalStrut(5));p.add(t);return p;
    }
    private JPanel infoPanel(String heading,String text){
        JPanel p=new JPanel(new BorderLayout(0,12));p.setBackground(Color.WHITE);p.setBorder(new EmptyBorder(20,20,20,20));
        JLabel h=new JLabel(heading);h.setFont(new Font("Segoe UI",Font.BOLD,16));h.setForeground(navy);
        JTextArea a=new JTextArea(text);a.setEditable(false);a.setLineWrap(true);a.setWrapStyleWord(true);a.setFont(new Font("Segoe UI",Font.PLAIN,14));a.setForeground(new Color(75,88,103));a.setBackground(Color.WHITE);
        p.add(h,BorderLayout.NORTH);p.add(a,BorderLayout.CENTER);return p;
    }
    private JPanel inventory(){
        JPanel p=page();p.add(title("Inventory","Manage products, stock quantities and pricing"),BorderLayout.NORTH);
        inventoryModel=model("Product ID","Product Name","Category","Supplier","Quantity","Min. Stock","Unit Price","Units Sold","Status");
        inventoryTable=table(inventoryModel);
        JPanel tools=new JPanel(new FlowLayout(FlowLayout.LEFT,8,5));tools.setOpaque(false);
        searchField=new JTextField(15);JButton search=button("Linear Search",green);JButton binary=button("Search ID",navy);
        sortBox=new JComboBox<>(new String[]{"Default order","Bubble sort: Price","Selection sort: Quantity","Merge sort: Sales"});
        JButton sort=button("Apply Sort",navy);JButton add=button("Add Product",green);JButton edit=button("Edit Selected",navy);JButton del=button("Delete",new Color(190,70,70));
        search.addActionListener(e->showProducts(c.linearSearch(searchField.getText().trim())));
        binary.addActionListener(e->{Product x=c.binarySearch(searchField.getText().trim());showProducts(x==null?List.of():List.of(x));if(x==null)message("No product found for that ID.");});
        sort.addActionListener(e->{String s=(String)sortBox.getSelectedItem();List<Product> list=s.startsWith("Bubble")?c.bubbleSort():s.startsWith("Selection")?c.selectionSort():s.startsWith("Merge")?c.mergeSort():c.getProducts();showProducts(list);});
        add.addActionListener(e->productDialog(null));edit.addActionListener(e->{Product x=selectedProduct();if(x!=null)productDialog(x);});
        del.addActionListener(e->{Product x=selectedProduct();if(x!=null&&JOptionPane.showConfirmDialog(this,"Delete "+x.getName()+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){c.deleteProduct(x.getId());refreshAll();}});
        tools.add(new JLabel("Search:"));tools.add(searchField);tools.add(search);tools.add(binary);tools.add(sortBox);tools.add(sort);tools.add(add);tools.add(edit);tools.add(del);
        p.add(tools,BorderLayout.SOUTH);p.add(new JScrollPane(inventoryTable),BorderLayout.CENTER);return p;
    }
    private JPanel sales(){
        JPanel p=page();p.add(title("Sales","Record sales and automatically update inventory"),BorderLayout.NORTH);
        salesModel=model("Date & Time","Product ID","Product","Quantity","Unit Price","Revenue");salesTable=table(salesModel);
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT));bottom.setOpaque(false);
        JButton record=button("Record Sale",green);record.addActionListener(e->saleDialog());bottom.add(record);
        p.add(new JScrollPane(salesTable),BorderLayout.CENTER);p.add(bottom,BorderLayout.SOUTH);return p;
    }
    private JPanel restock(){
        JPanel p=page();p.add(title("Restock Queue","Replenishment requests are processed in FIFO order"),BorderLayout.NORTH);
        queueModel=model("Product ID","Product","Requested Quantity","Created At");queueTable=table(queueModel);
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT));bottom.setOpaque(false);
        JButton enqueue=button("Create Request",navy),process=button("Process Next Request",green);
        enqueue.addActionListener(e->restockDialog());process.addActionListener(e->{try{RestockRequest r=c.processNextRestock();message("Restocked "+r.getProductName()+" by "+r.getRequestedQuantity()+" units.");refreshAll();}catch(Exception ex){message(ex.getMessage());}});
        bottom.add(enqueue);bottom.add(process);p.add(new JScrollPane(queueTable),BorderLayout.CENTER);p.add(bottom,BorderLayout.SOUTH);return p;
    }
    private JPanel reports(){
        JPanel p=page();p.add(title("Reports & Analytics","Understand sales trends and product performance"),BorderLayout.NORTH);
        reportModel=model("Product ID","Product","Units Sold","Revenue","Avg. Units / Sale","Forecast Reorder Qty");
        reportTable=table(reportModel);
        JButton generate=button("Generate Analysis",green);generate.addActionListener(e->refreshReports());
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT));bottom.setOpaque(false);bottom.add(generate);
        p.add(new JScrollPane(reportTable),BorderLayout.CENTER);p.add(bottom,BorderLayout.SOUTH);return p;
    }
    private JPanel title(String h,String sub){
        JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        JLabel a=new JLabel(h);a.setFont(new Font("Segoe UI",Font.BOLD,24));a.setForeground(navy);
        JLabel b=new JLabel(sub);b.setFont(new Font("Segoe UI",Font.PLAIN,13));b.setForeground(Color.GRAY);
        p.add(a);p.add(Box.createVerticalStrut(4));p.add(b);p.setBorder(new EmptyBorder(0,0,15,0));return p;
    }
    private DefaultTableModel model(String... cols){return new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};}
    private JTable table(DefaultTableModel m){JTable t=new JTable(m);t.setRowHeight(29);t.setFont(new Font("Segoe UI",Font.PLAIN,12));t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));t.getTableHeader().setBackground(new Color(231,237,243));t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);return t;}
    private JButton button(String text,Color color){JButton b=new JButton(text);b.setFocusPainted(false);b.setForeground(Color.WHITE);b.setBackground(color);b.setFont(new Font("Segoe UI",Font.BOLD,11));b.setBorder(new EmptyBorder(9,12,9,12));return b;}
    private void showProducts(List<Product> list){
        inventoryModel.setRowCount(0);
        for(Product x:list)inventoryModel.addRow(new Object[]{x.getId(),x.getName(),x.getCategory(),x.getSupplier(),x.getQuantity(),x.getMinimumStock(),String.format("Rs. %.2f",x.getUnitPrice()),x.getTotalSold(),x.isLowStock()?"LOW STOCK":"In Stock"});
    }
    private Product selectedProduct(){
        int row=inventoryTable.getSelectedRow();if(row<0){message("Please select a product first.");return null;}
        return c.getProduct(String.valueOf(inventoryModel.getValueAt(row,0)));
    }
    private void productDialog(Product old){
        JTextField id=new JTextField(old==null?"":old.getId()),name=new JTextField(old==null?"":old.getName());
        JTextField cat=new JTextField(old==null?"":old.getCategory()),supplier=new JTextField(old==null?"":old.getSupplier());
        JTextField qty=new JTextField(old==null?"0":String.valueOf(old.getQuantity())),min=new JTextField(old==null?"5":String.valueOf(old.getMinimumStock()));
        JTextField price=new JTextField(old==null?"0.00":String.valueOf(old.getUnitPrice()));id.setEditable(old==null);
        JPanel form=new JPanel(new GridLayout(0,2,8,8));
        for(Object[] pair:new Object[][]{{"Product ID",id},{"Product Name",name},{"Category",cat},{"Supplier",supplier},{"Quantity",qty},{"Minimum stock",min},{"Unit price (Rs.)",price}}){form.add(new JLabel((String)pair[0]));form.add((JTextField)pair[1]);}
        if(JOptionPane.showConfirmDialog(this,form,old==null?"Add Product":"Edit Product",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try{
            String pid=id.getText().trim(),nm=name.getText().trim();int q=Integer.parseInt(qty.getText().trim()),m=Integer.parseInt(min.getText().trim());double pr=Double.parseDouble(price.getText().trim());
            if(pid.isEmpty()||nm.isEmpty()||q<0||m<0||pr<0)throw new IllegalArgumentException("Enter valid values. Text fields cannot be empty and numbers cannot be negative.");
            Product x=old==null?new Product(pid,nm,cat.getText().trim(),supplier.getText().trim(),q,m,pr):old;
            if(old!=null){x.setName(nm);x.setCategory(cat.getText().trim());x.setSupplier(supplier.getText().trim());x.setQuantity(q);x.setMinimumStock(m);x.setUnitPrice(pr);c.updateProduct(x);}else c.addProduct(x);
            refreshAll();
        }catch(Exception ex){message("Could not save product: "+ex.getMessage());}
    }
    private void saleDialog(){
        JTextField id=new JTextField(),qty=new JTextField("1");JPanel f=new JPanel(new GridLayout(2,2,8,8));
        f.add(new JLabel("Product ID"));f.add(id);f.add(new JLabel("Quantity sold"));f.add(qty);
        if(JOptionPane.showConfirmDialog(this,f,"Record Sale",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try{c.recordSale(id.getText().trim(),Integer.parseInt(qty.getText().trim()));refreshAll();}
            catch(Exception ex){message(ex.getMessage());}
        }
    }
    private void restockDialog(){
        JTextField id=new JTextField(),qty=new JTextField("10");JPanel f=new JPanel(new GridLayout(2,2,8,8));
        f.add(new JLabel("Product ID"));f.add(id);f.add(new JLabel("Quantity to request"));f.add(qty);
        if(JOptionPane.showConfirmDialog(this,f,"New Restock Request",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try{c.enqueueRestock(id.getText().trim(),Integer.parseInt(qty.getText().trim()));refreshAll();}
            catch(Exception ex){message(ex.getMessage());}
        }
    }
    private void refreshAll(){
        if(productsValue==null)return;
        List<Product> products=c.getProducts();showProducts(products);
        productsValue.setText(String.valueOf(products.size()));stockValue.setText(String.format("Rs. %,.0f",c.totalStockValue()));
        revenueValue.setText(String.format("Rs. %,.0f",c.totalRevenue()));alertsValue.setText(String.valueOf(c.lowStock().size()));
        salesModel.setRowCount(0);DateTimeFormatter fmt=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for(SaleTransaction s:c.getSales())salesModel.addRow(new Object[]{s.getDate().format(fmt),s.getProductId(),s.getProductName(),s.getQuantity(),String.format("Rs. %.2f",s.getUnitPrice()),String.format("Rs. %.2f",s.getRevenue())});
        queueModel.setRowCount(0);for(RestockRequest r:c.getRestockQueue())queueModel.addRow(new Object[]{r.getProductId(),r.getProductName(),r.getRequestedQuantity(),r.getCreatedAt().format(fmt)});
        refreshReports();
    }
    private void refreshReports(){
        if(reportModel==null)return;reportModel.setRowCount(0);
        Map<String,double[]> analysis=c.salesAnalysis();
        for(Product p:c.mergeSort()){
            double[] a=analysis.getOrDefault(p.getId(),new double[2]);
            double prediction=c.predictDemand(p.getId());
            int suggested=(int)Math.max(0,Math.ceil(prediction*3-p.getQuantity()));
            reportModel.addRow(new Object[]{p.getId(),p.getName(),(int)a[0],String.format("Rs. %.2f",a[1]),String.format("%.2f",prediction),suggested});
        }
    }
    private void message(String s){JOptionPane.showMessageDialog(this,s,"StockWise",JOptionPane.INFORMATION_MESSAGE);}
}
