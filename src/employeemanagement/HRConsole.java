package employeemanagement;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Text menu for HR: employee CRUD, salary updates, and payroll reports. Depends only on interfaces. */
public class HRConsole {

    private final EmployeeOperations employees;
    private final SalaryOperations salaries;
    private final PayrollReports reports;
    private final Scanner in;

    public HRConsole(EmployeeOperations employees, SalaryOperations salaries,
                     PayrollReports reports, Scanner in) {
        this.employees = employees;
        this.salaries = salaries;
        this.reports = reports;
        this.in = in;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1": insert(); break;
                    case "2": search(); break;
                    case "3": update(); break;
                    case "4": delete(); break;
                    case "5": updateSalary(); break;
                    case "6": raiseSalary(); break;
                    case "7": payHistory(); break;
                    case "8": monthlyReport(true); break;
                    case "9": monthlyReport(false); break;
                    case "10": payrollSummary(); break;
                    case "0": running = false; break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println("\n===== HR MENU =====");
        System.out.println(" 1. Insert new employee");
        System.out.println(" 2. Search employee (ID, name, or SSN)");
        System.out.println(" 3. Update employee");
        System.out.println(" 4. Delete employee");
        System.out.println(" 5. Update one employee's salary");
        System.out.println(" 6. Raise salaries by % in a range");
        System.out.println(" 7. Pay statement history for an employee");
        System.out.println(" 8. Monthly pay by job title");
        System.out.println(" 9. Monthly pay by division");
        System.out.println("10. Payroll summary (all salaries)");
        System.out.println(" 0. Exit");
        System.out.print("Choose: ");
    }

    private void insert() throws SQLException {
        int id = readInt("Employee ID: ");
        EmployeeRecord e = new EmployeeRecord(id, readText("First name: "), readText("Last name: "),
                readText("Email: "), readDate("Hire date (yyyy-mm-dd): "),
                readDouble("Salary: "), readText("SSN: "));
        System.out.println(employees.insertEmployee(e) ? "Employee added." : "Nothing was added.");
    }

    private void search() throws SQLException {
        System.out.print("Search by (1) ID, (2) Name, (3) SSN: ");
        String how = in.nextLine().trim();
        if (how.equals("1")) {
            show(employees.findById(readInt("Employee ID: ")));
        } else if (how.equals("2")) {
            List<EmployeeRecord> found = employees.searchByName(readText("Name contains: "));
            if (found.isEmpty()) {
                System.out.println("No matches.");
            }
            found.forEach(System.out::println);
        } else if (how.equals("3")) {
            show(employees.findBySsn(readText("SSN: ")));
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private void update() throws SQLException {
        EmployeeRecord e = employees.findById(readInt("Employee ID to update: "));
        if (e == null) {
            System.out.println("Employee not found.");
            return;
        }
        System.out.println("Current: " + e);
        System.out.println("Press Enter to keep a value.");
        e.setFirstName(readOptional("First name", e.getFirstName()));
        e.setLastName(readOptional("Last name", e.getLastName()));
        e.setEmail(readOptional("Email", e.getEmail()));
        e.setHireDate(Date.valueOf(readOptional("Hire date", String.valueOf(e.getHireDate()))));
        e.setSalary(Double.parseDouble(readOptional("Salary", String.valueOf(e.getSalary()))));
        e.setSsn(readOptional("SSN", e.getSsn()));
        System.out.println(employees.updateEmployee(e) ? "Employee updated." : "Nothing was updated.");
    }

    private void delete() throws SQLException {
        int id = readInt("Employee ID to delete: ");
        EmployeeRecord e = employees.findById(id);
        if (e == null) {
            System.out.println("Employee not found.");
            return;
        }
        System.out.println(e);
        System.out.print("Type YES to delete this employee and all their payroll records: ");
        if (in.nextLine().trim().equals("YES")) {
            System.out.println(employees.deleteEmployee(id) ? "Employee deleted." : "Nothing was deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void updateSalary() throws SQLException {
        int id = readInt("Employee ID: ");
        double amount = readDouble("New salary: ");
        System.out.println(salaries.updateSalary(id, amount) ? "Salary updated." : "Employee not found.");
    }

    private void raiseSalary() throws SQLException {
        double pct = readDouble("Percent increase: ");
        double min = readDouble("Minimum salary (inclusive): ");
        double max = readDouble("Maximum salary (exclusive): ");
        System.out.println(salaries.raiseSalaryByPercent(pct, min, max) + " employee(s) updated.");
    }

    private void payHistory() throws SQLException {
        List<PayStatement> history = reports.getPayHistory(readInt("Employee ID: "));
        if (history.isEmpty()) {
            System.out.println("No pay statements found.");
        }
        history.forEach(System.out::println);
    }

    private void monthlyReport(boolean byJobTitle) throws SQLException {
        int year = readInt("Year (e.g. 2026): ");
        int month = readInt("Month (1-12): ");
        List<ReportLine> lines = byJobTitle ? reports.getMonthlyPayByJobTitle(year, month)
                                            : reports.getMonthlyPayByDivision(year, month);
        if (lines.isEmpty()) {
            System.out.println("No pay data for that month.");
        }
        lines.forEach(System.out::println);
    }

    private void payrollSummary() throws SQLException {
        salaries.getPayrollReport().forEach(System.out::println);
        System.out.printf("TOTAL: $%,.2f%n", salaries.getTotalPayroll());
    }

    private void show(EmployeeRecord e) {
        System.out.println(e == null ? "No match found." : e.toString());
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private String readOptional(String label, String current) {
        System.out.print(label + " [" + current + "]: ");
        String s = in.nextLine().trim();
        return s.isEmpty() ? current : s;
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(in.nextLine().trim());
    }

    private double readDouble(String prompt) {
        System.out.print(prompt);
        return Double.parseDouble(in.nextLine().trim());
    }

    private Date readDate(String prompt) {
        System.out.print(prompt);
        return Date.valueOf(in.nextLine().trim());
    }
}
