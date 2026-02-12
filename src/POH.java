import java.io.*;
import java.util.*;

public class POH extends PointOfSale {
    List<ReturnItem> returnList = new ArrayList<>();
    long phone;

    public POH() {
        this.phone = 0;
    }

    public POH(long phone) {
        this.phone = phone;
    }

    // Refactored deleteTempItem method
    public void deleteTempItem(int id) {
        String tempFilePath = "Database/newTemp.txt";
        if (System.getProperty("os.name").startsWith("W") || System.getProperty("os.name").startsWith("w")) {
            // tempFilePath = "..\\Database\\newTemp.txt"; 
        }
        File tempFile = new File(tempFilePath);

        try (BufferedReader reader = new BufferedReader(new FileReader(tempFilePath));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

            String type = reader.readLine();
            String phone = reader.readLine();

            writer.write(type);
            writer.write(System.getProperty("line.separator"));
            writer.write(phone);
            writer.write(System.getProperty("line.separator"));

            for (Item item : transactionItem) {
                if (item.getItemID() != id) {
                    writer.write(item.getItemID() + " " + item.getAmount());
                    writer.write(System.getProperty("line.separator"));
                }
            }

            // Deleting and renaming the temp file after writing
            new File(tempFilePath).delete();
            tempFile.renameTo(new File(tempFilePath));

        } catch (FileNotFoundException ex) {
            System.out.println("Unable to open file 'temp'");
        } catch (IOException ex) {
            System.out.println("Error reading file 'temp'");
        }
    }

    // Refactored endPOS method
    public double endPOS(String textFile) {
        double totalPrice = 0;

        if (returnSale) {
            try (BufferedWriter bw2 = new BufferedWriter(new FileWriter("Database/returnSale.txt", true))) {
                bw2.write(System.getProperty("line.separator"));
                for (Item item : transactionItem) {
                    String log = item.getItemID() + " " + item.getItemName() + " " +
                                 item.getAmount() + " " +
                                 (item.getPrice() * item.getAmount());
                    bw2.write(log);
                    bw2.write(System.getProperty("line.separator"));
                }
                bw2.newLine();
            } catch (FileNotFoundException e) {
                System.out.println("Unable to open file Log File for logout");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        if (!transactionItem.isEmpty() && !textFile.isEmpty()) {
            Management management = new Management();
            returnList = management.getLatestReturnDate(phone);
            for (Item transaction : transactionItem) {
                for (ReturnItem returnItem : returnList) {
                    if (transaction.getItemID() == returnItem.getItemID()) {
                        double itemPrice = transaction.getAmount() * transaction.getPrice() * 0.1 * returnItem.getDays();
                        totalPrice += itemPrice;
                        System.out.println("Item Name: " + transaction.getItemName() + "    Days Late: " +
                                           returnItem.getDays() + "   To be paid: " + itemPrice);
                    }
                }
            }
            System.out.println("Total: " + totalPrice);
            inventory.updateInventory(textFile, transactionItem, databaseItem, false);
            management.updateRentalStatus(phone, returnList);
        }

        databaseItem.clear();
        transactionItem.clear();
        return totalPrice;
    }

    // Refactored retrieveTemp method
    public void retrieveTemp(String textFile) {
        try (BufferedReader textReader = new BufferedReader(new FileReader(tempFile))) {
            inventory.accessInventory(textFile, databaseItem);
            String line;
            line = textReader.readLine();
            System.out.println("Phone number:");
            System.out.println(line);

            while ((line = textReader.readLine()) != null) {
                String[] lineSort = line.split(" ");
                int itemNo = Integer.parseInt(lineSort[0]);
                int itemAmount = Integer.parseInt(lineSort[1]);
                enterItem(itemNo, itemAmount);
            }

            updateTotal();
        } catch (FileNotFoundException ex) {
            System.out.println("Unable to open file 'temp'");
        } catch (IOException ex) {
            System.out.println("Error reading file 'temp'");
        }
    }
}
