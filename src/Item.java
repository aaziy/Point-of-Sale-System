/**
 * Represents an item in an inventory.
 */
public class Item {

    // Attributes
    private int itemID;      // Unique identifier for the item
    private String itemName; // Name of the item
    private float price;     // Price of the item
    private int amount;      // Quantity of the item in the inventory

    /**
     * Constructor to initialize an Item object.
     * @param itemID The ID of the item
     * @param itemName The name of the item
     * @param price The price of the item
     * @param amount The quantity of the item in stock
     */
    public Item(int itemID, String itemName, float price, int amount) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        this.itemID = itemID;
        this.itemName = itemName;
        this.price = price;
        this.amount = amount;
    }

    // Getter methods
    protected String getItemName() { return itemName; }
    protected int getItemID() { return itemID; }
    protected float getPrice() { return price; }
    protected int getAmount() { return amount; }

    /**
     * Updates the amount of this item in inventory.
     * @param amount The new quantity of the item
     */
    public void updateAmount(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        this.amount = amount;
    }

    /**
     * Provides a string representation of the item.
     * @return A string with details about the item
     */
    @Override
    public String toString() {
        return "Item ID: " + itemID + ", Name: " + itemName + ", Price: " + price + ", Amount: " + amount;
    }
}
