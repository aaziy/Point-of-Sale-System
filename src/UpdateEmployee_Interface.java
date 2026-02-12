import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class UpdateEmployee_Interface extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    // Constants for component placement and size
    private static final int LABEL_X_POSITION = 90;
    private static final int FIELD_X_POSITION = 180;
    private static final int LABEL_WIDTH = 150;
    private static final int FIELD_WIDTH = 150;
    private static final int BUTTON_WIDTH = 80;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_Y_POSITION = 200;
    private static final int LABEL_Y_POSITION_INCREMENT = 35; // Vertical increment between labels and fields

    // GUI widgets for this interface
    private JTextField username;
    private JPasswordField password;
    private JButton enterButton;
    private JButton exitButton;
    private JLabel userToolTip;
    private JLabel passToolTip;
    private JTextField position;
    private JLabel positionToolTip;
    private JTextField name;
    private JLabel nameToolTip;

    private Admin_Interface admin;

    public UpdateEmployee_Interface(Admin_Interface admin) {
        super("SG Technologies - Update Employee Info");
        setLayout(null);
        setSize(520, 300);
        setLocation(500, 280);

        this.admin = admin;

        // Create labels and text fields
        userToolTip = createLabel("Username:", LABEL_X_POSITION, 30);
        nameToolTip = createLabel("Name:", LABEL_X_POSITION, 65);
        passToolTip = createLabel("Password:", LABEL_X_POSITION, 110);
        positionToolTip = createLabel("Position:", LABEL_X_POSITION, 145);

        username = createTextField(FIELD_X_POSITION, 30);
        name = createTextField(FIELD_X_POSITION, 65);

        password = new JPasswordField(15);
        password.setBounds(FIELD_X_POSITION, 110, FIELD_WIDTH, 20);
        add(password);

        position = createTextField(FIELD_X_POSITION, 145);

        // Create buttons
        enterButton = createButton("Enter", FIELD_X_POSITION - 10, BUTTON_Y_POSITION);
        exitButton = createButton("Exit", FIELD_X_POSITION + BUTTON_WIDTH + 10, BUTTON_Y_POSITION);

        // Add action listeners to buttons
        enterButton.addActionListener(this);
        exitButton.addActionListener(this);
    }

    @SuppressWarnings("deprecation")
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == enterButton) {
            int result = updateEmployeeInfo();
            handleUpdateResult(result);
            closeCurrentInterface();
        } else if (event.getSource() == exitButton) {
            closeCurrentInterface();
        }
    }

    private int updateEmployeeInfo() {
        EmployeeManagement management = new EmployeeManagement();
        return management.update(username.getText(), password.getText(), position.getText(), name.getText());
    }

    private void handleUpdateResult(int result) {
        switch (result) {
            case -1:
                JOptionPane.showMessageDialog(null, "Employee with such username doesn't exist");
                break;
            case -2:
                JOptionPane.showMessageDialog(null, "Invalid employee position");
                break;
            default:
                updateAdminInterface();
                break;
        }
    }

    private void closeCurrentInterface() {
        this.setVisible(false);
        dispose();
    }

    private void updateAdminInterface() {
        // Dispose and re-open the Admin_Interface, ensuring no changes are made to other files
        admin.setVisible(false);
        admin.dispose();
        POSSystem sys = new POSSystem();
        admin = new Admin_Interface(sys);
        admin.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        admin.setVisible(true);
    }

    private JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, LABEL_WIDTH, 20);
        add(label);
        return label;
    }

    private JTextField createTextField(int x, int y) {
        JTextField textField = new JTextField(15);
        textField.setBounds(x, y, FIELD_WIDTH, 20);
        add(textField);
        return textField;
    }

    private JButton createButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        add(button);
        return button;
    }
}
