package com.group4.piecebypc.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CPU extends Product {

    public CPU(String id, String name, double price, String brand, String description, String category, String searchName, List<String> imageUrls, int viewCount, Map<String, Object> specs) {
        super(id, name, price, brand, description, "CPU", searchName, imageUrls, viewCount, specs);
    }

    // CPU category specific getters

    public String getSocket() {
        Object val = getSpecs().get("socket");
        if (val != null) {
            return val.toString();
        } else {
            return "Unknown";
        }
    }

    public int getTdp() {
        Object val = getSpecs().get("maxTDP");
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

    public int getCores() {
        Object val = getSpecs().get("cores");
        if (val instanceof Number) {
            return ((Number) val).intValue();
        } else {
            return 0;
        }
    }

    public int getThreads() {
        Object val = getSpecs().get("threads");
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
}
