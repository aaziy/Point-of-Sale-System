public class ReturnItem {

    // Attributes
    private int itemId;
    private int daysSinceReturn;

    // Constructor
    public ReturnItem(int itemId, int daysSinceReturn) {
        this.itemId = itemId;
        this.daysSinceReturn = daysSinceReturn;
    }

    // Getter for itemId (keeping the original method name for backward compatibility)
    public int getItemID() {
        return itemId;
    }

    // Getter for daysSinceReturn (keeping the original method name for backward compatibility)
    public int getDays() {
        return daysSinceReturn;
    }

    // New, more standard getter methods (optional, for future use or if needed)
    public int getItemId() {
        return itemId;
    }

    public int getDaysSinceReturn() {
        return daysSinceReturn;
    }
}
