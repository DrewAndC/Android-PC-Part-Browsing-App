package com.group4.piecebypc.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.group4.piecebypc.R;
import com.group4.piecebypc.managers.FireStoreManager;
import com.group4.piecebypc.models.Product;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CompareActivity extends AppCompatActivity {
    // these keys keep track of which compare box the searched product should go into
    public static final String EXTRA_COMPARE_SLOT = "EXTRA_COMPARE_SLOT";
    public static final String EXTRA_PRODUCT_A_ID = "EXTRA_PRODUCT_A_ID";
    public static final String EXTRA_PRODUCT_B_ID = "EXTRA_PRODUCT_B_ID";
    public static final String EXTRA_SELECTED_PRODUCT_ID = "EXTRA_SELECTED_PRODUCT_ID";

    private FireStoreManager fireStoreManager;
    private String productAId;
    private String productBId;
    private String recentlySelectedSlot;
    private Product productA;
    private Product productB;
    private View emptyPlaceholders;
    private View compareImagesRow;
    private LinearLayout comparisonTable;

    // starts the compare page connects both slots and restores any products passed back from search
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compare);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        fireStoreManager = FireStoreManager.getInstance();
        emptyPlaceholders = findViewById(R.id.compare_empty_placeholders);
        compareImagesRow = findViewById(R.id.compare_images_row);
        comparisonTable = findViewById(R.id.comparison_table);
        readSelectedProducts();
        setupCompareButtons();
        setupBottomNavigation();
        NavigationHelper.setupAnimatedBack(this);
        updateCompareUiState();
        loadSelectedProducts();
    }

    // reads the saved ids and puts the newest searched product into slot a or slot b
    private void readSelectedProducts() {
        // gets both saved product ids so choosing a new item does not remove the other compare item
        productAId = getIntent().getStringExtra(EXTRA_PRODUCT_A_ID);
        productBId = getIntent().getStringExtra(EXTRA_PRODUCT_B_ID);

        String selectedProductId = getIntent().getStringExtra(EXTRA_SELECTED_PRODUCT_ID);
        String selectedSlot = getIntent().getStringExtra(EXTRA_COMPARE_SLOT);
        recentlySelectedSlot = selectedSlot;
        if (selectedProductId == null || selectedSlot == null) {
            return;
        }

        if ("B".equals(selectedSlot)) {
            productBId = selectedProductId;
        } else {
            productAId = selectedProductId;
        }
    }

    // makes the empty boxes product cards and remove buttons respond to taps
    private void setupCompareButtons() {
        findViewById(R.id.placeholder_select_a).setOnClickListener(v -> openProductSearch("A"));
        findViewById(R.id.placeholder_select_b).setOnClickListener(v -> openProductSearch("B"));
        findViewById(R.id.slot_placeholder_a).setOnClickListener(v -> openProductSearch("A"));
        findViewById(R.id.slot_placeholder_b).setOnClickListener(v -> openProductSearch("B"));
        findViewById(R.id.product_card_a).setOnClickListener(v -> openProductSearch("A"));
        findViewById(R.id.product_card_b).setOnClickListener(v -> openProductSearch("B"));
        findViewById(R.id.button_remove_product_a).setOnClickListener(v -> removeProductSlot("A"));
        findViewById(R.id.button_remove_product_b).setOnClickListener(v -> removeProductSlot("B"));
    }

    // connects the bottom navigation and marks compare as the active page
    private void setupBottomNavigation() {
        NavigationHelper.setup(this, R.id.nav_compare);
    }

    // opens search while passing both current ids and the slot that needs a product
    private void openProductSearch(String slot) {
        Intent intent = new Intent(this, SearchActivity.class);
        intent.putExtra(EXTRA_COMPARE_SLOT, slot);
        intent.putExtra(EXTRA_PRODUCT_A_ID, productAId);
        intent.putExtra(EXTRA_PRODUCT_B_ID, productBId);
        String requiredCategory = getRequiredCategoryForSlot(slot);
        // if one box is filled the search page is limited to the same type for the second box
        if (requiredCategory != null) {
            intent.putExtra(SearchActivity.EXTRA_REQUIRED_CATEGORY, requiredCategory);
        }
        NavigationHelper.openWithContentAnimation(this, intent);
    }

    // returns the category that the empty slot must match or no restriction for the first item
    private String getRequiredCategoryForSlot(String slot) {
        if ("A".equals(slot) && productB != null) {
            return productB.getCategory();
        }
        if ("B".equals(slot) && productA != null) {
            return productA.getCategory();
        }
        return null;
    }

    // starts loading whichever compare slots already contain a product id
    private void loadSelectedProducts() {
        if (productAId != null && !productAId.trim().isEmpty()) {
            loadProductIntoSlot(productAId, "A");
        }
        if (productBId != null && !productBId.trim().isEmpty()) {
            loadProductIntoSlot(productBId, "B");
        }
    }

    // loads one full product then displays it in the requested compare slot
    private void loadProductIntoSlot(String productId, String slot) {
        // only the product id is passed between screens so the full current product is loaded here
        fireStoreManager.getProductById(productId, new FireStoreManager.DataCallback<>() {
            // saves the returned product checks its type then refreshes the cards and table
            @Override
            public void onSuccess(Product product) {
                if ("A".equals(slot)) {
                    productA = product;
                } else {
                    productB = product;
                }

                if (rejectDifferentProductType(slot)) {
                    return;
                }

                showProduct(slot, product);
                updateCompareUiState();
                updateComparisonTable();
            }

            // shows an error if the selected product no longer loads from firestore
            @Override
            public void onError(Exception error) {
                Toast.makeText(
                        CompareActivity.this,
                        R.string.selected_product_load_failed,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // fills a product card with its name price and first available image
    private void showProduct(String slot, Product product) {
        boolean isSlotA = "A".equals(slot);
        TextView nameText = findViewById(isSlotA ? R.id.text_product_name_a : R.id.text_product_name_b);
        TextView priceText = findViewById(isSlotA ? R.id.text_product_price_a : R.id.text_product_price_b);
        ImageView imageView = findViewById(isSlotA ? R.id.image_product_a : R.id.image_product_b);
        View slotPlaceholder = findViewById(isSlotA ? R.id.slot_placeholder_a : R.id.slot_placeholder_b);
        View productCard = findViewById(isSlotA ? R.id.product_card_a : R.id.product_card_b);
        View removeButton = findViewById(isSlotA ? R.id.button_remove_product_a : R.id.button_remove_product_b);

        nameText.setText(product.getName());
        priceText.setText(formatPrice(product.getPrice()));
        slotPlaceholder.setVisibility(View.GONE);
        productCard.setVisibility(View.VISIBLE);
        removeButton.setVisibility(View.VISIBLE);

        Glide.with(this)
                .load(getFirstImageUrl(product.getImageUrls()))
                .placeholder(android.R.drawable.ic_menu_camera)
                .error(android.R.drawable.ic_menu_camera)
                .centerCrop()
                .into(imageView);
    }

    // rejects a second product when its category does not match the first product
    private boolean rejectDifferentProductType(String loadedSlot) {
        if (productA == null || productB == null || sameCategory(productA, productB)) {
            return false;
        }

        // removes the latest choice if it does not match the category of the item already selected
        String slotToClear = recentlySelectedSlot == null ? loadedSlot : recentlySelectedSlot;
        clearProductSlot(slotToClear);
        Toast.makeText(this, R.string.compare_same_type_only, Toast.LENGTH_LONG).show();
        updateComparisonTable();
        return true;
    }

    // clears the selected slot and removes the comparison table if both items are no longer filled
    private void removeProductSlot(String slot) {
        clearProductSlot(slot);
        updateComparisonTable();
    }

    // checks both category names without being affected by uppercase or lowercase text
    private boolean sameCategory(Product first, Product second) {
        return first.getCategory() != null
                && second.getCategory() != null
                && first.getCategory().equalsIgnoreCase(second.getCategory());
    }

    // removes the slot data resets its views and clears the old glide image request
    private void clearProductSlot(String slot) {
        boolean isSlotA = "A".equals(slot);
        if (isSlotA) {
            productAId = null;
            productA = null;
        } else {
            productBId = null;
            productB = null;
        }

        TextView nameText = findViewById(isSlotA ? R.id.text_product_name_a : R.id.text_product_name_b);
        TextView priceText = findViewById(isSlotA ? R.id.text_product_price_a : R.id.text_product_price_b);
        ImageView imageView = findViewById(isSlotA ? R.id.image_product_a : R.id.image_product_b);
        View slotPlaceholder = findViewById(isSlotA ? R.id.slot_placeholder_a : R.id.slot_placeholder_b);
        View productCard = findViewById(isSlotA ? R.id.product_card_a : R.id.product_card_b);
        View removeButton = findViewById(isSlotA ? R.id.button_remove_product_a : R.id.button_remove_product_b);

        slotPlaceholder.setVisibility(View.VISIBLE);
        nameText.setVisibility(View.GONE);
        priceText.setVisibility(View.GONE);
        productCard.setVisibility(View.GONE);
        removeButton.setVisibility(View.GONE);
        Glide.with(this).clear(imageView);
        updateCompareUiState();
    }

    // rebuilds the table header basic product details and every available specification row
    private void updateComparisonTable() {
        // clears the old table and only rebuilds it when both products are ready
        comparisonTable.removeAllViews();
        comparisonTable.setVisibility(View.GONE);

        if (productA == null || productB == null) {
            return;
        }

        comparisonTable.setVisibility(View.VISIBLE);

        addComparisonRow(getString(R.string.spec), productA.getName(), productB.getName(), true);
        addComparisonRow(getString(R.string.brand), productA.getBrand(), productB.getBrand(), false);
        addComparisonRow(getString(R.string.category), productA.getCategory(), productB.getCategory(), false);
        addComparisonRow(
                getString(R.string.price),
                formatPrice(productA.getPrice()),
                formatPrice(productB.getPrice()),
                false
        );

        Set<String> specKeys = new LinkedHashSet<>();
        // combines the spec names from both products so a value is not missed if only one has it
        if (productA.getSpecs() != null) {
            specKeys.addAll(productA.getSpecs().keySet());
        }
        if (productB.getSpecs() != null) {
            specKeys.addAll(productB.getSpecs().keySet());
        }

        for (String key : specKeys) {
            addComparisonRow(
                    formatSpecLabel(key),
                    getSpecValue(productA.getSpecs(), key),
                    getSpecValue(productB.getSpecs(), key),
                    false
            );
        }
    }

    // creates one horizontal table row containing the spec name and both product values
    private void addComparisonRow(String label, String leftValue, String rightValue, boolean isHeader) {
        LinearLayout row = new LinearLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
        row.setBackgroundColor(getColor(isHeader ? R.color.category_bg_dark_blue : R.color.top_pick_bg_grey));

        TextView labelCell = createComparisonCell(label, true, isHeader);
        labelCell.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(92), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView leftCell = createComparisonCell(emptyFallback(leftValue), false, isHeader);
        leftCell.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView rightCell = createComparisonCell(emptyFallback(rightValue), false, isHeader);
        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        rightParams.setMarginStart(dpToPx(8));
        rightCell.setLayoutParams(rightParams);

        row.addView(labelCell);
        row.addView(leftCell);
        row.addView(rightCell);
        comparisonTable.addView(row);

        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(1)
        ));
        divider.setBackgroundColor(getColor(R.color.ui_bg));
        comparisonTable.addView(divider);
    }

    // creates and styles one text cell differently for headers labels and normal values
    private TextView createComparisonCell(String text, boolean isLabel, boolean isHeader) {
        TextView cell = new TextView(this);
        cell.setText(text);
        cell.setTextColor(getColor(isHeader ? R.color.text_white : R.color.text_black));
        cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, isHeader ? 12 : 11);
        cell.setTypeface(null, (isLabel || isHeader) ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        cell.setLineSpacing(0, 1.05f);
        return cell;
    }

    // gets a spec value and adds a watt unit to fields that represent power
    private String getSpecValue(Map<String, Object> specs, String key) {
        if (specs == null || !specs.containsKey(key) || specs.get(key) == null) {
            return getString(R.string.not_available);
        }

        String value = String.valueOf(specs.get(key));
        if (isWattageSpec(key) && !value.trim().toLowerCase(Locale.ROOT).endsWith("w")) {
            return getString(R.string.wattage_format, value);
        }
        return value;
    }

    // checks whether a firebase spec key represents watts even when its spelling format changes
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

    // changes firebase keys such as powerDraw into readable labels such as Power Draw
    private String formatSpecLabel(String key) {
        if (key == null || key.trim().isEmpty()) {
            return getString(R.string.spec);
        }

        String spaced = key.trim().replace("_", " ");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < spaced.length(); i++) {
            char current = spaced.charAt(i);
            if (i > 0 && Character.isUpperCase(current) && Character.isLowerCase(spaced.charAt(i - 1))) {
                builder.append(' ');
            }
            builder.append(current);
        }
        return builder.substring(0, 1).toUpperCase(Locale.getDefault())
                + builder.substring(1);
    }

    // changes which compare layout is visible based on how many products are selected
    private void updateCompareUiState() {
        // switches between the empty boxes one selected item or two side by side items and the table
        boolean hasProductA = productA != null;
        boolean hasProductB = productB != null;
        boolean hasBothProducts = hasProductA && hasProductB;
        boolean hasAnySelection = hasProductA || hasProductB || hasText(productAId) || hasText(productBId);

        emptyPlaceholders.setVisibility(hasAnySelection ? View.GONE : View.VISIBLE);
        compareImagesRow.setVisibility(hasAnySelection ? View.VISIBLE : View.GONE);
        comparisonTable.setVisibility(hasBothProducts ? View.VISIBLE : View.GONE);

        updateSlotLayout(hasBothProducts);
        updateSlotPlaceholder("A", hasProductA);
        updateSlotPlaceholder("B", hasProductB);
        syncProductCardHeights(hasBothProducts);
    }

    // stacks slots vertically for one product or places them beside each other for two products
    private void updateSlotLayout(boolean hasBothProducts) {
        LinearLayout row = findViewById(R.id.compare_images_row);
        row.setOrientation(hasBothProducts ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);

        View slotA = findViewById(R.id.compare_slot_a);
        View slotB = findViewById(R.id.compare_slot_b);

        LinearLayout.LayoutParams paramsA = new LinearLayout.LayoutParams(
                hasBothProducts ? 0 : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                hasBothProducts ? 1 : 0
        );
        paramsA.setMarginEnd(hasBothProducts ? dpToPx(8) : 0);
        paramsA.bottomMargin = hasBothProducts ? 0 : dpToPx(18);
        slotA.setLayoutParams(paramsA);

        LinearLayout.LayoutParams paramsB = new LinearLayout.LayoutParams(
                hasBothProducts ? 0 : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                hasBothProducts ? 1 : 0
        );
        paramsB.setMarginStart(hasBothProducts ? dpToPx(8) : 0);
        slotB.setLayoutParams(paramsB);
    }

    // shows either the dashed selection box or the filled product card for one slot
    private void updateSlotPlaceholder(String slot, boolean hasProduct) {
        boolean isSlotA = "A".equals(slot);
        findViewById(isSlotA ? R.id.slot_placeholder_a : R.id.slot_placeholder_b)
                .setVisibility(hasProduct ? View.GONE : View.VISIBLE);
        findViewById(isSlotA ? R.id.product_card_a : R.id.product_card_b)
                .setVisibility(hasProduct ? View.VISIBLE : View.GONE);
        findViewById(isSlotA ? R.id.button_remove_product_a : R.id.button_remove_product_b)
                .setVisibility(hasProduct ? View.VISIBLE : View.GONE);
    }

    // measures both filled cards and sets them to the height of the larger card
    private void syncProductCardHeights(boolean hasBothProducts) {
        View cardA = findViewById(R.id.product_card_a);
        View cardB = findViewById(R.id.product_card_b);

        setViewHeight(cardA, ViewGroup.LayoutParams.WRAP_CONTENT);
        setViewHeight(cardB, ViewGroup.LayoutParams.WRAP_CONTENT);

        if (!hasBothProducts) {
            return;
        }

        // waits for android to measure long product names before making both cards the same height
        compareImagesRow.post(() -> compareImagesRow.post(() -> {
            int matchingHeight = Math.max(cardA.getHeight(), cardB.getHeight());
            if (matchingHeight <= 0) {
                return;
            }

            setViewHeight(cardA, matchingHeight);
            setViewHeight(cardB, matchingHeight);
        }));
    }

    // changes a view height while keeping its other layout settings
    private void setViewHeight(View view, int height) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params.height == height) {
            return;
        }

        params.height = height;
        view.setLayoutParams(params);
    }

    // returns the first image url that is not null blank or only spaces
    private String getFirstImageUrl(List<String> imageUrls) {
        if (imageUrls == null) {
            return null;
        }
        for (String imageUrl : imageUrls) {
            if (hasText(imageUrl)) {
                return imageUrl.trim();
            }
        }
        return null;
    }

    // checks that a string contains actual text before it is used
    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // formats a product price using the shared two decimal currency string
    private String formatPrice(double price) {
        return getString(R.string.price_format, price);
    }

    // replaces missing table text with the not available message
    private String emptyFallback(String value) {
        return value == null || value.trim().isEmpty()
                ? getString(R.string.not_available)
                : value;
    }

    // converts density independent pixels into the real pixels needed for java layouts
    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        );
    }

}
