package employeemanagement;

import java.math.BigDecimal;

public class EmployeeRecord {
    public final int empID;
    public final String firstName;
    public final String lastName;
    public final String email;
    public final String hireDate;
    public final BigDecimal salary;
    public final String ssn;
    public final String dateOfBirth;

    public EmployeeRecord(int empID, String firstName, String lastName, String email,
                          String hireDate, BigDecimal salary, String ssn, String dateOfBirth) {
        this.empID = empID;
        this.firstName = nz(firstName);
        this.lastName = nz(lastName);
        this.email = nz(email);
        this.hireDate = nz(hireDate);
        this.salary = salary;
        this.ssn = nz(ssn);
        this.dateOfBirth = nz(dateOfBirth);
    }

    public Object[] toRow() {
        String salaryText = (salary == null) ? "" : String.format("%,.2f", salary);
        return new Object[] { empID, firstName, lastName, email, hireDate, salaryText, ssn, dateOfBirth };
    }

    private static String nz(String s) {
        return (s == null) ? "" : s;
    }
}