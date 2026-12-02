package employeemanagement;

import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;

public class AdminDashboard extends EmployeeDashboard{
    private JButton generateReportBtn;
    private JButton updateEmpSalaryBtn;
    
    private JButton searchBtn;
    private JTextField empSearchField;
    private JComboBox empAutoSearch;
    public AdminDashboard()
    {
        ShowGraphics();
    }

    @Override
    public void ShowGraphics() {
        super.ShowGraphics();
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        generateReportBtn.setMargin(new Insets(50, 50, 50, 50));
        add(generateReportBtn, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        updateEmpSalaryBtn.setMargin(new Insets(50, 50, 50, 50));
        add(updateEmpSalaryBtn, gbc);


    }
    
}
