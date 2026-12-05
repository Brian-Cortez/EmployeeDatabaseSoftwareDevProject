package employeemanagement;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NewHireReportDatabase extends BaseDatabase {

    // Column headers for the table on screen
    public static final String[] COLUMNS = { "First Name", "Last Name", "Hire Date" };

    private static final String NEW_HIRE_SQL =
            "SELECT Fname, Lname, HireDate "
          + "FROM employees "
          + "WHERE HireDate BETWEEN ? AND ? "
          + "ORDER BY HireDate, Lname, Fname";

    // Returns every employee hired from start to end (both days included), earliest first
    public List<Object[]> findHiredBetween(LocalDate start, LocalDate end) throws SQLException {
        List<Object[]> rows = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, sqlPassword);
             PreparedStatement ps = conn.prepareStatement(NEW_HIRE_SQL)) {

            ps.setDate(1, Date.valueOf(start));
            ps.setDate(2, Date.valueOf(end));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[] {
                        rs.getString("Fname"),
                        rs.getString("Lname"),
                        rs.getDate("HireDate")
                    });
                }
            }
        }
        return rows;
    }
}
