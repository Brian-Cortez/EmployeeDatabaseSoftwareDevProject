package employeemanagement;

public class ReportLine {
    private final String label;
    private final double totalPay;

    public ReportLine(String label, double totalPay) {
        this.label = label;
        this.totalPay = totalPay;
    }

    public String getLabel()    { return label; }
    public double getTotalPay() { return totalPay; }

    @Override
    public String toString() {
        return String.format("%-30s $%,14.2f", label, totalPay);
    }
}
