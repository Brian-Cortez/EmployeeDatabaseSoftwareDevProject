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
    }

}

    


