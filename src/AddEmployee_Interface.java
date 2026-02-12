import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.awt.*;

public class AddEmployee_Interface extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private JTextField employeeNameField;
    private JPasswordField employeePasswordField;
    private JButton enterButton;
    private JButton exitButton;
    private JLabel passwordLabel;
    private JLabel nameLabel;

    private Admin_Interface admin;
    private EmployeeManagement management;
    private boolean registeringCashier;

    // Constructor
    public AddEmployee_Interface(boolean regCashier, Admin_Interface admin) {
        super("SG Technologies - Register Employee");
        this.registeringCashier = regCashier;
        this.admin = admin;
        this.management = new EmployeeManagement();
        initializeUI();
    }

    // Method to initialize UI components
    private void initializeUI() {
        setLayout(new GridBagLayout());
        setSize(520, 200);
        setLocation(500, 280);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Name Label and Field
        nameLabel = new JLabel("Name:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(nameLabel, gbc);

        employeeNameField = new JTextField(15);
        employeeNameField.setToolTipText("Enter Employee Name");
        gbc.gridx = 1;
        gbc.gridy = 0;
        add(employeeNameField, gbc);

        // Password Label and Field
        passwordLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(passwordLabel, gbc);

        employeePasswordField = new JPasswordField(15);
        employeePasswordField.setToolTipText("Enter Password");
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(employeePasswordField, gbc);

        // Enter Button
        enterButton = new JButton("Enter");
        enterButton.addActionListener(this);
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(enterButton, gbc);

        // Exit Button
        exitButton = new JButton("Exit");
        exitButton.addActionListener(this);
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(exitButton, gbc);
    }

    // Action Listener for buttons
    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == enterButton) {
            handleEnterButton();
        } else if (event.getSource() == exitButton) {
            handleExitButton();
        }
    }

    // Method to handle Enter button actions
    private void handleEnterButton() {
        String name = employeeNameField.getText().trim();
        String password = new String(employeePasswordField.getPassword()).trim();

        if (validateInput(name, password)) {
            try {
                management.add(name, password, registeringCashier);
                reloadAdminInterface();
                closeWindow();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error registering employee: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Method to handle Exit button actions
    private void handleExitButton() {
        closeWindow();
    }

    // Method to validate user input
    private boolean validateInput(String name, String password) {
        if (name.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Password cannot be empty.", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    // Method to reload Admin Interface
    private void reloadAdminInterface() {
        admin.setVisible(false);
        admin.dispose();

        POSSystem sys = new POSSystem();
        admin = new Admin_Interface(sys);
        admin.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        admin.setVisible(true);
    }

    // Method to close the current window
    private void closeWindow() {
        this.setVisible(false);
        this.dispose();
    }
}
