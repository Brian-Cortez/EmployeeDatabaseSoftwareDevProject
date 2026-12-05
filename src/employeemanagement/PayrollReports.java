package employeemanagement;

import java.sql.SQLException;
import java.util.List;

/** Contract for the HR payroll reports required by the project. */
public interface PayrollReports {

    /** Pay statement history for one employee, newest first. */
    List<PayStatement> getPayHistory(int empId) throws SQLException;

    /** Total pay for the given month, grouped by job title. */
    List<ReportLine> getMonthlyPayByJobTitle(int year, int month) throws SQLException;

    /** Total pay for the given month, grouped by division. */
    List<ReportLine> getMonthlyPayByDivision(int year, int month) throws SQLException;
}
