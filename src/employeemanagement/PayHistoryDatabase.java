package employeemanagement;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PayHistoryDatabase extends BaseDatabase {

    // Column headers for the table on screen
    public static final String[] COLUMNS = {
        "Pay Date", "Gross Pay", "Federal Tax", "Medicare", "Social Security",
        "State Tax", "401k", "Health Care", "Net Pay"
    };

    private static final String PAY_HISTORY_SQL =
            "SELECT pay_date, earnings, fed_tax, fed_med, fed_SS, state_tax, retire_401k, health_care "
          + "FROM payroll "
          + "WHERE empID = ? "
          + "ORDER BY pay_date DESC";

    // Returns one row per paycheck for this employee, newest first
    public List<Object[]> findByEmpID(int empID) throws SQLException {
        List<Object[]> rows = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, sqlPassword);
             PreparedStatement ps = conn.prepareStatement(PAY_HISTORY_SQL)) {

            ps.setInt(1, empID);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal earnings   = money(rs, "earnings");
                    BigDecimal fedTax     = money(rs, "fed_tax");
                    BigDecimal fedMed     = money(rs, "fed_med");
                    BigDecimal fedSS      = money(rs, "fed_SS");
                    BigDecimal stateTax   = money(rs, "state_tax");
                    BigDecimal retirement = money(rs, "retire_401k");
                    BigDecimal health     = money(rs, "health_care");

                    // Net pay = gross pay minus every deduction
                    BigDecimal netPay = earnings
                            .subtract(fedTax).subtract(fedMed).subtract(fedSS)
                            .subtract(stateTax).subtract(retirement).subtract(health);

                    rows.add(new Object[] {
                        rs.getDate("pay_date"),
                        format(earnings), format(fedTax), format(fedMed), format(fedSS),
                        format(stateTax), format(retirement), format(health), format(netPay)
                    });
                }
            }
        }
        return rows;
    }

    // An empty cell in the database is treated as $0.00
    private static BigDecimal money(ResultSet rs, String column) throws SQLException {
        BigDecimal value = rs.getBigDecimal(column);
        return (value == null) ? BigDecimal.ZERO : value;
    }

    private static String format(BigDecimal amount) {
        return String.format("$%,.2f", amount);
    }
}
