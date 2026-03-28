package com.taskknight.model;

/**
 * Represents a gear item in the player's inventory.
 * Maps to the 'inventory' table in SQLite.
 */
public class InventoryItem {

    public enum ItemType {
        SWORD, CAPE, SHIELD, HELM, BOOTS, AMULET
    }

    private int id;
    private int userId;
    private String itemName;
    private ItemType itemType;
    private int levelRequired;
    private boolean equipped;
    private String imagePath;

    // ── Constructors ──────────────────────────────────────────

    public InventoryItem() {}

    public InventoryItem(int userId, String itemName,
                         ItemType itemType, int levelRequired) {
        this.userId        = userId;
        this.itemName      = itemName;
        this.itemType      = itemType;
        this.levelRequired = levelRequired;
        this.equipped      = false;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int getId()                          { return id; }
    public void setId(int id)                  { this.id = id; }

    public int getUserId()                      { return userId; }
    public void setUserId(int userId)          { this.userId = userId; }

    public String getItemName()                 { return itemName; }
    public void setItemName(String n)          { this.itemName = n; }

    public ItemType getItemType()               { return itemType; }
    public void setItemType(ItemType t)        { this.itemType = t; }

    public int getLevelRequired()               { return levelRequired; }
    public void setLevelRequired(int l)        { this.levelRequired = l; }

    public boolean isEquipped()                 { return equipped; }
    public void setEquipped(boolean e)         { this.equipped = e; }

    public String getImagePath()                { return imagePath; }
    public void setImagePath(String p)         { this.imagePath = p; }

    @Override
    public String toString() {
        return "InventoryItem{name='" + itemName +
                "', type=" + itemType +
                ", lvlReq=" + levelRequired + "}";
    }
}