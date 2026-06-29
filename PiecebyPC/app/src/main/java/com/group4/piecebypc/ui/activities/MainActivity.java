package com.group4.piecebypc.ui.activities;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.group4.piecebypc.R;
import com.group4.piecebypc.managers.FireStoreManager;
import com.group4.piecebypc.models.Category;
import com.group4.piecebypc.models.Product;
import com.group4.piecebypc.ui.adapters.CategoryAdapter;
import com.group4.piecebypc.ui.adapters.TopPicksAdapter;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    // these keys are used to send the selected category or product to the next screen
    public static final String EXTRA_CATEGORY = "EXTRA_CATEGORY";
    public static final String EXTRA_PRODUCT_ID = "EXTRA_PRODUCT_ID";

    private FireStoreManager fireStoreManager;
    private TopPicksAdapter topPicksAdapter;
    private RecyclerView topPicksRecyclerView;
    private CategoryAdapter categoryAdapter;
    private boolean hasCompletedInitialLoad;

    // starts the home page connects its lists and loads the first data from firestore
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(ContextCompat.getColor(this, R.color.ui_bg)));
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        fireStoreManager = FireStoreManager.getInstance();
        setupTopPicksRecyclerView();
        setupCategoryRecyclerView();
        setupBottomNavigation();
        loadTopPicks();
        loadCategories();
    }

    // reloads top picks when the user returns because viewing a product can change its ranking
    @Override
    protected void onResume() {
        super.onResume();
        // onresume runs when the page first opens and whenever the user comes back
        // the first run is skipped here because top picks was already loaded in oncreate
        if (!hasCompletedInitialLoad) {
            hasCompletedInitialLoad = true;
            return;
        }

        loadTopPicks();
    }

    // creates the horizontal top picks list and connects the left and right scroll buttons
    private void setupTopPicksRecyclerView() {
        topPicksRecyclerView = findViewById(R.id.top_picks_recycler_view);
        // the adapter sends the clicked product back here so this activity can open its details
        topPicksAdapter = new TopPicksAdapter(new ArrayList<>(), this::openProductDetails);

        topPicksRecyclerView.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        topPicksRecyclerView.setAdapter(topPicksAdapter);

        findViewById(R.id.carousel_prev).setOnClickListener(v -> topPicksRecyclerView.smoothScrollBy(-420, 0));
        findViewById(R.id.carousel_next).setOnClickListener(v -> topPicksRecyclerView.smoothScrollBy(420, 0));
    }

    // asks firestore for the three most viewed products and gives them to the adapter
    private void loadTopPicks() {
        // firestore loads in the background so the cards are updated when the products come back
        fireStoreManager.getTopPicks(3, new FireStoreManager.DataCallback<List<Product>>() {
            // redraws the top picks cards using the products returned from firestore
            @Override
            public void onSuccess(List<Product> products) {
                topPicksAdapter.updateData(products);
            }

            // tells the user when firestore could not load the top picks
            @Override
            public void onError(Exception error) {
                Toast.makeText(MainActivity.this, R.string.top_picks_load_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // creates the two column category grid and opens the category that gets clicked
    private void setupCategoryRecyclerView() {
        RecyclerView categoryRecyclerView = findViewById(R.id.category_grid);
        categoryAdapter = new CategoryAdapter(
                new ArrayList<>(),
                category -> openCategory(category.getId())
        );
        categoryRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        categoryRecyclerView.setAdapter(categoryAdapter);
        categoryRecyclerView.setNestedScrollingEnabled(false);
    }

    // loads the available categories from the product data and updates the category grid
    private void loadCategories() {
        fireStoreManager.getCategories(new FireStoreManager.DataCallback<List<Category>>() {
            // redraws the category cards after firestore has built the category list
            @Override
            public void onSuccess(List<Category> categories) {
                categoryAdapter.updateData(categories);
            }

            // shows a short error message if the categories could not be loaded
            @Override
            public void onError(Exception error) {
                Toast.makeText(
                        MainActivity.this,
                        R.string.categories_load_failed,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // connects the bottom navigation and marks home as the active page
    private void setupBottomNavigation() {
        NavigationHelper.setup(this, R.id.nav_home);
    }

    // opens the shared list page and tells it which category the user chose
    private void openCategory(String category) {
        Intent intent = new Intent(this, ListActivity.class);
        intent.putExtra(EXTRA_CATEGORY, category);
        NavigationHelper.openWithContentAnimation(this, intent);
    }

    // records the product view then opens the full details page for that product
    private void openProductDetails(Product product) {
        // add one view before opening details because top picks is ordered by the view count
        fireStoreManager.incrementViewCount(product.getId());

        Intent intent = new Intent(this, DetailsActivity.class);
        intent.putExtra(EXTRA_PRODUCT_ID, product.getId());
        NavigationHelper.openWithContentAnimation(this, intent);
    }
}
