package com.group4.piecebypc.ui.activities;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.group4.piecebypc.R;
import com.group4.piecebypc.managers.FireStoreManager;
import com.group4.piecebypc.managers.WishlistManager;
import com.group4.piecebypc.models.Product;
import com.group4.piecebypc.ui.adapters.ImageSliderAdapter;
import com.group4.piecebypc.ui.adapters.RelatedItemsAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DetailsActivity extends AppCompatActivity {
    private FireStoreManager fireStoreManager;
    private TextView nameText;
    private TextView priceText;
    private TextView brandCategoryText;
    private TextView descriptionText;
    private TextView emptyText;
    private ProgressBar imageProgress;
    private ImageButton wishlistButton;
    private ViewPager2 productImageSlider;
    private LinearLayout sliderDotsLayout;
    private RecyclerView relatedRecyclerView;
    private RelatedItemsAdapter relatedAdapter;
    private LinearLayout specsTable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        fireStoreManager = FireStoreManager.getInstance();
        setupViews();
        loadProductDetails();
        setupBottomNavigation();
        NavigationHelper.setupAnimatedBack(this);
        specsTable = findViewById(R.id.specs_table);
    }

    private void setupViews() {
        findViewById(R.id.button_back).setOnClickListener(
                v -> NavigationHelper.closeWithContentAnimation(this)
        );

        nameText = findViewById(R.id.text_product_name);
        priceText = findViewById(R.id.text_product_price);
        brandCategoryText = findViewById(R.id.text_product_brand_category);
        descriptionText = findViewById(R.id.text_product_description);
        emptyText = findViewById(R.id.text_details_empty);
        imageProgress = findViewById(R.id.progress_product_image);
        wishlistButton = findViewById(R.id.button_wishlist);
        productImageSlider =
                findViewById(R.id.view_pager_product_images);

        sliderDotsLayout =
                findViewById(R.id.layout_slider_dots);

        relatedRecyclerView =
                findViewById(R.id.related_items_recycler_view);

        relatedRecyclerView.setLayoutManager(
                new LinearLayoutManager(
                        this,
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        relatedAdapter =
                new RelatedItemsAdapter(
                        new ArrayList<>(),
                        product -> {

                            Intent intent =
                                    new Intent(
                                            DetailsActivity.this,
                                            DetailsActivity.class
                                    );

                            intent.putExtra(
                                    MainActivity.EXTRA_PRODUCT_ID,
                                    product.getId()
                            );

                            NavigationHelper.openWithContentAnimation(DetailsActivity.this, intent);
                        }
                );

        relatedRecyclerView.setAdapter(relatedAdapter);
        relatedRecyclerView.setHasFixedSize(true);

        findViewById(R.id.carousel_prev).setOnClickListener(v -> relatedRecyclerView.smoothScrollBy(-420, 0));
        findViewById(R.id.carousel_next).setOnClickListener(v -> relatedRecyclerView.smoothScrollBy(420, 0));
    }

    // Retrieve product details from Firestore and populate the UI
    private void loadProductDetails() {
        String productId = getIntent().getStringExtra(MainActivity.EXTRA_PRODUCT_ID);
        if (productId == null || productId.trim().isEmpty()) {
            showEmptyState(getString(R.string.no_product_selected));
            return;
        }

        fireStoreManager.getProductById(productId, new FireStoreManager.DataCallback<Product>() {
            @Override
            public void onSuccess(Product product) {
                showProduct(product);
                loadRelatedItems(product);
            }

            @Override
            public void onError(Exception error) {
                showEmptyState(getString(R.string.product_load_failed));
                Toast.makeText(
                        DetailsActivity.this,
                        R.string.product_details_load_failed,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // Populate all product information and interactive UI elements
    private void showProduct(Product product) {
        emptyText.setVisibility(View.GONE);
        nameText.setText(product.getName());
        priceText.setText(getString(R.string.price_format, product.getPrice()));
        brandCategoryText.setText(getString(
                R.string.brand_category_format,
                product.getBrand(),
                product.getCategory()
        ));
        descriptionText.setText(product.getDescription());
        displaySpecsTable(product.getSpecs());

        WishlistManager wishlistManager =
                WishlistManager.getInstance(this);

        updateWishlistButton(product.getId());

        // Toggle product wishlist status and update UI feedback
        wishlistButton.setOnClickListener(v -> {

            if (wishlistManager.contains(product.getId())) {

                wishlistManager.remove(product.getId(), this);

                Toast.makeText(
                        this,
                        R.string.removed_from_wishlist,
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                wishlistManager.add(product.getId(), this);

                Toast.makeText(
                        this,
                        R.string.added_to_wishlist,
                        Toast.LENGTH_SHORT
                ).show();
            }

            updateWishlistButton(product.getId());

            animateWishlistButton();
        });

        if (product.getImageUrls() != null
                && !product.getImageUrls().isEmpty()) {

            imageProgress.setVisibility(View.GONE);

            ImageSliderAdapter adapter =
                    new ImageSliderAdapter(
                            product.getImageUrls()
                    );

            productImageSlider.setAdapter(adapter);

            productImageSlider.post(() ->
                    setupSliderDots(
                            product.getImageUrls().size(),
                            0
                    )
            );

            productImageSlider.registerOnPageChangeCallback(
                    new ViewPager2.OnPageChangeCallback() {

                        @Override
                        public void onPageSelected(int position) {
                            super.onPageSelected(position);

                            setupSliderDots(
                                    product.getImageUrls().size(),
                                    position
                            );
                        }
                    });
        }
    }

    // Create and update image carousel page indicators
    private void setupSliderDots(
            int count,
            int currentPosition) {

        sliderDotsLayout.removeAllViews();

        for (int i = 0; i < count; i++) {

            ImageView dot = new ImageView(this);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            dpToPx(14),
                            dpToPx(14)
                    );

            int dotMargin = dpToPx(5);
            params.setMargins(dotMargin, 0, dotMargin, 0);

            dot.setLayoutParams(params);

            if (i == currentPosition) {

                dot.setImageResource(
                        R.drawable.dot_active
                );

            } else {

                dot.setImageResource(
                        R.drawable.dot_inactive
                );
            }

            sliderDotsLayout.addView(dot);
        }
    }

    private void updateWishlistButton(String productId) {

        boolean isWishlisted = WishlistManager.getInstance(this).contains(productId);

        if (isWishlisted) {

            wishlistButton.setImageResource(
                    R.drawable.ic_heart_outline
            );

        } else {

            wishlistButton.setImageResource(
                    R.drawable.ic_heart_white_outline
            );
        }
    }

    private void showEmptyState(String message) {
        emptyText.setText(message);
        emptyText.setVisibility(View.VISIBLE);
    }

    // Dynamically generate specification rows from product metadata
    private void displaySpecsTable(
            Map<String, Object> specs) {

        specsTable.removeAllViews();

        if (specs == null || specs.isEmpty()) {
            return;
        }

        for (Map.Entry<String, Object> entry
                : specs.entrySet()) {

            LinearLayout row =
                    new LinearLayout(this);

            row.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    )
            );

            row.setOrientation(
                    LinearLayout.HORIZONTAL
            );

            row.setPadding(
                    dpToPx(8),
                    dpToPx(10),
                    dpToPx(8),
                    dpToPx(10)
            );

            TextView label =
                    createSpecCell(
                            formatSpecLabel(entry.getKey()),
                            true
                    );

            label.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    )
            );

            String valueText =
                    String.valueOf(entry.getValue());

            if (isWattageSpec(entry.getKey()) && !valueText.trim().toLowerCase(Locale.ROOT).endsWith("w")) {
                valueText = getString(R.string.wattage_format, valueText);
            }

            TextView value =
                    createSpecCell(
                            valueText,
                            false
                    );

            value.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    )
            );

            value.setTextAlignment(
                    View.TEXT_ALIGNMENT_TEXT_END
            );

            row.addView(label);
            row.addView(value);

            specsTable.addView(row);

            View divider = new View(this);

            LinearLayout.LayoutParams dividerParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dpToPx(1)
                    );

            dividerParams.setMargins(
                    dpToPx(12),
                    0,
                    dpToPx(12),
                    0
            );

            divider.setLayoutParams(dividerParams);

            divider.setBackgroundColor(
                    getColor(R.color.ui_bg)
            );

            specsTable.addView(divider);
        }
    }

    private boolean isWattageSpec(String key) {
        if (key == null) {
            return false;
        }

        String normalizedKey = key.replace("_", "")
                .replace(" ", "")
                .toLowerCase(Locale.ROOT);
        return normalizedKey.equals("wattage")
                || normalizedKey.equals("powerdraw")
                || normalizedKey.equals("maxtdp")
                || normalizedKey.equals("recommendedpsu");
    }

    private TextView createSpecCell(
            String text,
            boolean bold) {

        TextView cell =
                new TextView(this);

        cell.setText(text);

        cell.setTextColor(
                getColor(R.color.text_black)
        );

        cell.setTextSize(
                TypedValue.COMPLEX_UNIT_SP,
                14
        );

        cell.setTypeface(
                null,
                bold
                        ? Typeface.BOLD
                        : Typeface.NORMAL
        );

        return cell;
    }

    private String formatSpecLabel(
            String key) {

        if (key == null
                || key.trim().isEmpty()) {

            return "";
        }

        String spaced =
                key.replace("_", " ");

        return spaced.substring(0, 1)
                .toUpperCase(Locale.getDefault())
                + spaced.substring(1);
    }

    private int dpToPx(int dp) {

        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        );
    }

    private void setupBottomNavigation() {
        NavigationHelper.setup(this, R.id.nav_home);
    }

    // Generate related products based on category and price comparisons
    private void loadRelatedItems(Product currentProduct) {

        fireStoreManager.getAllProducts(
                new FireStoreManager.DataCallback<List<Product>>() {

                    @Override
                    public void onSuccess(List<Product> products) {

                        List<Product> sameCategory =
                                new ArrayList<>();

                        for (Product product : products) {

                            if (product.getId().equals(
                                    currentProduct.getId())) {
                                continue;
                            }

                            if (product.getCategory() != null
                                    && currentProduct.getCategory() != null
                                    && product.getCategory().equalsIgnoreCase(
                                    currentProduct.getCategory())) {

                                sameCategory.add(product);
                            }
                        }

                        if (sameCategory.isEmpty()) {
                            return;
                        }

                        Product closestPrice = null;

                        double smallestDifference =
                                Double.MAX_VALUE;

                        for (Product product : sameCategory) {

                            double difference =
                                    Math.abs(
                                            product.getPrice()
                                                    - currentProduct.getPrice()
                                    );

                            if (difference < smallestDifference) {

                                smallestDifference =
                                        difference;

                                closestPrice = product;
                            }
                        }

                        sameCategory.sort((left, right) ->
                                Double.compare(
                                        left.getPrice(),
                                        right.getPrice()
                                )
                        );

                        Product cheapest = null;
                        Product expensive = null;

                        if (!sameCategory.isEmpty()) {

                            cheapest = sameCategory.get(0);

                            expensive =
                                    sameCategory.get(
                                            sameCategory.size() - 1
                                    );

                            if (cheapest.getId().equals(
                                    currentProduct.getId())
                                    && sameCategory.size() > 1) {

                                cheapest = sameCategory.get(1);
                            }

                            if (expensive.getId().equals(
                                    currentProduct.getId())
                                    && sameCategory.size() > 1) {

                                expensive =
                                        sameCategory.get(
                                                sameCategory.size() - 2
                                        );
                            }
                        }

                        List<Product> relatedProducts =
                                new ArrayList<>();

                        addUniqueProduct(
                                relatedProducts,
                                closestPrice
                        );

                        addUniqueProduct(
                                relatedProducts,
                                cheapest
                        );

                        addUniqueProduct(
                                relatedProducts,
                                expensive
                        );

                        for (Product product : sameCategory) {

                            if (relatedProducts.size() >= 3) {
                                break;
                            }

                            addUniqueProduct(
                                    relatedProducts,
                                    product
                            );
                        }

                        relatedAdapter.updateData(
                                relatedProducts
                        );
                    }

                    @Override
                    public void onError(Exception error) {

                    }
                });
    }

    private void addUniqueProduct(
            List<Product> list,
            Product product) {

        if (product == null) {
            return;
        }

        for (Product existing : list) {

            if (existing.getId().equals(
                    product.getId())) {

                return;
            }
        }

        list.add(product);
    }

    // Animate wishlist icon to provide visual feedback
    private void animateWishlistButton() {

        wishlistButton.animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(120)
                .withEndAction(() ->
                        wishlistButton.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(180)
                                .setInterpolator(
                                        new OvershootInterpolator()
                                )
                );
    }

}
