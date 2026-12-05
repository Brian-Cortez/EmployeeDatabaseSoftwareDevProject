package employeemanagement;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class EmployeeDashboard extends JPanel implements BaseGraphics, SqlCommand {

    public static EmployeeDashboard instance;

    private JButton vpInfoBtn;
    private JButton vPayInfobtn;
    private JButton vNewHireReport;

    protected JPanel sidebarPanel;
    protected JPanel contentPanel;
    protected JPanel searchPanel;
    protected JPanel outputPanel;
    protected JPanel fillPanel;

    protected GridBagConstraints gbc;

    public EmployeeDashboard() {
        this(true);
    }

    @SuppressWarnings("OverridableMethodCallInConstructor")
    protected EmployeeDashboard(boolean initializeGraphics) {
        if (initializeGraphics) {
            ShowGraphics();
        }
    }

    public static EmployeeDashboard getInstance() {
        if (instance == null) {
            instance = new EmployeeDashboard();
        }

        return instance;
    }

    @Override
    public void ShowGraphics() {

        removeAll();
        InitComponents();

        // Main dashboard layout
        setLayout(new BorderLayout(10, 10));

        sidebarPanel.setLayout(new GridBagLayout());
        sidebarPanel.setPreferredSize(new Dimension(280, 0));

        contentPanel.setLayout(new BorderLayout(10, 10));
        searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        outputPanel.setLayout(new BorderLayout());

        // Sidebar constraints
        gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;
        gbc.weighty = 0;

        AddSidebarButton(vpInfoBtn, 0);
        AddSidebarButton(vPayInfobtn, 1);
        AddSidebarButton(vNewHireReport, 2);

        AddSidebarFiller(3);

        // Main content area
        contentPanel.add(searchPanel, BorderLayout.NORTH);
        contentPanel.add(outputPanel, BorderLayout.CENTER);

        // Add both sections to the dashboard
        add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    protected void AddSidebarButton(JButton button, int row) {

        gbc.gridx = 0;
        gbc.gridy = row;

        gbc.weightx = 1.0;
        gbc.weighty = 0;

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        button.setMargin(new Insets(25, 15, 25, 15));

        sidebarPanel.add(button, gbc);
    }

    protected void AddSidebarFiller(int row) {

        sidebarPanel.remove(fillPanel);

        gbc.gridx = 0;
        gbc.gridy = row;

        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        gbc.fill = GridBagConstraints.BOTH;

        sidebarPanel.add(fillPanel, gbc);
    }

    private void InitComponents() {

        vpInfoBtn = new JButton("View Personal Info");
        vPayInfobtn = new JButton("View Pay History");
        vNewHireReport = new JButton("View New Hire Report");

        sidebarPanel = new JPanel();
        contentPanel = new JPanel();
        searchPanel = new JPanel();
        outputPanel = new JPanel();
        fillPanel = new JPanel();

        ButtonSetup();
    }

    protected void SetOutput(JComponent component) {

        outputPanel.removeAll();
        outputPanel.add(component, BorderLayout.CENTER);

        outputPanel.revalidate();
        outputPanel.repaint();
    }

    private void ButtonSetup() {

        vpInfoBtn.addActionListener(e -> {
            ShowPersonalInfo();
        });

        vPayInfobtn.addActionListener(e -> {
            ShowPayHistory();
        });

        vNewHireReport.addActionListener(e -> {
            ShowNewHireReport();
        });
    }

    private void ShowPersonalInfo() {
        try {
            // The ID typed at login is stored as text, so convert it to a number
            int id = Integer.parseInt(LoginGUI.empID.trim());

            // Reuse the existing query that looks up an employee by ID
            List<EmployeeRecord> results = new EmployeeSearchDatabase().findByEmpID(id);

            if (results.isEmpty()) {
                SetOutput(new JLabel("No employee record found for ID " + id));
                return;
            }

            EmployeeRecord emp = results.get(0);

            // Show the salary as money, e.g. $65,000.00
            String salaryText = (emp.salary == null) ? "" : String.format("$%,.2f", emp.salary);

            // Two columns: label on the left, value on the right
            JPanel infoPanel = new JPanel(new GridLayout(0, 2, 15, 10));
            infoPanel.setBorder(BorderFactory.createTitledBorder("Personal Information"));

            AddInfoRow(infoPanel, "First Name:", emp.firstName);
            AddInfoRow(infoPanel, "Last Name:", emp.lastName);
            AddInfoRow(infoPanel, "Email:", emp.email);
            AddInfoRow(infoPanel, "Hire Date:", emp.hireDate);
            AddInfoRow(infoPanel, "Salary:", salaryText);

            // Keep the panel at the top left instead of stretching to fill the screen
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
            wrapper.add(infoPanel);

            SetOutput(wrapper);

        } catch (NumberFormatException ex) {
            SetOutput(new JLabel("Invalid employee ID: " + LoginGUI.empID));
        } catch (SQLException ex) {
            SetOutput(new JLabel("Could not load personal info: " + ex.getMessage()));
        }
    }

    private void ShowPayHistory() {
        try {
            // Same logged-in ID used for Personal Info
            int id = Integer.parseInt(LoginGUI.empID.trim());

            List<Object[]> rows = new PayHistoryDatabase().findByEmpID(id);

            if (rows.isEmpty()) {
                SetOutput(new JLabel("No pay history found for employee ID " + id));
                return;
            }

            // Table model with headers; cells are read-only
            DefaultTableModel model = new DefaultTableModel(PayHistoryDatabase.COLUMNS, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Object[] row : rows) {
                model.addRow(row);
            }

            JTable table = new JTable(model);
            table.getTableHeader().setReorderingAllowed(false);

            // Right-align the money columns so the decimal points line up
            DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
            rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
            for (int col = 1; col < table.getColumnCount(); col++) {
                table.getColumnModel().getColumn(col).setCellRenderer(rightAlign);
            }

            // Scroll pane adds a scrollbar if there are many paychecks
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setBorder(BorderFactory.createTitledBorder("Pay History - Employee ID " + id));

            SetOutput(scrollPane);

        } catch (NumberFormatException ex) {
            SetOutput(new JLabel("Invalid employee ID: " + LoginGUI.empID));
        } catch (SQLException ex) {
            SetOutput(new JLabel("Could not load pay history: " + ex.getMessage()));
        }
    }

    private void ShowNewHireReport() {
        JTextField startField = new JTextField(10);
        JTextField endField = new JTextField(10);
        JButton runBtn = new JButton("Run Report");

        // Top row: the date inputs and the button
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        formPanel.add(startField);
        formPanel.add(new JLabel("End Date (YYYY-MM-DD):"));
        formPanel.add(endField);
        formPanel.add(runBtn);

        // Area below the form where the results appear
        JPanel resultsPanel = new JPanel(new BorderLayout());

        JPanel reportPanel = new JPanel(new BorderLayout(10, 10));
        reportPanel.add(formPanel, BorderLayout.NORTH);
        reportPanel.add(resultsPanel, BorderLayout.CENTER);

        // Run the report when the button is clicked or Enter is pressed in the End Date box
        runBtn.addActionListener(e -> RunNewHireReport(startField.getText(), endField.getText(), resultsPanel));
        endField.addActionListener(e -> RunNewHireReport(startField.getText(), endField.getText(), resultsPanel));

        SetOutput(reportPanel);
    }

    private void RunNewHireReport(String startText, String endText, JPanel resultsPanel) {
        LocalDate start;
        LocalDate end;

        // Check that both dates are real dates in YYYY-MM-DD format
        try {
            start = LocalDate.parse(startText.trim());
            end = LocalDate.parse(endText.trim());
        } catch (DateTimeParseException ex) {
            ShowInPanel(resultsPanel, new JLabel("Please enter both dates as YYYY-MM-DD (e.g. 2024-01-31)."));
            return;
        }

        if (start.isAfter(end)) {
            ShowInPanel(resultsPanel, new JLabel("Start date must be on or before the end date."));
            return;
        }

        try {
            List<Object[]> rows = new NewHireReportDatabase().findHiredBetween(start, end);

            if (rows.isEmpty()) {
                ShowInPanel(resultsPanel, new JLabel("No employees were hired between " + start + " and " + end + "."));
                return;
            }

            // Table model with headers; cells are read-only
            DefaultTableModel model = new DefaultTableModel(NewHireReportDatabase.COLUMNS, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Object[] row : rows) {
                model.addRow(row);
            }

            JTable table = new JTable(model);
            table.getTableHeader().setReorderingAllowed(false);

            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setBorder(BorderFactory.createTitledBorder(
                    "New Hires: " + start + " to " + end + " (" + rows.size() + " employees)"));

            ShowInPanel(resultsPanel, scrollPane);

        } catch (SQLException ex) {
            ShowInPanel(resultsPanel, new JLabel("Could not load new hire report: " + ex.getMessage()));
        }
    }

    // Like SetOutput, but replaces only the results area so the date form stays on screen
    private void ShowInPanel(JPanel panel, JComponent component) {
        panel.removeAll();
        panel.add(component, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }

    private void AddInfoRow(JPanel panel, String labelText, String value) {
        JLabel label = new JLabel(labelText);
        label.setFont(label.getFont().deriveFont(Font.BOLD));

        panel.add(label);
        panel.add(new JLabel(value));
    }

    @Override
    public void Execute() throws SQLException 
    {
        
    }
}