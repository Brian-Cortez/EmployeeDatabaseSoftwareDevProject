package employeemanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * HR salary and payroll logic.
 * ASSUMED schema: employees(empid, Fname, Lname, Salary). Change the constants below if yours differs.
 */
public class HRSalary implements SalaryOperations {

    private static final String TABLE = "employees";
    private static final String COL_ID = "empid";
    private static final String COL_FIRST = "Fname";
    private static final String COL_LAST = "Lname";
    private static final String COL_SALARY = "Salary";

    private final Connection conn;

    public HRSalary(Connection conn) {
        if (conn == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }
        this.conn = conn;
<<<<<<< HEAD
=======
    }

    @Override
    public int raiseSalaryByPercent(double percent, double minSalary, double maxSalary) throws SQLException {
        if (percent <= -100) {
            throw new IllegalArgumentException("Percent must be greater than -100");
        }
        if (minSalary > maxSalary) {
            throw new IllegalArgumentException("Minimum salary cannot exceed maximum salary");
        }
        String sql = "UPDATE " + TABLE + " SET " + COL_SALARY + " = " + COL_SALARY + " * (1 + ? / 100) "
                   + "WHERE " + COL_SALARY + " >= ? AND " + COL_SALARY + " < ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, percent);
            ps.setDouble(2, minSalary);
            ps.setDouble(3, maxSalary);
            return ps.executeUpdate();
        }
    }

    @Override
    public SalaryRecord getSalaryByEmpId(int empId) throws SQLException {
        String sql = selectAll() + " WHERE " + COL_ID + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<SalaryRecord> getPayrollReport() throws SQLException {
        List<SalaryRecord> report = new ArrayList<>();
        String sql = selectAll() + " ORDER BY " + COL_SALARY + " DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                report.add(mapRow(rs));
            }
        }
        return report;
    }

    @Override
    public double getTotalPayroll() throws SQLException {
        String sql = "SELECT COALESCE(SUM(" + COL_SALARY + "), 0) FROM " + TABLE;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    private String selectAll() {
        return "SELECT " + COL_ID + ", " + COL_FIRST + ", " + COL_LAST + ", " + COL_SALARY + " FROM " + TABLE;
    }

    private SalaryRecord mapRow(ResultSet rs) throws SQLException {
        return new SalaryRecord(rs.getInt(COL_ID), rs.getString(COL_FIRST),
                                rs.getString(COL_LAST), rs.getDouble(COL_SALARY));
>>>>>>> 09b4d33 ( Test)
    }

    @Override
    public int raiseSalaryByPercent(double percent, double minSalary, double maxSalary) throws SQLException {
        if (percent <= -100) {
            throw new IllegalArgumentException("Percent must be greater than -100");
        }
        if (minSalary > maxSalary) {
            throw new IllegalArgumentException("Minimum salary cannot exceed maximum salary");
        }
        String sql = "UPDATE " + TABLE + " SET " + COL_SALARY + " = " + COL_SALARY + " * (1 + ? / 100) "
                   + "WHERE " + COL_SALARY + " >= ? AND " + COL_SALARY + " < ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, percent);
            ps.setDouble(2, minSalary);
            ps.setDouble(3, maxSalary);
            return ps.executeUpdate();
        }
    }

    @Override
    public SalaryRecord getSalaryByEmpId(int empId) throws SQLException {
        String sql = selectAll() + " WHERE " + COL_ID + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<SalaryRecord> getPayrollReport() throws SQLException {
        List<SalaryRecord> report = new ArrayList<>();
        String sql = selectAll() + " ORDER BY " + COL_SALARY + " DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                report.add(mapRow(rs));
            }
        }
        return report;
    }

    @Override
    public double getTotalPayroll() throws SQLException {
        String sql = "SELECT COALESCE(SUM(" + COL_SALARY + "), 0) FROM " + TABLE;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    private String selectAll() {
        return "SELECT " + COL_ID + ", " + COL_FIRST + ", " + COL_LAST + ", " + COL_SALARY + " FROM " + TABLE;
    }

    private SalaryRecord mapRow(ResultSet rs) throws SQLException {
        return new SalaryRecord(rs.getInt(COL_ID), rs.getString(COL_FIRST),
                                rs.getString(COL_LAST), rs.getDouble(COL_SALARY));
    }
}

