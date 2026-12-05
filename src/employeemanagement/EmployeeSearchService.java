package employeemanagement;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class EmployeeSearchService {

    private final EmployeeSearchDatabase db = new EmployeeSearchDatabase();

    public List<EmployeeRecord> search(String searchType, String rawValue) throws SQLException {
        String value = (rawValue == null) ? "" : rawValue.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Please type something to search for.");
        }

        if ("Employee ID".equals(searchType)) {
            return db.findByEmpID(parseEmpID(value));
        }
        if ("First Name".equals(searchType)) {
            return db.findByFirstName(value);
        }
        if ("Last Name".equals(searchType)) {
            return db.findByLastName(value);
        }
        if ("SSN".equals(searchType)) {
            return db.findBySSN(parseSSNDigits(value));
        }
        if ("Date of Birth".equals(searchType)) {
            return db.findByDateOfBirth(parseDate(value));
        }
        throw new IllegalArgumentException("Unknown search type: " + searchType);
    }

    private int parseEmpID(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Employee ID must be a whole number.");
        }
    }

    private String parseSSNDigits(String value) {
        String digits = value.replaceAll("\\D", "");
        if (digits.length() != 9) {
            throw new IllegalArgumentException("SSN must have 9 digits (like 123-45-6789).");
        }
        return digits;
    }

    private LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date of birth must look like 1990-05-12 (year-month-day).");
        }
    }
}