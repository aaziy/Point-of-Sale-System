import java.io.*;
import java.util.*;

abstract class PointOfSale {
  //attributes
  public double totalPrice = 0;
  private static float discount = 0.90f;
  public boolean unixOS = true;
  public double tax = 1.06;

  public boolean returnSale = true;

  public static String couponNumber = "Database/couponNumber.txt";
  public static String tempFile = "Database/temp.txt";

  Inventory inventory = Inventory.getInstance();

  public List<Item> databaseItem = new ArrayList<Item>(); // List of all items in the database
  public List<Item> transactionItem = new ArrayList<Item>(); // Items in this transaction

  public boolean startNew(String databaseFile) {
    return inventory.accessInventory(databaseFile, databaseItem);
  }

  public boolean enterItem(int itemID, int amount) {
    detectSystem();
    boolean foundItem = false;

    for (Item item : databaseItem) {
      if (item.getItemID() == itemID) {
        // Reusing existing Item object instead of creating a new one in each loop iteration
        transactionItem.add(new Item(itemID, item.getItemName(), item.getPrice(), amount));
        foundItem = true;
        break;
      }
    }

    return foundItem;
  }

  public double updateTotal() {
    if (transactionItem.isEmpty()) {
      return totalPrice;
    }

    Item lastItem = transactionItem.get(transactionItem.size() - 1);
    totalPrice += lastItem.getPrice() * lastItem.getAmount();
    
    // Print the running total
    return totalPrice;
  }

  public boolean coupon(String couponNo) {
    Set<String> coupons = new HashSet<>();
    try (BufferedReader textReader = new BufferedReader(new FileReader(couponNumber))) {
      String line;
      while ((line = textReader.readLine()) != null) {
        coupons.add(line);
      }
    } catch (FileNotFoundException ex) {
      System.out.println("Unable to open file 'couponNumber'");
      return false;
    } catch (IOException ex) {
      System.out.println("Error reading file 'couponNumber'");
      return false;
    }

    boolean valid = coupons.contains(couponNo);
    if (valid) {
      totalPrice *= discount;
    }

    return valid;
  }

  public void createTemp(int id, int amount) {
    try (BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile, true))) {
      bw.write(id + " " + amount);
      bw.newLine();
    } catch (IOException e) {
      System.err.println("Error: " + e.getMessage());
    }
  }

  public boolean removeItems(int itemID) {
    int index = -1;
    for (int i = 0; i < transactionItem.size(); i++) {
      if (itemID == transactionItem.get(i).getItemID()) {
        index = i;
        break;
      }
    }

    if (index != -1) {
      Item item = transactionItem.get(index);
      totalPrice -= item.getPrice() * item.getAmount();
      deleteTempItem(itemID);
      transactionItem.remove(index);

      if (transactionItem.isEmpty()) {
        new File(tempFile).delete();
      }
      return true;
    }

    return false;
  }

  public double getTotal() {
    return totalPrice;
  }

  public void detectSystem() {
    if (System.getProperty("os.name").startsWith("W") || System.getProperty("os.name").startsWith("w")) {
      // Windows specific code (commented out for portability)
    }
  }

  public boolean creditCard(String card) {
    if (card.length() != 16) {
      return false;
    }
    for (int i = 0; i < 16; i++) {
      if (!Character.isDigit(card.charAt(i))) {
        return false;
      }
    }
    return true;
  }

  public Item lastAddedItem() {
    return transactionItem.get(transactionItem.size() - 1);
  }

  public List<Item> getCart() {
    return transactionItem;
  }

  public int getCartSize() {
    return transactionItem.size();
  }

  public abstract double endPOS(String textFile);
  public abstract void deleteTempItem(int id);
  public abstract void retrieveTemp(String textFile);
}
