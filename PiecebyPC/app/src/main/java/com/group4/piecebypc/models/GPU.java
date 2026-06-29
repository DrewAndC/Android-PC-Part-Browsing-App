package com.group4.piecebypc.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GPU extends Product {

    public GPU(String id, String name, double price, String brand, String description, String category, String searchName, List<String> imageUrls, int viewCount, Map<String, Object> specs){
        super(id, name, price, brand, description, "GPU", searchName, imageUrls, viewCount, specs);
    }
    
    // GPU category specific getters

    public int getMemorySize() {
        Object val = getSpecs().get("memorySize");
        if (val instanceof Number) {
            return ((Number) val).intValue();
        } else {
            return 0;
        }
    }

    public int getPowerDraw() {
        Object val = getSpecs().get("powerDraw");
        if (val instanceof Number) {
            return ((Number) val).intValue();
        } else {
            return 0;
        }
    }

    public double getBoostClock() {
        Object val = getSpecs().get("boostClock");
        if (val instanceof Number) {
            return ((Number) val).doubleValue();
        } else {
            return 0.0;
        }
    }

    public Map<String, Object> getCompatibilityParams() {
        Map<String, Object> params = new java.util.HashMap<>();
    
        int powerDraw = getPowerDraw();

        // add power draw to params if greater than 0
        if (powerDraw > 0) {
            params.put("powerDraw", powerDraw);
        }
        
        return params;
    }
}
