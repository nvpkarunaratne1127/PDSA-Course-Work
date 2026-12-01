package model;

/** Result of the sales-based prediction for one product. */
public class Prediction {
    private final Product product;
    private final double avgDailySales;
    private final double daysLeft;
    private final int suggestedOrder;

    public Prediction(Product product, double avgDailySales, double daysLeft, int suggestedOrder) {
        this.product = product;
        this.avgDailySales = avgDailySales;
        this.daysLeft = daysLeft;
        this.suggestedOrder = suggestedOrder;
    }

    public Product getProduct() { return product; }
    public double getAvgDailySales() { return avgDailySales; }
    public double getDaysLeft() { return daysLeft; }
    public int getSuggestedOrder() { return suggestedOrder; }
}
