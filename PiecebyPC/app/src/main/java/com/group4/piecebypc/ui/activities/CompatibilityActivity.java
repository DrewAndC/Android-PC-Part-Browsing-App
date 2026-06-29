package com.group4.piecebypc.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.res.ColorStateList;

import com.group4.piecebypc.R;
import com.group4.piecebypc.managers.CompatibilityChecker;
import com.group4.piecebypc.managers.FireStoreManager;
import com.group4.piecebypc.models.CPU;
import com.group4.piecebypc.models.GPU;
import com.group4.piecebypc.models.Motherboard;
import com.group4.piecebypc.models.PSU;
import com.group4.piecebypc.models.Product;

public class CompatibilityActivity extends AppCompatActivity {

    public static final String SLOT_CPU = "CPU";
    public static final String SLOT_GPU = "GPU";
    public static final String SLOT_PSU = "PSU";
    public static final String SLOT_MOTHERBOARD = "Motherboard";

    // keys for passing data between activities through intents
    public static final String EXTRA_COMPAT_SLOT = "COMPAT_SLOT";
    public static final String EXTRA_SELECTED_PRODUCT_ID = "COMPAT_SELECTED_PRODUCT_ID";
    public static final String EXTRA_CPU_ID = "COMPAT_CPU_ID";
    public static final String EXTRA_GPU_ID = "COMPAT_GPU_ID";
    public static final String EXTRA_PSU_ID = "COMPAT_PSU_ID";
    public static final String EXTRA_MOBO_ID = "COMPAT_MOBO_ID";

    private FireStoreManager fireStoreManager;
    private CompatibilityChecker checker;

    // the product IDs for each slot - come in via intent extras
    private String cpuId;
    private String gpuId;
    private String psuId;
    private String moboId;

    // the actual product objects once fetched from Firestore
    private CPU selectedCpu;
    private GPU selectedGpu;
    private PSU selectedPsu;
    private Motherboard selectedMobo;

    // keeps items there when tabs switched
    private static CPU cachedCpu = null;
    private static GPU cachedGpu = null;
    private static PSU cachedPsu = null;
    private static Motherboard cachedMobo = null;

    private static String cachedCpuId = null;
    private static String cachedGpuId = null;
    private static String cachedPsuId = null;
    private static String cachedMoboId = null;

    // ui references - one text view per slot, one button
    private TextView cpuSlotText;
    private TextView gpuSlotText;
    private TextView psuSlotText;
    private TextView moboSlotText;

    // row views - we need references so we can colour them
    private View rowCpu;
    private View rowPsu;
    private View rowMobo;
    private View rowGpu;

    // result section views
    private View resultsContainer;
    private TextView dotSocket;
    private TextView textSocketDetail;
    private TextView dotPower;
    private TextView textPowerDetail;
    private View rowSocketCheck;
    private View rowPowerCheck;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compatibility);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        fireStoreManager = FireStoreManager.getInstance();
        checker = new CompatibilityChecker();

        readSelectedIds();
        setupViews();
        setupBottomNavigation();
        NavigationHelper.setupAnimatedBack(this);
        loadSelectedProducts();
    }

    // reads the intent to figure out which products have been selected so far
    private void readSelectedIds() {
        // grab whatever was saved from a previous visit
        cpuId = getIntent().getStringExtra(EXTRA_CPU_ID);
        if (cpuId == null) cpuId = cachedCpuId;

        gpuId = getIntent().getStringExtra(EXTRA_GPU_ID);
        if (gpuId == null) gpuId = cachedGpuId;

        psuId = getIntent().getStringExtra(EXTRA_PSU_ID);
        if (psuId == null) psuId = cachedPsuId;

        moboId = getIntent().getStringExtra(EXTRA_MOBO_ID);
        if (moboId == null) moboId = cachedMoboId;

        // check if SearchActivity is coming back with a newly chosen product
        String newProductId = getIntent().getStringExtra(EXTRA_SELECTED_PRODUCT_ID);
        String slot = getIntent().getStringExtra(EXTRA_COMPAT_SLOT);

        // if both are present, assign the new product to the right slot
        if (newProductId != null && slot != null) {
            switch (slot) {
                case SLOT_CPU:
                    cpuId = newProductId;
                    break;
                case SLOT_GPU:
                    gpuId = newProductId;
                    break;
                case SLOT_PSU:
                    psuId = newProductId;
                    break;
                case SLOT_MOTHERBOARD:
                    moboId = newProductId;
                    break;
            }
        }

        cachedCpuId = cpuId;
        cachedGpuId = gpuId;
        cachedPsuId = psuId;
        cachedMoboId = moboId;
    }

    private void setupViews() {
        // grab the text view inside each row
        cpuSlotText = findViewById(R.id.text_cpu_slot);
        gpuSlotText = findViewById(R.id.text_gpu_slot);
        psuSlotText = findViewById(R.id.text_psu_slot);
        moboSlotText = findViewById(R.id.text_mobo_slot);

        // grab the row views so we can tint them later
        rowCpu = findViewById(R.id.row_cpu);
        rowPsu = findViewById(R.id.row_psu);
        rowMobo = findViewById(R.id.row_mobo);
        rowGpu = findViewById(R.id.row_gpu);

        // grab the result section views
        resultsContainer = findViewById(R.id.results_container);
        dotSocket = findViewById(R.id.dot_socket);
        textSocketDetail = findViewById(R.id.text_socket_detail);
        dotPower = findViewById(R.id.dot_power);
        textPowerDetail = findViewById(R.id.text_power_detail);
        rowSocketCheck = findViewById(R.id.row_socket_check);
        rowPowerCheck = findViewById(R.id.row_power_check);

        // tapping each row opens SearchActivity for that slot
        // we're clicking the whole row (the LinearLayout), not a separate button.

        setRowClickListener(R.id.row_cpu, SLOT_CPU);
        setRowClickListener(R.id.row_gpu, SLOT_GPU);
        setRowClickListener(R.id.row_psu, SLOT_PSU);
        setRowClickListener(R.id.row_mobo, SLOT_MOTHERBOARD);

        findViewById(R.id.btn_clear_all).setOnClickListener(v -> clearAllSelections());
    }

    // helper method for setting row click listener
    private void setRowClickListener(int viewId, String slotName) {
        findViewById(viewId).setOnClickListener(v -> openSearchForSlot(slotName));
    }

    // clears all the stored data for parts and resets to placeholder text
    private void clearAllSelections() {
        cpuId = null; gpuId = null; psuId = null; moboId = null;
        selectedCpu = null; selectedGpu = null; selectedPsu = null; selectedMobo = null;
        cachedCpuId = null; cachedGpuId = null; cachedPsuId = null; cachedMoboId = null;
        cachedCpu = null; cachedGpu = null; cachedPsu = null; cachedMobo = null;

        cpuSlotText.setText(R.string.choose_cpu);
        gpuSlotText.setText(R.string.choose_gpu);
        psuSlotText.setText(R.string.choose_psu);
        moboSlotText.setText(R.string.choose_motherboard);

        updateCompatibilityDisplay();
    }

    // sends the user to SearchActivity, telling it which slot they're filling
    private void openSearchForSlot(String slot) {
        Intent intent = new Intent(this, SearchActivity.class);

        // tell SearchActivity we're in compatibility mode and which slot
        intent.putExtra(EXTRA_COMPAT_SLOT, slot);

        // pass along all 4 current IDs so nothing gets lost when we come back
        intent.putExtra(EXTRA_CPU_ID, cpuId);
        intent.putExtra(EXTRA_GPU_ID, gpuId);
        intent.putExtra(EXTRA_PSU_ID, psuId);
        intent.putExtra(EXTRA_MOBO_ID, moboId);

        NavigationHelper.openWithContentAnimation(this, intent);
    }

    private void loadSelectedProducts() {
        loadSlot(SLOT_CPU, cpuId);
        loadSlot(SLOT_GPU, gpuId);
        loadSlot(SLOT_PSU, psuId);
        loadSlot(SLOT_MOTHERBOARD, moboId);
    }

    private void loadSlot(String slot, String id) {
        // if nothing has been selected, return, as there is nothing to load
        if (id == null) return;

        // check if we have a saved copy of this product in memory
        Product cached = getCachedForSlot(slot);

        // if we do have a cached copy, and it matches the id, use that and not Firestore
        if (cached != null && cached.getId().equals(id)) {
            assignProduct(slot, cached);
            updateCompatibilityDisplay();
        }
        // if no saved copy, use Firestore to fetch product using id
        else {
            fireStoreManager.getProductById(id, new FireStoreManager.DataCallback<>() {
                // if item found, save and update screen
                @Override
                public void onSuccess(Product product) {
                    assignProduct(slot, product);
                    updateCompatibilityDisplay();
                }

                // if item not found, show popup error message to user
                @Override
                public void onError(Exception error) {
                    Toast.makeText(CompatibilityActivity.this, getErrorStringForSlot(slot), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // lookup cached product
    private Product getCachedForSlot(String slot) {
        switch (slot) {
            case SLOT_CPU:
                return cachedCpu;
            case SLOT_GPU:
                return cachedGpu;
            case SLOT_PSU:
                return cachedPsu;
            case SLOT_MOTHERBOARD:
                return cachedMobo;
        }
        return null;
    }

    // save product and update ui
    private void assignProduct(String slot, Product product) {
        if (slot.equals(SLOT_CPU) && product instanceof CPU) {
            selectedCpu = (CPU) product;
            cachedCpu = selectedCpu;
            cpuSlotText.setText(product.getName());
        } else if (slot.equals(SLOT_GPU) && product instanceof GPU) {
            selectedGpu = (GPU) product;
            cachedGpu = selectedGpu;
            gpuSlotText.setText(product.getName());
        } else if (slot.equals(SLOT_PSU) && product instanceof PSU) {
            selectedPsu = (PSU) product;
            cachedPsu = selectedPsu;
            psuSlotText.setText(product.getName());
        } else if (slot.equals(SLOT_MOTHERBOARD) && product instanceof Motherboard) {
            selectedMobo = (Motherboard) product;
            cachedMobo = selectedMobo;
            moboSlotText.setText(product.getName());
        }
    }

    // if Firestore fails, display an error message
    private int getErrorStringForSlot(String slot) {
        switch (slot) {
            case SLOT_CPU:
                return R.string.cpu_load_failed;
            case SLOT_GPU:
                return R.string.gpu_load_failed;
            case SLOT_PSU:
                return R.string.psu_load_failed;
            case SLOT_MOTHERBOARD:
                return R.string.motherboard_load_failed;
        }
        return R.string.generic_load_failed; // fallback
    }

    // helper to set a row's background colour based on pass/fail
    private void setRowColor(View row, boolean pass) {
        int color;
        if (pass) {
            color = ContextCompat.getColor(this, R.color.compat_pass_row);
        } else {
            color = ContextCompat.getColor(this, R.color.compat_fail_row);
        }
        row.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    // checks and updates colours and text on screen
    private void updateCompatibilityDisplay() {
        boolean showResults = false;

        // if a cpu and motherboard are selected, show results
        if (selectedCpu != null && selectedMobo != null) showResults = true;

        // if a cpu, gpu and psu are selected, show results
        if (selectedCpu != null && selectedGpu != null && selectedPsu != null) showResults = true;

        // run socket check first so we can pass the result into power check
        boolean socketOk = updateSocketCheck();
        updatePowerCheck(socketOk);

        // if we have results, show them
        if (showResults) {
            resultsContainer.setVisibility(View.VISIBLE);
        } else {
            resultsContainer.setVisibility(View.GONE);
        }
    }

    // handles the socket check row - returns result so power check can use it
    private boolean updateSocketCheck() {
        if (selectedCpu == null || selectedMobo == null) {
            // not enough parts selected, hide the mobo/cpu results row and reset everything
            rowSocketCheck.setVisibility(View.GONE);
            dotSocket.setTextColor(ContextCompat.getColor(this, R.color.compat_neutral));
            textSocketDetail.setText("");
            rowMobo.setBackgroundTintList(null);
            return false;
        }

        rowSocketCheck.setVisibility(View.VISIBLE);

        // check if cpu is compatible with motherboard
        boolean socketOk = checker.isCpuCompatibleWithMotherboard(selectedCpu, selectedMobo);
        String detail = getString(R.string.socket_comparison_format, selectedCpu.getSocket(), selectedMobo.getSocket());

        // set dot colour and detail text
        int dotColor;
        if (socketOk) {
            dotColor = ContextCompat.getColor(this, R.color.compat_pass_dot);
        } else {
            dotColor = ContextCompat.getColor(this, R.color.compat_fail_dot);
        }
        dotSocket.setTextColor(dotColor);
        textSocketDetail.setText(detail);

        // motherboard row always reflects socket result
        setRowColor(rowMobo, socketOk);

        // cpu only goes red here - green is handled by power check
        if (!socketOk) {
            setRowColor(rowCpu, false);
        }

        return socketOk;
    }

    // handles the power check row - takes socketOk so cpu row colour can account for both checks
    private void updatePowerCheck(boolean socketOk) {
        if (selectedCpu == null || selectedGpu == null || selectedPsu == null) {
            // not enough parts selected, hide the row and reset everything
            rowPowerCheck.setVisibility(View.GONE);
            dotPower.setTextColor(ContextCompat.getColor(this, R.color.compat_neutral));
            textPowerDetail.setText("");
            rowGpu.setBackgroundTintList(null);
            rowPsu.setBackgroundTintList(null);

            // if power check can't run, cpu colour is solely from socket check
            if (selectedCpu != null && selectedMobo != null) {
                setRowColor(rowCpu, socketOk);
            } else {
                rowCpu.setBackgroundTintList(null);
            }
            return;
        }

        rowPowerCheck.setVisibility(View.VISIBLE);

        // check psu wattage vs total power draw
        boolean powerOk = checker.isPowerSupplyEnough(selectedCpu, selectedGpu, selectedPsu);
        String detail = getString(R.string.power_comparison_format, checker.getRequiredWattage(selectedCpu, selectedGpu), selectedPsu.getWattage());

        // set dot colour and detail text
        int dotColor;
        if (powerOk) {
            dotColor = ContextCompat.getColor(this, R.color.compat_pass_dot);
        } else {
            dotColor = ContextCompat.getColor(this, R.color.compat_fail_dot);
        }
        dotPower.setTextColor(dotColor);
        textPowerDetail.setText(detail);

        // gpu and psu rows always reflect power result
        setRowColor(rowGpu, powerOk);
        setRowColor(rowPsu, powerOk);

        // cpu goes green only if both checks pass (or socket check isn't running yet)
        boolean socketOkOrNotChecked = selectedMobo == null || socketOk;
        if (powerOk && socketOkOrNotChecked) {
            setRowColor(rowCpu, true);
        } else if (!powerOk) {
            setRowColor(rowCpu, false);
        }
    }

    // nav bar
    private void setupBottomNavigation() {
        NavigationHelper.setup(this, R.id.nav_compatibility);
    }
}
