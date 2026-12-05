package employeemanagement;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class HRConsole extends JPanel {
    private final JPanel fields = new JPanel(new GridLayout(0, 2, 8, 8));
    private final JPanel output = new JPanel(new BorderLayout());
    private final JComboBox<String> action = new JComboBox<>(new String[]{
        "Add employee", "Search employee", "Update employee", "Delete employee",
        "Update salary", "Raise salaries", "Pay history", "Monthly pay by job title",
        "Monthly pay by division", "Payroll summary"});
    private final JButton run = new JButton("Run");
    private JTextField[] inputs;
    private final EmployeeSearchService search = new EmployeeSearchService();

    public HRConsole() {
        setLayout(new BorderLayout(10, 10));
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(action, BorderLayout.NORTH);
        top.add(fields, BorderLayout.CENTER);
        top.add(run, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(output, BorderLayout.CENTER);
        action.addActionListener(e -> configure());
        run.addActionListener(e -> execute());
        configure();
    }

    public HRConsole(int initialAction) {
        this();
        action.setSelectedIndex(initialAction);
    }

    private void configure() {
        String[] labels;
        labels = switch (action.getSelectedIndex()) {
            case 0 -> new String[]{"First name", "Last name", "Email", "Hire date (yyyy-mm-dd)", "Salary", "SSN"};
            case 1 -> new String[]{"Search type (Employee ID, First Name, Last Name, SSN, Date of Birth)", "Search value"};
            case 2 -> new String[]{"Employee ID", "First name", "Last name", "Email", "Hire date (yyyy-mm-dd)", "Salary", "SSN"};
            case 3, 6 -> new String[]{"Employee ID"};
            case 4 -> new String[]{"Employee ID", "New salary"};
            case 5 -> new String[]{"Percent increase", "Minimum salary (inclusive)", "Maximum salary (exclusive)"};
            case 7, 8 -> new String[]{"Year", "Month (1-12)"};
            default -> new String[0];
        };
        fields.removeAll();
        inputs = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            fields.add(new JLabel(labels[i]));
            inputs[i] = new JTextField(20);
            fields.add(inputs[i]);
        }
        if (action.getSelectedIndex() == 1) inputs[0].setText("Employee ID");
        if (action.getSelectedIndex() == 7 || action.getSelectedIndex() == 8) {
            inputs[0].setText(String.valueOf(YearMonth.now().getYear()));
            inputs[1].setText(String.valueOf(YearMonth.now().getMonthValue()));
        }
        show(new JLabel(action.getSelectedIndex() == 2 ?
                "Enter the employee ID and all replacement values." : "Enter the requested information."));
        revalidate();
        repaint();
    }

    private void execute() {
        int choice = action.getSelectedIndex();
        String[] value = new String[inputs.length];
        for (int i = 0; i < inputs.length; i++) value[i] = inputs[i].getText().trim();
        if (choice == 2 || choice == 3 || choice == 4 || choice == 5) {
            String message = choice == 3 ? "Delete employee " + value[0] +
                "? Related records may be deleted by database cascade rules." :
                "Apply the requested employee/salary update?";
            if (JOptionPane.showConfirmDialog(this, message, "Confirm",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        }
        run.setEnabled(false);
        action.setEnabled(false);
        show(new JLabel("Working..."));
        new SwingWorker<Result, Void>() {
            @Override
            protected Result doInBackground() throws Exception { return perform(choice, value); }
            @Override
            protected void done() {
                run.setEnabled(true);
                action.setEnabled(true);
                try { display(get()); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                catch (ExecutionException ex) {
                    show(new JLabel("Error: " + ex.getCause().getMessage()));
                }
            }
        }.execute();
    }

    private Result perform(int choice, String[] v) throws SQLException {
        if (choice == 1) {
            Result r = new Result("Employee ID", "First name", "Last name", "Email", "Hire date", "Salary", "SSN", "DOB");
            for (EmployeeRecord e : search.search(v[0], v[1])) r.model.addRow(e.toRow());
            return r;
        }
        BaseDatabase db = new BaseDatabase();
        try (Connection conn = DriverManager.getConnection(db.url, db.user, db.sqlPassword)) {
            SalaryOperations salaries = new HRSalary(conn);
            PayrollReports reports = new HRPayrollReports(conn);
            switch (choice) {
                case 0, 2 -> {
                    boolean update = choice == 2;
                    int offset = update ? 1 : 0;
                    for (int i = offset; i < v.length; i++) if (v[i].isEmpty())
                        throw new IllegalArgumentException("All fields are required.");
                    String sql = update ?
                            "UPDATE employees SET Fname=?, Lname=?, email=?, HireDate=?, Salary=?, SSN=? WHERE empID=?" :
                            "INSERT INTO employees (Fname,Lname,email,HireDate,Salary,SSN) VALUES (?,?,?,?,?,?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, v[offset]); ps.setString(2, v[offset+1]);
                        ps.setString(3, v[offset+2]); ps.setDate(4, Date.valueOf(LocalDate.parse(v[offset+3])));
                        ps.setBigDecimal(5, money(v[offset+4])); ps.setString(6, v[offset+5]);
                        if (update) ps.setInt(7, id(v[0]));
                        return Result.message(ps.executeUpdate() + " employee row(s) " + (update ? "updated." : "added."));
                    }
                }
                case 3 -> {
                    int employeeId = id(v[0]);
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM employees WHERE empID=?")) {
                        ps.setInt(1, employeeId);
                        return Result.message(ps.executeUpdate() + " employee row(s) deleted.");
                    }
                }
                case 4 ->  {
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE employees SET Salary=? WHERE empID=?")) {
                        ps.setBigDecimal(1, money(v[1])); ps.setInt(2, id(v[0]));
                        return Result.message(ps.executeUpdate() + " employee row(s) updated.");
                    }
                }
                case 5 -> {
                    double pct = Double.parseDouble(v[0]);
                    double min = money(v[1]).doubleValue(), max = money(v[2]).doubleValue();
                    if (!Double.isFinite(pct) || pct <= 0 || !Double.isFinite(min) || !Double.isFinite(max) || min >= max)
                        throw new IllegalArgumentException("Enter a positive percentage and a valid salary range.");
                    return Result.message(salaries.raiseSalaryByPercent(pct, min, max) + " employee(s) updated.");
                }
                case 6 -> {
                    Result r = new Result("Pay date", "Gross", "Deductions", "Net pay");
                    for (PayStatement p : reports.getPayHistory(id(v[0])))
                        r.model.addRow(new Object[]{p.getPayDate(), cash(p.getEarnings()), cash(p.getEarnings()-p.getNetPay()), cash(p.getNetPay())});
                    return r;
                }
                case 7, 8 -> {
                    YearMonth period = YearMonth.of(Integer.parseInt(v[0]), Integer.parseInt(v[1]));
                    List<ReportLine> lines = choice == 7 ?
                            reports.getMonthlyPayByJobTitle(period.getYear(), period.getMonthValue()) :
                            reports.getMonthlyPayByDivision(period.getYear(), period.getMonthValue());
                    Result r = new Result(choice == 7 ? "Job title" : "Division", "Total pay");
                    for (ReportLine line : lines) r.model.addRow(new Object[]{line.getLabel(), cash(line.getTotalPay())});
                    return r;
                }
                default -> {
                    Result r = new Result("Employee ID", "First name", "Last name", "Salary");
                    for (SalaryRecord s : salaries.getPayrollReport())
                        r.model.addRow(new Object[]{s.getEmpId(), s.getFirstName(), s.getLastName(), cash(s.getSalary())});
                    r.message = "Total payroll: " + cash(salaries.getTotalPayroll());
                    return r;
                }
            }
        }
    }

    private static int id(String s) {
        int n = Integer.parseInt(s);
        if (n <= 0) throw new IllegalArgumentException("Employee ID must be positive.");
        return n;
    }
    private static BigDecimal money(String s) {
        BigDecimal n = new BigDecimal(s);
        if (n.signum() < 0) throw new IllegalArgumentException("Salary cannot be negative.");
        return n;
    }
    private static String cash(double value) { return String.format("$%,.2f", value); }
    private void show(JComponent c) {
        output.removeAll(); output.add(c, BorderLayout.CENTER); output.revalidate(); output.repaint();
    }
    private void display(Result r) {
        if (r.model == null) { show(new JLabel(r.message)); return; }
        JTable table = new JTable(r.model);
        table.setAutoCreateRowSorter(true);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(r.model.getRowCount() == 0 ? "No matches." :
            r.message == null ? r.model.getRowCount() + " record(s)" : r.message), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        show(panel);
    }
    private static class Result {
        DefaultTableModel model;
        String message;
        Result(String... columns) {
            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
        }
        static Result message(String message) {
            Result r = new Result(); r.model = null; r.message = message; return r;
        }
    }
}
