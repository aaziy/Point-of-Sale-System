import java.io.*;
import java.util.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

public class POS extends PointOfSale {
  
  public POS() {}

  // Refactored deleteTempItem method
  public void deleteTempItem(int id) {
    String temp = "Database/newTemp.txt";
    if (System.getProperty("os.name").startsWith("W") || System.getProperty("os.name").startsWith("w")) {
      // temp = "..\\Database\\newTemp.txt"; 
    }

    File tempF = new File(temp);
    File file = new File(tempFile);

    try (BufferedReader reader = new BufferedReader(new FileReader(tempFile));
         BufferedWriter writer = new BufferedWriter(new FileWriter(tempF))) {

      String type = reader.readLine();
      writer.write(type);
      writer.write(System.getProperty("line.separator"));

      // Iterate and filter items to write to temp file
      for (int i = 0; i < transactionItem.size(); i++) {
        if (transactionItem.get(i).getItemID() != id) {
          writer.write(transactionItem.get(i).getItemID() + " " + transactionItem.get(i).getAmount());
          writer.write(System.getProperty("line.separator"));
        }
      }

      file.delete();
      tempF.renameTo(file);

    } catch (IOException ex) {
      System.out.println("Error reading or writing file 'temp'");
    }
  }

  // Refactored endPOS method
  public double endPOS(String textFile) {
    detectSystem();
    if (transactionItem.size() > 0) {
      totalPrice = totalPrice * tax;  // Calculates price with tax
      inventory.updateInventory(textFile, transactionItem, databaseItem, true);

      // Delete log file
      File file = new File(tempFile);
      file.delete();

      // Invoice record
      try (BufferedWriter bw2 = new BufferedWriter(new FileWriter("Database/saleInvoiceRecord.txt", true))) {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        Calendar cal = Calendar.getInstance();
        bw2.write(dateFormat.format(cal.getTime()));
        bw2.write(System.getProperty("line.separator"));

        for (int i = 0; i < transactionItem.size(); i++) {
          String log = Integer.toString(transactionItem.get(i).getItemID()) + " "
                    + transactionItem.get(i).getItemName() + " "
                    + Integer.toString(transactionItem.get(i).getAmount()) + " "
                    + Double.toString(transactionItem.get(i).getPrice() * transactionItem.get(i).getAmount());
          bw2.write(log);
          bw2.write(System.getProperty("line.separator"));
        }

        bw2.write("Total with tax: " + totalPrice);
        bw2.newLine();

      } catch (IOException e) {
        System.out.println("Unable to write to sale invoice record.");
      }

      // Clear transaction and database items
      databaseItem.clear();
      transactionItem.clear();
      return totalPrice;
    }

    return 0.0;
  }

  // Refactored retrieveTemp method
  public void retrieveTemp(String textFile) {
    try (BufferedReader textReader = new BufferedReader(new FileReader(tempFile))) {
      String line = textReader.readLine();
      inventory.accessInventory(textFile, databaseItem);

      while ((line = textReader.readLine()) != null) {
        String[] lineSort = line.split(" ");
        int itemNo = Integer.parseInt(lineSort[0]);
        int itemAmount = Integer.parseInt(lineSort[1]);
        enterItem(itemNo, itemAmount);
      }
      updateTotal();

    } catch (IOException ex) {
      System.out.println("Error reading file 'temp'");
    }
  }
}
