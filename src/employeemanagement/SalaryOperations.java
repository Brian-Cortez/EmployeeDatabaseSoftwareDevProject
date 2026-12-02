package employeemanagement;

import java.sql.SQLException;
import java.util.List;

/** Contract for HR salary features. The GUI depends on this, not on HRSalary directly. */
public interface SalaryOperations {

    /** Raises salary by a percent for employees whose salary is in [minSalary, maxSalary). Returns rows updated. */
    int raiseSalaryByPercent(double percent, double minSalary, double maxSalary) throws SQLException;

    /** Salary info for one employee, or null if not found. */
    SalaryRecord getSalaryByEmpId(int empId) throws SQLException;

    /** Payroll report: every employee's salary, highest first. */
    List<SalaryRecord> getPayrollReport() throws SQLException;

    /** Total of all salaries. */
    double getTotalPayroll() throws SQLException;
<<<<<<< HEAD
}
=======
}
>>>>>>> 02ee877 ( Add a new file)
