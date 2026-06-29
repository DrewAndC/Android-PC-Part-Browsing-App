package com.group4.piecebypc.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PSU extends Product {
    
    public PSU(String id, String name, double price, String brand, String description, String category, String searchName, List<String> imageUrls, int viewCount, Map<String, Object> specs){
        super(id, name, price, brand, description, "PSU", searchName, imageUrls, viewCount, specs);
    }
    
    public int getWattage() {
        Object val = getSpecs().get("wattage");
        if (val instanceof Number) {
            return ((Number) val).intValue();
        } else {
            return 0;
        }
    }

    public String getCertification() {
        Object val = getSpecs().get("certification");
        if (val != null) {
            return val.toString();
        } else {
            return "Unknown";
        }
    }

    public String getModular() {
        Object val = getSpecs().get("modular");
        if (val != null) {
            return val.toString();
        } else {
            return "Unknown";
        }
    }
}
