package employeemanagement;

import javax.swing.*;

public class AdminDashboard extends EmployeeDashboard {

    private static AdminDashboard instance;

    private JButton generateReportBtn;
    private JButton updateEmpSalaryBtn;

    private JButton searchBtn;
    private JTextField empSearchField;
    private JComboBox<String> empAutoSearch;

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
        AddSidebarFiller(5);

        // Add search components to the top
        searchPanel.add(empAutoSearch);
        searchPanel.add(empSearchField);
        searchPanel.add(searchBtn);

        revalidate();
        repaint();
    }

    private void InitAdminComponents() {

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

        generateReportBtn.addActionListener(e -> {
            ShowReport();
        });

        updateEmpSalaryBtn.addActionListener(e -> {
            SetOutput(new JLabel("Update Employee Salary"));
        });

        searchBtn.addActionListener(e -> {

            //! retrieves the value the user typed
            String searchValue = empSearchField.getText();

            String searchType = (String) empAutoSearch.getSelectedItem();

            System.out.println(searchType + ": " + searchValue);

            // Execute employee search SQL command here
            switch (searchType) {
                case "Employee ID" -> {
                    //Add code here

                }
                case "First Name" -> {
                    //Add code here

                }
                case "Last Name" -> {
                    //Add code here

                }
                case "SSN" -> {
                    //Add code here

                }
                case "Date of Birth" -> {
                    //Add code here
                    
                }
                default -> {
                }
            }
        });
    }

    private void ShowReport() {

       //use the SetOutput function here
    }
}