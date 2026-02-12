import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.io.PrintWriter;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.File;

public class Inventory {

    // Singleton design pattern applied
    private static Inventory uniqueInstance = null;

    // Constants for error messages
    public static final String ERROR_OPEN_FILE = "Unable to open file: ";
    public static final String ERROR_READ_FILE = "Error reading file: ";
    public static final String ERROR_WRITE_FILE = "Error writing to file: ";

    // Constructor
    private Inventory() {}

    public static synchronized Inventory getInstance() {
        if (uniqueInstance == null)
            uniqueInstance = new Inventory();
        return uniqueInstance;
    }

    // Method to access inventory (read items from file)
    public boolean accessInventory(String databaseFile, List<Item> databaseItem) {
        try {
            readInventoryFile(databaseFile, databaseItem);
            return true;
        } catch (IOException e) {
            System.out.println(ERROR_READ_FILE + e.getMessage());
            return false;
        }
    }

    // Helper method to read inventory from file
    private void readInventoryFile(String databaseFile, List<Item> databaseItem) throws IOException {
        try (BufferedReader textReader = new BufferedReader(new FileReader(databaseFile))) {
            String line;
            while ((line = textReader.readLine()) != null) {
                String[] lineSort = line.split(" ");
                databaseItem.add(new Item(
                        Integer.parseInt(lineSort[0]),
                        lineSort[1],
                        Float.parseFloat(lineSort[2]),
                        Integer.parseInt(lineSort[3])
                ));
            }
        }
    }

    // Method to update inventory based on transactions (sale/rental/return)
    public void updateInventory(String databaseFile, List<Item> transactionItem, List<Item> databaseItem, boolean takeFromInventory) {
        for (Item transaction : transactionItem) {
            updateItemAmount(databaseItem, transaction, takeFromInventory);
        }
        writeInventoryToFile(databaseFile, databaseItem);
    }

    // Helper method to update individual item amounts
    private void updateItemAmount(List<Item> databaseItem, Item transaction, boolean takeFromInventory) {
        for (Item item : databaseItem) {
            if (transaction.getItemID() == item.getItemID()) {
                int newAmount = takeFromInventory 
                    ? item.getAmount() - transaction.getAmount() 
                    : item.getAmount() + transaction.getAmount();
                item.updateAmount(newAmount);
                break;
            }
        }
    }

    // Helper method to write updated inventory back to file
    private void writeInventoryToFile(String databaseFile, List<Item> databaseItem) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(databaseFile, false))) {
            for (Item item : databaseItem) {
                writer.write(String.valueOf(item.getItemID()) + " " + item.getItemName() + " " + 
                             item.getPrice() + " " + item.getAmount());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println(ERROR_WRITE_FILE + e.getMessage());
            e.printStackTrace();
        }
    }
}
