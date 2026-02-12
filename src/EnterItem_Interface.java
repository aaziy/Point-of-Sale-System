import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class EnterItem_Interface extends JFrame implements ActionListener
{
    private static final long serialVersionUID = 1L;

    // GUI widgets for this interface
    private JTextField itemID;
    private JTextField amount;
    private JButton enterButton;
    private JButton exitButton;

    private String ID = "";
    private String quantity = "";
    private PointOfSale transaction;
    private boolean checkFlag;
    private JLabel amountToolTip;
    private JLabel itemToolTip;
    private String operation;
    private JTextArea transDialog;

    private int choice;

    public EnterItem_Interface(PointOfSale transac, boolean addFlag, JTextArea transactionDialog, String operation, int choice)
    {
        super("SG Technologies - Enter Item");
        setLayout(null);
        setSize(520, 200);
        setLocation(500, 280);

        this.operation = operation;
        this.choice = choice;
        transaction = transac;
        checkFlag = addFlag;
        transDialog = transactionDialog;

        enterButton = new JButton("Enter");
        enterButton.setBounds(170, 100, 80, 20);
        add(enterButton);

        exitButton = new JButton("Exit");
        exitButton.setBounds(270, 100, 80, 20);
        add(exitButton);

        itemID = new JTextField(15);
        itemID.setToolTipText("itemID:");
        itemID.setBounds(180, 30, 150, 20);
        add(itemID);

        itemToolTip = new JLabel("Item ID:");
        itemToolTip.setBounds(90, 30, 150, 20);
        add(itemToolTip);

        if (addFlag) { // If it is adding an item to list, also requests amount
            amount = new JTextField(15);
            amount.setToolTipText("amount");
            amount.setBounds(180, 65, 150, 20);
            add(amount);

            amountToolTip = new JLabel("Amount:");
            amountToolTip.setBounds(90, 65, 150, 20);
            add(amountToolTip);
        }

        enterButton.addActionListener(this);
        exitButton.addActionListener(this);
    }

    public void actionPerformed(ActionEvent event)
    {
        if (event.getSource() == enterButton) {
            handleEnterButtonAction();
        } else if (event.getSource() == exitButton) {
            closeWindow();
        }
    }

    private void handleEnterButtonAction() {
        ID = itemID.getText();
        if (checkFlag) {
            handleAddItem();
        } else {
            handleRemoveItem();
        }
        closeWindow();
    }

    private void handleAddItem() {
        quantity = amount.getText();
        if (!transaction.enterItem(getItemID(), getAmount())) {
            JOptionPane.showMessageDialog(null, "Item not found on inventory");
        } else {
            transaction.updateTotal();
            updateTextArea();
        }
    }

    private void handleRemoveItem() {
        if (!transaction.removeItems(getItemID())) {
            JOptionPane.showMessageDialog(null, "No such item on cart");
        } else {
            updateTextArea();
        }
    }

    private void closeWindow() {
        this.setVisible(false);
        dispose();
    }

    private void updateTextArea()
    {
        StringBuilder text = new StringBuilder();
        List<Item> transactionItem = transaction.getCart();
        for (Item temp : transactionItem)
        {
            String itemString = temp.getItemID() + "\t" + temp.getItemName() + " \t" + "x" + temp.getAmount() + "\t$" + String.format("%.2f", temp.getAmount() * temp.getPrice()) + "\n";
            text.append(itemString);
        }

        if (operation.equals("Return") && (choice == 0))
            text.append("\nTotal Price When Items Were Rented: $" + String.format("%.2f", transaction.getTotal()) + "\n");
        else
            text.append("\nTotal: $" + String.format("%.2f", transaction.getTotal()) + "\n");

        transDialog.setText(text.toString());
    }

    public int getItemID() {
        return Integer.parseInt(ID);
    }

    public int getAmount() {
        return Integer.parseInt(quantity);
    }

    public void disposeThis() {
        dispose();
    }
}
