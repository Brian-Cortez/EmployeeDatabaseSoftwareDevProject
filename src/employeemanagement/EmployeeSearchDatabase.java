package employeemanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeSearchDatabase extends BaseDatabase {

    private static final String WITH_DOB =
            "SELECT e.empID, e.Fname, e.Lname, e.email, e.HireDate, e.Salary, e.SSN, d.DOB "
          + "FROM employees e LEFT JOIN demographics d ON d.empID = e.empID ";

    private static final String WITHOUT_DOB =
            "SELECT e.empID, e.Fname, e.Lname, e.email, e.HireDate, e.Salary, e.SSN, NULL AS DOB "
          + "FROM employees e ";

    private static final String ORDER = " ORDER BY e.Lname, e.Fname, e.empID";

    private interface ParamSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    public List<EmployeeRecord> findByEmpID(int id) throws SQLException {
        return run("WHERE e.empID = ?", ps -> ps.setInt(1, id), false);
    }

    public List<EmployeeRecord> findByFirstName(String part) throws SQLException {
        return run("WHERE e.Fname LIKE ?", ps -> ps.setString(1, "%" + part + "%"), false);
    }

    public List<EmployeeRecord> findByLastName(String part) throws SQLException {
        return run("WHERE e.Lname LIKE ?", ps -> ps.setString(1, "%" + part + "%"), false);
    }

    public List<EmployeeRecord> findBySSN(String ssnDigits) throws SQLException {
        return run("WHERE REPLACE(e.SSN, '-', '') = ?", ps -> ps.setString(1, ssnDigits), false);
    }

    public List<EmployeeRecord> findByDateOfBirth(LocalDate dob) throws SQLException {
        return run("WHERE d.DOB = ?", ps -> ps.setDate(1, java.sql.Date.valueOf(dob)), true);
    }

    private List<EmployeeRecord> run(String where, ParamSetter setter, boolean needsDob) throws SQLException {
        try {
            return execute(WITH_DOB + where + ORDER, setter);
        } catch (SQLException e) {
            if (!isMissingTable(e)) {
                throw e;
            }
            if (needsDob) {
                throw new IllegalArgumentException(
                        "Date of birth search is not available yet: no demographics table in this database.");
            }
            return execute(WITHOUT_DOB + where + ORDER, setter);
        }
    }

    private static boolean isMissingTable(SQLException e) {
        return e.getErrorCode() == 1146 || "42S02".equals(e.getSQLState());
    }

    private List<EmployeeRecord> execute(String sql, ParamSetter setter) throws SQLException {
        List<EmployeeRecord> list = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, sqlPassword);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new EmployeeRecord(
                            rs.getInt("empID"),
                            rs.getString("Fname"),
                            rs.getString("Lname"),
                            rs.getString("email"),
                            rs.getString("HireDate"),
                            rs.getBigDecimal("Salary"),
                            rs.getString("SSN"),
                            rs.getString("DOB")));
                }
            }
        }
        return list;
    }
}