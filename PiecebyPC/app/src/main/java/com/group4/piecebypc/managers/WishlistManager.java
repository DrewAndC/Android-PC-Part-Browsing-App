package com.group4.piecebypc.managers;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class WishlistManager {

    private static WishlistManager instance;

    private static final String PREF_NAME = "wishlist_prefs";
    private static final String KEY_WISHLIST = "wishlist_ids";

    private final Set<String> productIds = new HashSet<>();

    private WishlistManager() {
    }

    // Returns the singleton instance and loads saved wishlist data the first time it is created.
    public static synchronized WishlistManager getInstance(Context context) {

        if (instance == null) {

            instance = new WishlistManager();
            instance.load(context);
        }

        return instance;
    }

    // Add a product to the wishlist and persist changes.
    public void add(String productId, Context context) {

        if (productId != null && !productId.trim().isEmpty()) {

            productIds.add(productId);
            save(context);
        }
    }

    // Remove a product from the wishlist and persist changes.
    public void remove(String productId, Context context) {

        productIds.remove(productId);
        save(context);
    }

    // Check whether a product is wishlisted.
    public boolean contains(String productId) {

        return productIds.contains(productId);
    }


    // Return all wishlisted product IDs.
    public Set<String> getProductIds() {

        return Collections.unmodifiableSet(productIds);
    }

    // Save wishlist IDs to SharedPreferences.
    private void save(Context context) {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        prefs.edit()
                .putStringSet(
                        KEY_WISHLIST,
                        new HashSet<>(productIds)
                )
                .apply();
    }


    //Load wishlist IDs from SharedPreferences.
    private void load(Context context) {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        Set<String> savedIds =
                prefs.getStringSet(
                        KEY_WISHLIST,
                        new HashSet<>()
                );

        productIds.clear();
        productIds.addAll(savedIds);
    }
}