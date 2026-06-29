package com.group4.piecebypc.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Motherboard extends Product {

    public Motherboard(String id, String name, double price, String brand, String description, String category, String searchName, List<String> imageUrls, int viewCount, Map<String, Object> specs) {
        super(id, name, price, brand, description, "Motherboard", searchName, imageUrls, viewCount, specs);
    }

    public String getSocket() {
        Object val = getSpecs().get("socket");
        if (val != null) {
            return val.toString();
        } else {
            return "Unknown";
        }
    }

    public String getFormFactor() {
        Object val = getSpecs().get("formFactor");
        if (val != null) {
            return val.toString();
        } else {
            return "Unknown";
        }
    }

}
