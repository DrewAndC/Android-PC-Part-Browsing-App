package com.group4.piecebypc.managers;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.group4.piecebypc.models.CPU;
import com.group4.piecebypc.models.Category;
import com.group4.piecebypc.models.GPU;
import com.group4.piecebypc.models.Motherboard;
import com.group4.piecebypc.models.PSU;
import com.group4.piecebypc.models.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class FireStoreManager {
    // only one manager is made so every activity uses the same firestore access point
    private static FireStoreManager instance;
    private final FirebaseFirestore db;

    // the callback gives the result back after firestore finishes without freezing the screen
    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(Exception error);
    }

    // creates the firestore database connection when the manager is first made
    private FireStoreManager() {
        db = FirebaseFirestore.getInstance();
    }

    // returns the existing manager or creates it the first time it is requested
    public static synchronized FireStoreManager getInstance() {
        if (instance == null) {
            instance = new FireStoreManager();
        }
        return instance;
    }

    // finds the unique categories that currently exist in the products collection
    public void getCategories(DataCallback<List<Category>> callback) {
        // reads each product category and removes duplicates before sending the home categories back
        db.collection("products")
                .get()
                .addOnSuccessListener(snapshot -> {
                    Map<String, Category> categoriesById = new LinkedHashMap<>();
                    for (DocumentSnapshot doc : snapshot) {
                        String categoryId = normalizeCategoryId(getString(doc, "category", ""));
                        if (!categoryId.isEmpty() && !categoriesById.containsKey(categoryId)) {
                            categoriesById.put(categoryId, new Category(
                                    categoryId,
                                    getDisplayCategoryName(categoryId),
                                    getCategoryIconName(categoryId),
                                    getCategoryDisplayOrder(categoryId)
                            ));
                        }
                    }
                    List<Category> categories = new ArrayList<>(categoriesById.values());
                    categories.sort((left, right) -> Integer.compare(left.getDisplayOrder(), right.getDisplayOrder()));
                    callback.onSuccess(categories);
                })
                .addOnFailureListener(callback::onError);
    }

    // loads every product whose firebase category matches the selected category name
    public void getProductsByCategory(String category, DataCallback<List<Product>> callback) {
        List<String> categoryValues = getCategoryQueryValues(category);
        if (categoryValues.isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        db.collection("products")
                .whereIn("category", categoryValues)
                .get()
                .addOnSuccessListener(snapshot -> callback.onSuccess(toProducts(snapshot.getDocuments())))
                .addOnFailureListener(callback::onError);
    }

    // searches several product fields and returns every product containing the typed query
    public void searchProducts(String rawQuery, DataCallback<List<Product>> callback) {
        // loads the products first then checks the name brand search name and category for the query
        // this is needed because firestore cannot easily do this type of contains search
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        db.collection("products")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Product> matches = new ArrayList<>();
                    for (Product product : toProducts(snapshot.getDocuments())) {
                        if (matchesSearch(product, query)) {
                            matches.add(product);
                        }
                    }
                    callback.onSuccess(matches);
                })
                .addOnFailureListener(callback::onError);
    }

    // returns a limited list of products ordered from the highest view count to the lowest
    public void getTopPicks(int limit, DataCallback<List<Product>> callback) {
        // sorts every product by view count then returns only the amount requested for top picks
        db.collection("products")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Product> products = toProducts(snapshot.getDocuments());
                    products.sort((left, right) -> Integer.compare(right.getViewCount(), left.getViewCount()));
                    callback.onSuccess(products.subList(0, Math.min(limit, products.size())));
                })
                .addOnFailureListener(callback::onError);
    }

    // loads one product document using its firebase document id
    public void getProductById(String productId, DataCallback<Product> callback) {
        db.collection("products")
                .document(productId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        callback.onSuccess(toProduct(doc));
                    } else {
                        callback.onError(new IllegalArgumentException("Product not found: " + productId));
                    }
                })
                .addOnFailureListener(callback::onError);
    }

    // loads and converts the full products collection without applying a category filter
    public void getAllProducts(
            DataCallback<List<Product>> callback) {

        db.collection("products")
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<Product> products =
                            toProducts(
                                    snapshot.getDocuments()
                            );

                    callback.onSuccess(products);
                })
                .addOnFailureListener(
                        callback::onError
                );
    }

    // adds one to the stored view count without downloading and rewriting the whole product
    public void incrementViewCount(String productId) {
        db.collection("products").document(productId)
                .update("viewCount", com.google.firebase.firestore.FieldValue.increment(1));
    }

    // converts a list of firestore documents into product objects used by the adapters
    private List<Product> toProducts(List<DocumentSnapshot> documents) {
        List<Product> products = new ArrayList<>();
        for (DocumentSnapshot doc : documents) {
            products.add(toProduct(doc));
        }
        return products;
    }

    @SuppressWarnings("unchecked")
    private Product toProduct(DocumentSnapshot doc) {
        // turns one firestore document into the right java object such as cpu gpu motherboard or psu
        // this lets the rest of the app use the methods from each product type
        String category = normalizeCategoryId(getString(doc, "category", ""));
        String id = doc.getId();
        String name = getString(doc, "name", "Unknown");
        double price = getDouble(doc, "price", 0.0);
        String brand = getString(doc, "brand", "");
        String description = getString(doc, "description", "");
        String searchName = getString(doc, "searchName", name.toLowerCase(Locale.ROOT));
        List<String> imageUrls = (List<String>) doc.get("imageUrls");
        int viewCount = getLong(doc, "viewCount", 0).intValue();
        Map<String, Object> specs = (Map<String, Object>) doc.get("specs");

        // adds compatibility values into specs so the model can find all technical values in one map
        Map<String, Object> compat = (Map<String, Object>) doc.get("compatibility");
        if (compat != null) {
            specs.putAll(compat);
        }

        if (imageUrls == null) {
            imageUrls = new ArrayList<>();
        }
        if (specs == null) {
            specs = new java.util.HashMap<>();
        }

        switch (category) {
            case "cpu":
                return new CPU(id, name, price, brand, description, category, searchName, imageUrls, viewCount, specs);
            case "gpu":
                return new GPU(id, name, price, brand, description, category, searchName, imageUrls, viewCount, specs);
            case "motherboard":
                return new Motherboard(id, name, price, brand, description, category, searchName, imageUrls, viewCount, specs);
            case "psu":
                return new PSU(id, name, price, brand, description, category, searchName, imageUrls, viewCount, specs);
            default:
                return new Product(id, name, price, brand, description, getDisplayCategoryName(category), searchName, imageUrls, viewCount, specs);
        }
    }

    // checks whether the search query appears in any searchable part of the product
    private boolean matchesSearch(Product product, String query) {
        return containsIgnoreCase(product.getName(), query)
                || containsIgnoreCase(product.getSearchName(), query)
                || containsIgnoreCase(product.getBrand(), query)
                || containsIgnoreCase(product.getCategory(), query);
    }

    // performs a lowercase contains check and handle missing text
    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private List<String> getCategoryQueryValues(String category) {
        // builds a list of possible category spellings so older firebase values still load correctly
        String categoryId = normalizeCategoryId(category);
        Set<String> values = new LinkedHashSet<>();
        addCategoryQueryValue(values, category);
        addCategoryQueryValue(values, categoryId);

        String displayCategoryName = getDisplayCategoryName(categoryId);
        addCategoryQueryValue(values, displayCategoryName);

        switch (categoryId) {
            case "cpu":
                addCategoryQueryValue(values, "CPUs");
                break;
            case "gpu":
                addCategoryQueryValue(values, "Graphic Cards");
                addCategoryQueryValue(values, "Graphics Cards");
                break;
            case "motherboard":
                addCategoryQueryValue(values, "Motherboards");
                break;
            case "psu":
                addCategoryQueryValue(values, "Power Supplies");
                break;
            default:
                break;
        }

        return new ArrayList<>(values);
    }

    // adds a category spelling only when it contains useful text and avoids duplicates
    private void addCategoryQueryValue(Set<String> values, String value) {
        if (value != null && !value.trim().isEmpty()) {
            values.add(value.trim());
        }
    }

    // changes category text into the lowercase id format used by the app
    private String normalizeCategoryId(String category) {
        if (category == null) {
            return "";
        }
        return category.trim().toLowerCase(Locale.ROOT).replace(" ", "_");
    }

    // converts a category id into the short name shown to the user
    private String getDisplayCategoryName(String categoryId) {
        switch (normalizeCategoryId(categoryId)) {
            case "cpu":
                return "CPU";
            case "gpu":
                return "GPU";
            case "psu":
                return "PSU";
            case "motherboard":
                return "Motherboard";
            default:
                return categoryId == null || categoryId.isEmpty() ? "Unknown" : categoryId;
        }
    }

    // chooses the drawable resource name used for each category card
    private String getCategoryIconName(String categoryId) {
        switch (normalizeCategoryId(categoryId)) {
            case "cpu":
                return "icon_cpu";
            case "gpu":
                return "icon_gpu";
            case "psu":
                return "icon_psu";
            case "motherboard":
                return "icon_mobo";
            default:
                return "";
        }
    }

    // gives each category a number so the home grid always appears in the intended order
    private int getCategoryDisplayOrder(String categoryId) {
        switch (normalizeCategoryId(categoryId)) {
            case "cpu":
                return 1;
            case "gpu":
                return 3;
            case "motherboard":
                return 2;
            case "psu":
                return 4;
            default:
                return 99;
        }
    }

    // reads a string field and uses the fallback when firebase has no value
    private String getString(DocumentSnapshot doc, String field, String fallback) {
        String value = doc.getString(field);
        return value == null ? fallback : value;
    }

    // reads a decimal field and uses the fallback when firebase has no value
    private Double getDouble(DocumentSnapshot doc, String field, double fallback) {
        Double value = doc.getDouble(field);
        return value == null ? fallback : value;
    }

    // reads a whole number field and uses the fallback when firebase has no value
    private Long getLong(DocumentSnapshot doc, String field, long fallback) {
        Long value = doc.getLong(field);
        return value == null ? fallback : value;
    }
}
