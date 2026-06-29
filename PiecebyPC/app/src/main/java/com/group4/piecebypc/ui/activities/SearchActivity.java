package com.group4.piecebypc.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.group4.piecebypc.R;
import com.group4.piecebypc.managers.FireStoreManager;
import com.group4.piecebypc.models.Product;
import com.group4.piecebypc.ui.adapters.ItemAdapter;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {
    public static final String EXTRA_REQUIRED_CATEGORY = "REQUIRED_CATEGORY";
    private static final long SEARCH_DELAY_MS = 350;

    private FireStoreManager fireStoreManager;
    private ItemAdapter itemAdapter;
    private RecyclerView searchResults;
    private TextView emptyState;
    private EditText searchQuery;
    private Handler searchHandler;
    private Runnable pendingSearch;
    private String compareSlot;
    private String productAId;
    private String productBId;
    private String requiredCategory;

    // compatibility mode fields - which slot we're filling and what's already picked
    private String compatSlot;
    private String compatCpuId;
    private String compatGpuId;
    private String compatPsuId;
    private String compatMoboId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        fireStoreManager = FireStoreManager.getInstance();
        searchHandler = new Handler(Looper.getMainLooper());
        readCompareExtras();
        readCompatExtras();
        setupViews();
        setupSearchInput();
        setupBottomNavigation();
    }

    // read extras sent by compare activity when it opens search to fill a slot
    private void readCompareExtras() {
        compareSlot = getIntent().getStringExtra(CompareActivity.EXTRA_COMPARE_SLOT);
        productAId = getIntent().getStringExtra(CompareActivity.EXTRA_PRODUCT_A_ID);
        productBId = getIntent().getStringExtra(CompareActivity.EXTRA_PRODUCT_B_ID);
        requiredCategory = getIntent().getStringExtra(EXTRA_REQUIRED_CATEGORY);
    }

    // read extras sent by compatibility activity when it opens search to fill a slot
    private void readCompatExtras() {
        compatSlot = getIntent().getStringExtra(CompatibilityActivity.EXTRA_COMPAT_SLOT);
        compatCpuId = getIntent().getStringExtra(CompatibilityActivity.EXTRA_CPU_ID);
        compatGpuId = getIntent().getStringExtra(CompatibilityActivity.EXTRA_GPU_ID);
        compatPsuId = getIntent().getStringExtra(CompatibilityActivity.EXTRA_PSU_ID);
        compatMoboId = getIntent().getStringExtra(CompatibilityActivity.EXTRA_MOBO_ID);
    }

    private void setupViews() {
        // back button closes activity and goes back
        findViewById(R.id.button_back).setOnClickListener(
                v -> NavigationHelper.closeWithContentAnimation(this)
        );

        emptyState = findViewById(R.id.text_empty_state);
        emptyState.setText(R.string.start_typing_search);

        // setup results list with vertical layout
        searchResults = findViewById(R.id.recycler_search_results);
        itemAdapter = new ItemAdapter(new ArrayList<>(), this::openProductDetails);
        searchResults.setLayoutManager(new LinearLayoutManager(this));
        searchResults.setAdapter(itemAdapter);
    }

    private void setupSearchInput() {
        searchQuery = findViewById(R.id.edit_search_query);

        // fires every time the text changes as user types
        searchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // schedule delayed search so every key input doesn't search while typing
                scheduleSearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // listens for android keyboard's search button, if button pressed, run search
        searchQuery.setOnEditorActionListener((TextView view, int actionId, KeyEvent event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearchFromInput();
                return true;
            }
            return false;
        });

        // pressing on screen search button in app's ui also runs search
        findViewById(R.id.button_search).setOnClickListener(v -> runSearchFromInput());
        setupBottomNavigation();
        NavigationHelper.setupAnimatedBack(this);
    }



    // waits 350ms after user stops typing before searching so database isn't overloaded
    private void scheduleSearch(String query) {
        // if user still typing, cancel previous search
        if (pendingSearch != null) {
            searchHandler.removeCallbacks(pendingSearch);
        }

        // if nothing typed, then empty string otherwise strip spaces from front and back of query
        String typedText;
        if (query == null) {
            typedText = "";
        } else {
            typedText = query.trim();
        }

        // if text is just spaces or null, wipe results, show "start typing" message
        if (typedText.isEmpty()) {
            itemAdapter.updateData(new ArrayList<>());
            showEmptyState(getString(R.string.start_typing_search));
            return;
        }

        // schedule search to run after 350ms so database isn't overloaded
        pendingSearch = () -> searchProducts(typedText);
        searchHandler.postDelayed(pendingSearch, SEARCH_DELAY_MS);
    }

    // runs search immediately when user hits enter/search
    private void runSearchFromInput() {
        if (pendingSearch != null) {
            searchHandler.removeCallbacks(pendingSearch);
        }

        String typedText = searchQuery.getText().toString().trim();

        // if box is empty, show prompt and don't search
        if (typedText.isEmpty()) {
            itemAdapter.updateData(new ArrayList<>());
            showEmptyState(getString(R.string.please_type_search));
            return;
        }
        searchProducts(typedText);
    }

    // asks Firestore manager to search, results come back in callback once ready
    private void searchProducts(String query) {
        fireStoreManager.searchProducts(query, new FireStoreManager.DataCallback<>() {
            @Override
            public void onSuccess(List<Product> products) {
                // filter by slot if in compat mode, then by required category if in compare mode
                products = filterByCategory(products, compatSlot);
                products = filterByCategory(products, requiredCategory);

                itemAdapter.updateData(products);
                if (products.isEmpty()) {
                    showEmptyState(getString(R.string.search_no_matches, query));
                } else {
                    hideEmptyState();
                }
            }

            @Override
            public void onError(Exception error) {
                // wipe results and show error message if Firestore call failed
                itemAdapter.updateData(new ArrayList<>());
                showEmptyState(getString(R.string.search_connection_error));
                Toast.makeText(SearchActivity.this, R.string.search_connection_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // filter results down to a specific category
    private List<Product> filterByCategory(List<Product> products, String category) {
        // no filter needed, return everything as is
        if (category == null || category.trim().isEmpty()) {
            return products;
        }

        List<Product> matches = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (p.getCategory() != null && p.getCategory().equalsIgnoreCase(category)) {
                matches.add(p);
            }
        }
        return matches;
    }

    // show empty state text and hide results list
    private void showEmptyState(String message) {
        emptyState.setText(message);
        emptyState.setVisibility(View.VISIBLE);
        searchResults.setVisibility(View.GONE);
    }

    // hide empty state text and show results list
    private void hideEmptyState() {
        emptyState.setVisibility(View.GONE);
        searchResults.setVisibility(View.VISIBLE);
    }

    // called when user taps a product, destination depends on which mode we're in
    private void openProductDetails(Product product) {
        // compare mode: send picked product back to CompareActivity
        if (compareSlot != null) {
            Intent intent = new Intent(this, CompareActivity.class);
            intent.putExtra(CompareActivity.EXTRA_COMPARE_SLOT, compareSlot);
            intent.putExtra(CompareActivity.EXTRA_PRODUCT_A_ID, productAId);
            intent.putExtra(CompareActivity.EXTRA_PRODUCT_B_ID, productBId);
            intent.putExtra(CompareActivity.EXTRA_SELECTED_PRODUCT_ID, product.getId());
            NavigationHelper.openWithContentAnimation(this, intent);
            return;
        }

        // compatibility mode: send product back to CompatibilityActivity
        if (compatSlot != null) {
            Intent intent = new Intent(this, CompatibilityActivity.class);
            intent.putExtra(CompatibilityActivity.EXTRA_COMPAT_SLOT, compatSlot);
            intent.putExtra(CompatibilityActivity.EXTRA_SELECTED_PRODUCT_ID, product.getId());
            intent.putExtra(CompatibilityActivity.EXTRA_CPU_ID, compatCpuId);
            intent.putExtra(CompatibilityActivity.EXTRA_GPU_ID, compatGpuId);
            intent.putExtra(CompatibilityActivity.EXTRA_PSU_ID, compatPsuId);
            intent.putExtra(CompatibilityActivity.EXTRA_MOBO_ID, compatMoboId);
            NavigationHelper.openWithContentAnimation(this, intent);
            return;
        }

        // normal mode: just open the product's detail page
        fireStoreManager.incrementViewCount(product.getId());
        Intent intent = new Intent(this, DetailsActivity.class);
        intent.putExtra(MainActivity.EXTRA_PRODUCT_ID, product.getId());
        NavigationHelper.openWithContentAnimation(this, intent);
    }

    // bottom nav bar
    private void setupBottomNavigation() {
        NavigationHelper.setup(this, R.id.nav_search);
    }
}
