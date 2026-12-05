package employeemanagement;

import java.sql.Date;

/** One row of an employee's pay statement history. */
public class PayStatement {
    private final int payId;
    private final int empId;
    private final Date payDate;
    private final double earnings;
    private final double fedTax;
    private final double fedMed;
    private final double fedSS;
    private final double stateTax;
    private final double retire401k;
    private final double healthCare;

    public PayStatement(int payId, int empId, Date payDate, double earnings, double fedTax,
                        double fedMed, double fedSS, double stateTax, double retire401k, double healthCare) {
        this.payId = payId;
        this.empId = empId;
        this.payDate = payDate;
        this.earnings = earnings;
        this.fedTax = fedTax;
        this.fedMed = fedMed;
        this.fedSS = fedSS;
        this.stateTax = stateTax;
        this.retire401k = retire401k;
        this.healthCare = healthCare;
    }

    public int getPayId()          { return payId; }
    public int getEmpId()          { return empId; }
    public Date getPayDate()       { return payDate; }
    public double getEarnings()    { return earnings; }
    public double getFedTax()      { return fedTax; }
    public double getFedMed()      { return fedMed; }
    public double getFedSS()       { return fedSS; }
    public double getStateTax()    { return stateTax; }
    public double getRetire401k()  { return retire401k; }
    public double getHealthCare()  { return healthCare; }

    /** Earnings minus all deductions. */
    public double getNetPay() {
        return earnings - fedTax - fedMed - fedSS - stateTax - retire401k - healthCare;
    }

    @Override
    public String toString() {
        return String.format("%s  gross $%,10.2f  net $%,10.2f", payDate, earnings, getNetPay());
    }
}
