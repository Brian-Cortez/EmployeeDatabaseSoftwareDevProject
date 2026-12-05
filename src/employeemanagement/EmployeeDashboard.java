package employeemanagement;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public final class EmployeeDashboard extends JPanel implements BaseGraphics, SqlCommand {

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
            SetOutput(new JLabel("Personal Information"));
        });

        vPayInfobtn.addActionListener(e -> {
            SetOutput(new JLabel("Pay History"));
        });

        vNewHireReport.addActionListener(e -> {
            SetOutput(new JLabel("New Hire Report"));
        });
    }

    @Override
    public void Execute() throws SQLException 
    {
        
    }
}