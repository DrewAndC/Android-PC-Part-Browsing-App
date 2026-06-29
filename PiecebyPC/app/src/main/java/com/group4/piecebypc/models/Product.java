package com.group4.piecebypc.models;

import java.util.List;
import java.util.Map;
import java.util.Collections;

// note: a change we made for tidying up the architecture was deleting IProductDisplay,
// which was mentioned in our design docs, but it wasn't really useful and everything could be
// done without it anyway.

public class Product {
    private String id;
    private String name;
    private double price;
    private String brand;
    private String description;
    private String category;
    private String searchName;
    private List<String> imageUrls;
    private int viewCount;
    private Map<String, Object> specs;

    public Product(String id, String name, double price, String brand, String description, String category, String searchName, List<String> imageUrls, int viewCount, Map<String, Object> specs){
    
        this.id = id;
        this.name = name;
        this.price = price;
        this.brand = brand;
        this.description = description;
        this.category = category;
        this.searchName = searchName;
        this.imageUrls = imageUrls == null ? Collections.emptyList() : imageUrls;
        this.viewCount = viewCount;
        this.specs = specs == null ? Collections.emptyMap() : specs;
    }

    // core interface getters

    public String getName(){
        return name;
    }

    public double getPrice(){
        return price;
    }

    public String getCategory(){
        return category;
    } 

    public List<String> getImageUrls(){
        return imageUrls;
    }

    // standard getters

    public String getId(){
        return id;
    }

    public String getBrand(){
        return brand;
    }

    public String getDescription(){
        return description;
    }
    
    public String getSearchName(){
        return searchName;
    }
    
    public int getViewCount(){
        return viewCount;
    }
    
    public Map<String, Object> getSpecs(){
        return specs;
    }

    // setters

    public void setViewCount(int viewCount){
        this.viewCount = viewCount;
    }

}
