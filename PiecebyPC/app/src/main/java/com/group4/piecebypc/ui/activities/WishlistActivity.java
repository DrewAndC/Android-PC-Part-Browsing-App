package com.group4.piecebypc.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.group4.piecebypc.R;
import com.group4.piecebypc.managers.FireStoreManager;
import com.group4.piecebypc.managers.WishlistManager;
import com.group4.piecebypc.models.Product;
import com.group4.piecebypc.ui.adapters.WishlistAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class WishlistActivity extends AppCompatActivity {

    private RecyclerView recyclerWishlist;

    private WishlistAdapter adapter;

    private TextView emptyState;

    private final List<Product> wishlistProducts =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    0
            );

            return insets;
        });

        emptyState =
                findViewById(R.id.text_empty_state);

        setupRecyclerView();
        setupBottomNavigation();
        NavigationHelper.setupAnimatedBack(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadWishlist();
    }

    // Configure RecyclerView and connect wishlist adapter
    private void setupRecyclerView() {

        recyclerWishlist =
                findViewById(R.id.recycler_wishlist);

        recyclerWishlist.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new WishlistAdapter(
                wishlistProducts,
                this::openProductDetails,
                this::updateEmptyState
        );

        recyclerWishlist.setAdapter(adapter);
    }

    // Load all saved wishlist products from local storage and Firestore
    private void loadWishlist() {

        wishlistProducts.clear();

        adapter.notifyDataSetChanged();
        showEmptyState();

        Set<String> productIds = WishlistManager.getInstance(this).getProductIds();

        // Display empty state when no wishlist items exist
        if (productIds.isEmpty()) {

            showEmptyState();

            return;
        }

        FireStoreManager fireStoreManager =
                FireStoreManager.getInstance();

        for (String productId : productIds) {

            // Retrieve full product details for each saved wishlist ID
            fireStoreManager.getProductById(
                    productId,

                    new FireStoreManager
                            .DataCallback<Product>() {

                        @Override
                        public void onSuccess(Product product) {

                            if (product == null) {
                                return;
                            }

                            // Add loaded product to wishlist and refresh UI
                            wishlistProducts.add(product);
                            adapter.notifyDataSetChanged();
                            updateEmptyState();
                        }

                        @Override
                        public void onError(Exception error) {

                            if (wishlistProducts.isEmpty()) {

                                showEmptyState();
                            }
                        }
                    }
            );
        }
    }

    private void openProductDetails(Product product) {

        // Open product details screen for the selected wishlist item
        Intent intent =
                new Intent(this, DetailsActivity.class);

        intent.putExtra(
                MainActivity.EXTRA_PRODUCT_ID,
                product.getId()
        );

        NavigationHelper.openWithContentAnimation(this, intent);
    }

    // Show empty wishlist message and hide product list
    private void showEmptyState() {
        emptyState.setVisibility(View.VISIBLE);
        recyclerWishlist.setVisibility(View.GONE);
    }

    // Display wishlist products and hide empty state message
    private void hideEmptyState() {
        emptyState.setVisibility(View.GONE);
        recyclerWishlist.setVisibility(View.VISIBLE);
    }

    // Toggle empty state based on current wishlist contents
    private void updateEmptyState() {
        if (wishlistProducts.isEmpty()) {
            showEmptyState();
        } else {
            hideEmptyState();
        }
    }

    private void setupBottomNavigation() {
        NavigationHelper.setup(this, R.id.nav_wishlist);
    }
}
