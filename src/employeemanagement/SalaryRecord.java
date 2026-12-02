package employeemanagement;

/** Simple immutable data holder for one employee's salary row. */
public class SalaryRecord {
    private final int empId;
    private final String firstName;
    private final String lastName;
    private final double salary;

    public SalaryRecord(int empId, String firstName, String lastName, double salary) {
        this.empId = empId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
    }

    public int getEmpId()        { return empId; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public double getSalary()    { return salary; }

    @Override
    public String toString() {
        return String.format("%-6d %-15s %-15s $%,12.2f", empId, firstName, lastName, salary);
    }
}

