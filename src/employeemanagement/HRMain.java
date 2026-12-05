package employeemanagement;

import java.sql.Connection;
import java.util.Scanner;

/** Entry point for the HR part. Wires the implementations to the menu. */
public class HRMain {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.open(); Scanner in = new Scanner(System.in)) {
            new HRConsole(new HREmployee(conn), new HRSalary(conn), new HRPayrollReports(conn), in).run();
        } catch (Exception e) {
            System.out.println("Could not start: " + e.getMessage());
        }
    }
}

