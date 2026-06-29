package com.group4.piecebypc.models;

public class Category {
    private String id;
    private String name;
    private String iconName;
    private int displayOrder;

    public Category(String id, String name, String iconName, int displayOrder) {
        this.id = id;
        this.name = name;
        this.iconName = iconName;
        this.displayOrder = displayOrder;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getIconName() {
        return iconName;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
