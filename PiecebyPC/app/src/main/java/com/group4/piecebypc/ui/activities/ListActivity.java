package com.group4.piecebypc.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.OnBackPressedCallback;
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
import java.util.Locale;
import java.util.Map;

public class ListActivity extends AppCompatActivity {
    private static final String CATEGORY_CPU = "cpu";
    private static final String CATEGORY_GPU = "gpu";
    private static final String CATEGORY_MOTHERBOARD = "motherboard";
    private static final String CATEGORY_PSU = "psu";

    private static final String FILTER_ALL = "all";
    private static final String FILTER_INTEL = "intel";
    private static final String FILTER_AMD = "amd";
    private static final String FILTER_NVIDIA = "nvidia";
    private static final String FILTER_PSU_BUDGET = "psu_budget";
    private static final String FILTER_PSU_MID = "psu_mid";
    private static final String FILTER_PSU_HIGH = "psu_high";

    private FireStoreManager fireStoreManager;
    private ItemAdapter itemAdapter;
    private TextView emptyState;
    private RecyclerView productsRecyclerView;
    private View categoryOptions;
    private View optionOne;
    private View optionTwo;
    private View optionThree;
    private TextView optionOneTitle;
    private TextView optionTwoTitle;
    private TextView optionThreeTitle;
    private TextView optionOneLogo;
    private TextView optionTwoLogo;
    private TextView allProductsButton;
    private String currentCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        fireStoreManager = FireStoreManager.getInstance();
        emptyState = findViewById(R.id.text_empty_state);
        productsRecyclerView = findViewById(R.id.recycler_products);
        categoryOptions = findViewById(R.id.category_options);
        optionOne = findViewById(R.id.button_option_one);
        optionTwo = findViewById(R.id.button_option_two);
        optionThree = findViewById(R.id.button_option_three);
        optionOneTitle = findViewById(R.id.text_option_one_title);
        optionTwoTitle = findViewById(R.id.text_option_two_title);
        optionThreeTitle = findViewById(R.id.text_option_three_title);
        optionOneLogo = findViewById(R.id.text_option_one_logo);
        optionTwoLogo = findViewById(R.id.text_option_two_logo);
        allProductsButton = findViewById(R.id.button_all_products);

        setupRecyclerView();
        setupBackButton();
        setupSystemBack();
        setupBottomNavigation();
        showInitialCategoryContent();
    }

    private void setupRecyclerView() {
        itemAdapter = new ItemAdapter(new ArrayList<>(), this::openProductDetails);
        productsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        productsRecyclerView.setAdapter(itemAdapter);
    }

    private void setupBackButton() {
        findViewById(R.id.button_back).setOnClickListener(v -> handleBackNavigation());
    }

    private void setupSystemBack() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackNavigation();
            }
        });
    }

    private void handleBackNavigation() {
        if (hasOptionScreen() && categoryOptions.getVisibility() != View.VISIBLE) {
            showCategoryOptionsWithAnimation();
            return;
        }

        NavigationHelper.closeWithContentAnimation(this);
    }

    private void setupBottomNavigation() {
        NavigationHelper.setup(this, R.id.nav_home);
    }

    private void showInitialCategoryContent() {
        currentCategory = getIntent().getStringExtra(MainActivity.EXTRA_CATEGORY);
        if (currentCategory == null || currentCategory.trim().isEmpty()) {
            currentCategory = CATEGORY_CPU;
        }

        if (hasOptionScreen()) {
            showCategoryOptions();
        } else {
            loadCategoryProducts(FILTER_ALL);
        }
    }

    private void showCategoryOptions() {
        configureCategoryOptions();
        categoryOptions.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);
        productsRecyclerView.setVisibility(View.GONE);
    }

    private void showCategoryOptionsWithAnimation() {
        View currentContent = productsRecyclerView.getVisibility() == View.VISIBLE
                ? productsRecyclerView
                : emptyState;
        configureCategoryOptions();
        switchContent(currentContent, categoryOptions, false);
    }

    private void configureCategoryOptions() {
        TextView title = findViewById(R.id.text_category_title);
        optionThree.setVisibility(View.GONE);
        optionOneLogo.setVisibility(View.VISIBLE);
        optionTwoLogo.setVisibility(View.VISIBLE);
        setOptionHeight(optionOne, 192);
        setOptionHeight(optionTwo, 192);
        setOptionTextSize(20);

        switch (normalizeCategory(currentCategory)) {
            case CATEGORY_GPU:
                title.setText(R.string.browse_gpus);
                optionOneTitle.setText(R.string.browse_nvidia_gpus);
                optionOneLogo.setText(R.string.nvidia_logo_text);
                optionOneLogo.setTextColor(0xFF76B900);
                optionTwoTitle.setText(R.string.browse_amd_gpus);
                optionTwoLogo.setText(R.string.amd_logo_text);
                optionTwoLogo.setTextColor(getColor(R.color.amd_brand_red));
                allProductsButton.setText(R.string.shop_all_gpus);
                optionOne.setOnClickListener(v -> loadCategoryProducts(FILTER_NVIDIA));
                optionTwo.setOnClickListener(v -> loadCategoryProducts(FILTER_AMD));
                break;
            case CATEGORY_MOTHERBOARD:
                title.setText(R.string.browse_motherboards);
                optionOneTitle.setText(R.string.browse_intel_motherboards);
                optionOneLogo.setText(R.string.intel_logo_text);
                optionOneLogo.setTextColor(0xFF0071C5);
                optionTwoTitle.setText(R.string.browse_amd_motherboards);
                optionTwoLogo.setText(R.string.amd_logo_text);
                optionTwoLogo.setTextColor(getColor(R.color.amd_brand_red));
                allProductsButton.setText(R.string.shop_all_motherboards);
                setOptionTextSize(18);
                optionOne.setOnClickListener(v -> loadCategoryProducts(FILTER_INTEL));
                optionTwo.setOnClickListener(v -> loadCategoryProducts(FILTER_AMD));
                break;
            case CATEGORY_PSU:
                title.setText(R.string.browse_psus);
                optionOneTitle.setText(R.string.browse_budget_psus);
                optionTwoTitle.setText(R.string.browse_mid_range_psus);
                optionThreeTitle.setText(R.string.browse_high_end_psus);
                allProductsButton.setText(R.string.shop_all_psus);
                optionOneLogo.setVisibility(View.GONE);
                optionTwoLogo.setVisibility(View.GONE);
                optionThree.setVisibility(View.VISIBLE);
                setOptionHeight(optionOne, 96);
                setOptionHeight(optionTwo, 96);
                setOptionHeight(optionThree, 96);
                setOptionTextSize(18);
                optionOne.setOnClickListener(v -> loadCategoryProducts(FILTER_PSU_BUDGET));
                optionTwo.setOnClickListener(v -> loadCategoryProducts(FILTER_PSU_MID));
                optionThree.setOnClickListener(v -> loadCategoryProducts(FILTER_PSU_HIGH));
                break;
            case CATEGORY_CPU:
            default:
                title.setText(R.string.browse_cpus);
                optionOneTitle.setText(R.string.browse_intel_cpus);
                optionOneLogo.setText(R.string.intel_logo_text);
                optionOneLogo.setTextColor(0xFF0071C5);
                optionTwoTitle.setText(R.string.browse_amd_cpus);
                optionTwoLogo.setText(R.string.amd_logo_text);
                optionTwoLogo.setTextColor(getColor(R.color.amd_brand_red));
                allProductsButton.setText(R.string.shop_all_cpus);
                optionOne.setOnClickListener(v -> loadCategoryProducts(FILTER_INTEL));
                optionTwo.setOnClickListener(v -> loadCategoryProducts(FILTER_AMD));
                break;
        }

        allProductsButton.setOnClickListener(v -> loadCategoryProducts(FILTER_ALL));
    }

    private void loadCategoryProducts(String filter) {
        fireStoreManager.getProductsByCategory(currentCategory, new FireStoreManager.DataCallback<>() {
            @Override
            public void onSuccess(List<Product> products) {
                List<Product> displayProducts = filterProducts(products, filter);
                itemAdapter.updateData(displayProducts);
                boolean isEmpty = displayProducts.isEmpty();
                showProductResults(filter, isEmpty);
            }

            @Override
            public void onError(Exception error) {
                emptyState.setText(R.string.no_products_found);
                showProductResults(filter, true);
                Toast.makeText(ListActivity.this, R.string.products_load_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showProductResults(String filter, boolean isEmpty) {
        TextView title = findViewById(R.id.text_category_title);
        title.setText(getFilteredTitle(filter));

        View targetContent = isEmpty ? emptyState : productsRecyclerView;
        View hiddenContent = isEmpty ? productsRecyclerView : emptyState;
        hiddenContent.setVisibility(View.GONE);

        if (categoryOptions.getVisibility() == View.VISIBLE) {
            switchContent(categoryOptions, targetContent, true);
        } else {
            targetContent.setVisibility(View.VISIBLE);
        }
    }

    private void switchContent(View outgoing, View incoming, boolean movingForward) {
        NavigationHelper.switchContent(outgoing, incoming, movingForward);
    }

    private List<Product> filterProducts(List<Product> products, String filter) {
        if (FILTER_ALL.equals(filter)) {
            return products;
        }

        List<Product> filteredProducts = new ArrayList<>();
        for (Product product : products) {
            if (matchesFilter(product, filter)) {
                filteredProducts.add(product);
            }
        }
        return filteredProducts;
    }

    private boolean matchesFilter(Product product, String filter) {
        switch (filter) {
            case FILTER_INTEL:
                return isMotherboardCategory()
                        ? productContains(product, "intel", "lga", "z790", "z890", "b760", "b860", "h610", "h670", "h770")
                        : productContains(product, "intel");
            case FILTER_AMD:
                return isMotherboardCategory()
                        ? productContains(product, "amd", "am4", "am5", "b550", "b650", "x570", "x670", "x870", "a520", "a620")
                        : productContains(product, "amd", "radeon");
            case FILTER_NVIDIA:
                return productContains(product, "nvidia", "geforce", "rtx", "gtx");
            case FILTER_PSU_BUDGET:
                return getWattage(product) > 0 && getWattage(product) <= 550;
            case FILTER_PSU_MID:
                return getWattage(product) >= 600 && getWattage(product) <= 700;
            case FILTER_PSU_HIGH:
                return getWattage(product) >= 800;
            default:
                return true;
        }
    }

    private boolean productContains(Product product, String... words) {
        String haystack = getProductSearchText(product);
        for (String word : words) {
            if (haystack.contains(word.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private String getProductSearchText(Product product) {
        StringBuilder builder = new StringBuilder();
        appendSearchText(builder, product.getName());
        appendSearchText(builder, product.getSearchName());
        appendSearchText(builder, product.getBrand());
        appendSearchText(builder, product.getCategory());

        Map<String, Object> specs = product.getSpecs();
        if (specs != null) {
            for (Object value : specs.values()) {
                appendSearchText(builder, String.valueOf(value));
            }
        }

        return builder.toString().toLowerCase(Locale.ROOT);
    }

    private void appendSearchText(StringBuilder builder, String value) {
        if (value != null) {
            builder.append(' ').append(value);
        }
    }

    private int getWattage(Product product) {
        Object value = product.getSpecs() == null ? null : product.getSpecs().get("wattage");
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value == null) {
            return 0;
        }

        String digits = String.valueOf(value).replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(digits);
    }

    private void openProductDetails(Product product) {
        fireStoreManager.incrementViewCount(product.getId());

        Intent intent = new Intent(this, DetailsActivity.class);
        intent.putExtra(MainActivity.EXTRA_PRODUCT_ID, product.getId());
        NavigationHelper.openWithContentAnimation(this, intent);
    }

    private String getCategoryTitle(String category) {
        switch (normalizeCategory(category)) {
            case CATEGORY_CPU:
                return getString(R.string.cpus);
            case CATEGORY_GPU:
                return getString(R.string.graphic_cards);
            case CATEGORY_MOTHERBOARD:
                return getString(R.string.motherboards);
            case CATEGORY_PSU:
                return getString(R.string.power_supplies);
            default:
                return category;
        }
    }

    private String getFilteredTitle(String filter) {
        switch (filter) {
            case FILTER_INTEL:
                return getString(isMotherboardCategory()
                        ? R.string.intel_motherboards
                        : R.string.intel_cpus);
            case FILTER_AMD:
                if (isMotherboardCategory()) {
                    return getString(R.string.amd_motherboards);
                }
                return getString(isGpuCategory() ? R.string.amd_gpus : R.string.amd_cpus);
            case FILTER_NVIDIA:
                return getString(R.string.nvidia_gpus);
            case FILTER_PSU_BUDGET:
                return getString(R.string.budget_psus);
            case FILTER_PSU_MID:
                return getString(R.string.mid_range_psus);
            case FILTER_PSU_HIGH:
                return getString(R.string.high_end_psus);
            default:
                return getCategoryTitle(currentCategory);
        }
    }

    private boolean hasOptionScreen() {
        String category = normalizeCategory(currentCategory);
        return CATEGORY_CPU.equals(category)
                || CATEGORY_GPU.equals(category)
                || CATEGORY_MOTHERBOARD.equals(category)
                || CATEGORY_PSU.equals(category);
    }

    private boolean isGpuCategory() {
        return CATEGORY_GPU.equals(normalizeCategory(currentCategory));
    }

    private boolean isMotherboardCategory() {
        return CATEGORY_MOTHERBOARD.equals(normalizeCategory(currentCategory));
    }

    private String normalizeCategory(String category) {
        return category == null ? "" : category.trim().toLowerCase(Locale.ROOT);
    }

    private void setOptionHeight(View view, int heightDp) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        params.height = dpToPx(heightDp);
        view.setLayoutParams(params);
    }

    private void setOptionTextSize(int textSizeSp) {
        optionOneTitle.setTextSize(textSizeSp);
        optionTwoTitle.setTextSize(textSizeSp);
        optionThreeTitle.setTextSize(textSizeSp);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
