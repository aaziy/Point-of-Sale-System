import java.io.*;

public class POR extends PointOfSale {
    long phoneNum;

    public POR(long phoneNum) {
        this.phoneNum = phoneNum;
    }

    // Helper method to handle file operations (delete or retrieve)
    private void handleFileOperations(String action, String outputFile) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(tempFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Process and write data depending on action
                if ("delete".equals(action)) {
                    // Handle deletion logic
                    String[] lineSort = line.split(" ");
                    int itemID = Integer.parseInt(lineSort[0]);
                    if (transactionItem.stream().noneMatch(item -> item.getItemID() == itemID)) {
                        writer.write(line);
                        writer.write(System.getProperty("line.separator"));
                    }
                } else if ("retrieve".equals(action)) {
                    // Handle retrieval logic
                    writer.write(line);
                    writer.write(System.getProperty("line.separator"));
                }
            }
        }
    }

    // Refactored method to delete temp item
    public void deleteTempItem(int id) {
        try {
            String temp = "Database/newTemp.txt";
            if (System.getProperty("os.name").startsWith("W") || System.getProperty("os.name").startsWith("w")) {
                // Handle Windows path, if needed
            }
            File tempF = new File(temp);
            handleFileOperations("delete", temp);
            File file = new File(tempFile);
            file.delete();
            tempF.renameTo(new File(tempFile));
        } catch (IOException ex) {
            System.out.println("Error processing file 'temp'");
        }
    }

    // Refactored method to process payment
    private void processPayment() {
        totalPrice *= tax; // Calculates price with tax
    }

    // Refactored method to update inventory and clear temp data
    private void updateInventoryAndClear(String textFile) {
        inventory.updateInventory(textFile, transactionItem, databaseItem, true);
        new File(tempFile).delete();
        databaseItem.clear();
        transactionItem.clear();
    }

    // Refactored method to end the point of sale
    @SuppressWarnings("static-access")
    public double endPOS(String textFile) {
        Management man = new Management();
        man.addRental(this.phoneNum, this.transactionItem);
        detectSystem();

        if (!transactionItem.isEmpty()) {
            processPayment();
            updateInventoryAndClear(textFile);
        }

        return totalPrice;
    }

    // Refactored method to retrieve temporary data
    public void retrieveTemp(String textFile) {
        try {
            handleFileOperations("retrieve", textFile);
            inventory.accessInventory(textFile, databaseItem);
            updateTotal();
        } catch (IOException ex) {
            System.out.println("Error processing file 'temp'");
        }
    }
}
