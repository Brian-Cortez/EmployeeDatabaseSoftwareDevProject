package employeemanagement;

import java.awt.BorderLayout;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboard extends EmployeeDashboard {

    private static AdminDashboard instance;

    private JButton generateReportBtn;
    private JButton manageEmployeesBtn;
    private JButton updateEmpSalaryBtn;

    private JButton searchBtn;
    private JTextField empSearchField;
    private JComboBox<String> empAutoSearch;

    private final EmployeeSearchService searchService = new EmployeeSearchService();

    @SuppressWarnings("OverridableMethodCallInConstructor")
    public AdminDashboard() {
        super(false);
        ShowGraphics();
    }

    public static AdminDashboard getInstance() {

        if (instance == null) {
            instance = new AdminDashboard();
        }

        return instance;
    }

    @Override
    public void ShowGraphics() {

        super.ShowGraphics();

        InitAdminComponents();

        // Add additional sidebar buttons
        AddSidebarButton(generateReportBtn, 3);
        AddSidebarButton(updateEmpSalaryBtn, 4);

        // Move the filler underneath all buttons
        AddSidebarButton(manageEmployeesBtn, 5);
        AddSidebarFiller(6);

        // Add search components to the top
        searchPanel.add(empAutoSearch);
        searchPanel.add(empSearchField);
        searchPanel.add(searchBtn);

        revalidate();
        repaint();
    }

    private void InitAdminComponents() {

        manageEmployeesBtn = new JButton("Manage Employees");
        generateReportBtn = new JButton("Generate Report");
        updateEmpSalaryBtn = new JButton("Update Employee Salary");

        searchBtn = new JButton("Search");
        empSearchField = new JTextField(25);

        empAutoSearch = new JComboBox<>(new String[] {
            "Employee ID",
            "First Name",
            "Last Name",
            "SSN",
            "Date of Birth"
        });

        AdminButtonSetup();
    }

    private void AdminButtonSetup() {

        manageEmployeesBtn.addActionListener(e -> SetOutput(new HRConsole(0)));
        generateReportBtn.addActionListener(e -> {
            ShowReport();
        });

        updateEmpSalaryBtn.addActionListener(e -> {
            SetOutput(new HRConsole(4));
        });

        searchBtn.addActionListener(e -> {

            //! retrieves the value the user typed
            String searchValue = empSearchField.getText();

            String searchType = (String) empAutoSearch.getSelectedItem();

            RunSearch(searchType, searchValue);
        });

        // Pressing Enter in the search box also searches
        empSearchField.addActionListener(e -> searchBtn.doClick());
    }

    // Runs the search off the screen thread so the window does not freeze
    private void RunSearch(String searchType, String searchValue) {

        searchBtn.setEnabled(false);
        SetOutput(new JLabel("Searching..."));

        new SwingWorker<List<EmployeeRecord>, Void>() {

            @Override
            protected List<EmployeeRecord> doInBackground() throws Exception {
                return searchService.search(searchType, searchValue);
            }

            @Override
            protected void done() {
                searchBtn.setEnabled(true);
                try {
                    ShowSearchResults(get());
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    if (cause instanceof IllegalArgumentException) {
                        SetOutput(new JLabel(cause.getMessage()));
                    } else {
                        System.out.println("Search error: " + cause);
                        SetOutput(new JLabel("Could not search the database. Try again later."));
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void ShowSearchResults(List<EmployeeRecord> results) {

        if (results.isEmpty()) {
            SetOutput(new JLabel("No match for employee."));
            return;
        }

        String[] columns = { "Employee ID", "First Name", "Last Name", "Email",
                             "Hire Date", "Salary", "SSN", "Date of Birth" };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (EmployeeRecord record : results) {
            model.addRow(record.toRow());
        }

        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(results.size() + " employee(s) found"), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        SetOutput(panel);
    }

    private void ShowReport() {

       SetOutput(new HRConsole(9));
    }
}