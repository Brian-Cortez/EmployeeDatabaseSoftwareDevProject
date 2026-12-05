package employeemanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HRPayrollReports implements PayrollReports {

    private final Connection conn;

    public HRPayrollReports(Connection conn) {
        if (conn == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }
        this.conn = conn;
    }

    @Override
public List<PayStatement> getPayHistory(int empId) throws SQLException {

    String sql = "SELECT empID, pay_date, earnings, fed_tax, " +
                 "fed_med, fed_SS, state_tax, retire_401k, health_care " +
                 "FROM payroll WHERE empID = ? ORDER BY pay_date DESC";

    List<PayStatement> history = new ArrayList<>();

    try (PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, empId);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                history.add(new PayStatement(
                    rs.getInt("empID"),
                    rs.getDate("pay_date"),
                    rs.getDouble("earnings"),
                    rs.getDouble("fed_tax"),
                    rs.getDouble("fed_med"),
                    rs.getDouble("fed_SS"),
                    rs.getDouble("state_tax"),
                    rs.getDouble("retire_401k"),
                    rs.getDouble("health_care")
                ));
            }
        }
    }

    return history;
}

    @Override
    public List<ReportLine> getMonthlyPayByJobTitle(int year, int month) throws SQLException {
        String sql = "SELECT jt.job_title AS label, SUM(p.earnings) AS total "
                   + "FROM payroll p "
                   + "JOIN employee_job_titles ejt ON p.empid = ejt.empid "
                   + "JOIN job_titles jt ON ejt.job_titleID = jt.job_titleID "
                   + "WHERE YEAR(p.pay_date) = ? AND MONTH(p.pay_date) = ? "
                   + "GROUP BY jt.job_title ORDER BY total DESC";
        return runGroupedReport(sql, year, month);
    }

    @Override
    public List<ReportLine> getMonthlyPayByDivision(int year, int month) throws SQLException {
        String sql = "SELECT d.Name AS label, SUM(p.earnings) AS total "
                   + "FROM payroll p "
                   + "JOIN employee_division ed ON p.empid = ed.empid "
                   + "JOIN division d ON ed.divID = d.divID "
                   + "WHERE YEAR(p.pay_date) = ? AND MONTH(p.pay_date) = ? "
                   + "GROUP BY d.Name ORDER BY total DESC";
        return runGroupedReport(sql, year, month);
    }

    private List<ReportLine> runGroupedReport(String sql, int year, int month) throws SQLException {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be 1-12");
        }
        List<ReportLine> lines = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lines.add(new ReportLine(rs.getString("label"), rs.getDouble("total")));
                }
            }
        }
        return lines;
    }
}
