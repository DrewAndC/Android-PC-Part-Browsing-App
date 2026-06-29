package com.group4.piecebypc.ui.activities;

import android.content.Intent;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.group4.piecebypc.R;

public final class NavigationHelper {
    private static final String EXTRA_ANIMATE_CONTENT = "NAV_ANIMATE_CONTENT";
    private static final String EXTRA_ANIMATION_DIRECTION = "NAV_ANIMATION_DIRECTION";
    private static final int DIRECTION_FROM_LEFT = -1;
    private static final int DIRECTION_FROM_RIGHT = 1;
    private static final long CONTENT_ANIMATION_DURATION_MS = 200;
    private static final AccelerateDecelerateInterpolator CONTENT_INTERPOLATOR =
            new AccelerateDecelerateInterpolator();

    private NavigationHelper() {
        // Utility class.
    }

    public static void setup(AppCompatActivity activity, int selectedItemId) {
        activity.getWindow().setNavigationBarColor(ContextCompat.getColor(activity, R.color.bottom_nav_bg));
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(activity.getWindow(), activity.getWindow().getDecorView());
        controller.setAppearanceLightNavigationBars(false);

        BottomNavigationView bottomNav = activity.findViewById(R.id.bottom_nav);
        bottomNav.setSelectedItemId(selectedItemId);
        animateContentIfRequested(activity, bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == selectedItemId && isActivityForTab(activity, itemId)) {
                return true;
            }

            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(activity, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                openTab(activity, intent, selectedItemId, itemId);
                return false;
            }

            if (itemId == R.id.nav_wishlist) {
                openTab(
                        activity,
                        new Intent(activity, WishlistActivity.class),
                        selectedItemId,
                        itemId
                );
                return false;
            }

            if (itemId == R.id.nav_compare) {
                openTab(
                        activity,
                        new Intent(activity, CompareActivity.class),
                        selectedItemId,
                        itemId
                );
                return false;
            }

            if (itemId == R.id.nav_compatibility) {
                openTab(
                        activity,
                        new Intent(activity, CompatibilityActivity.class),
                        selectedItemId,
                        itemId
                );
                return false;
            }

            if (itemId == R.id.nav_search) {
                openTab(
                        activity,
                        new Intent(activity, SearchActivity.class),
                        selectedItemId,
                        itemId
                );
                return false;
            }

            return false;
        });
    }

    private static boolean isActivityForTab(AppCompatActivity activity, int itemId) {
        if (itemId == R.id.nav_home) {
            return activity instanceof MainActivity;
        }
        if (itemId == R.id.nav_wishlist) {
            return activity instanceof WishlistActivity;
        }
        if (itemId == R.id.nav_compare) {
            return activity instanceof CompareActivity;
        }
        if (itemId == R.id.nav_compatibility) {
            return activity instanceof CompatibilityActivity;
        }
        if (itemId == R.id.nav_search) {
            return activity instanceof SearchActivity;
        }
        return false;
    }

    public static void openWithContentAnimation(AppCompatActivity activity, Intent intent) {
        openWithContentAnimation(activity, intent, DIRECTION_FROM_RIGHT);
    }

    public static void closeWithContentAnimation(AppCompatActivity activity) {
        BottomNavigationView bottomNav = activity.findViewById(R.id.bottom_nav);
        View rootView = activity.findViewById(R.id.main);
        if (!(rootView instanceof ViewGroup)) {
            activity.finish();
            return;
        }

        ViewGroup root = (ViewGroup) rootView;
        float endOffset = root.getWidth();
        boolean finishActionAdded = false;

        for (int index = 0; index < root.getChildCount(); index++) {
            View child = root.getChildAt(index);
            if (child == bottomNav) {
                continue;
            }

            if (!finishActionAdded) {
                child.animate()
                        .translationX(endOffset)
                        .setDuration(CONTENT_ANIMATION_DURATION_MS)
                        .setInterpolator(CONTENT_INTERPOLATOR)
                        .withEndAction(activity::finish)
                        .start();
                finishActionAdded = true;
            } else {
                child.animate()
                        .translationX(endOffset)
                        .setDuration(CONTENT_ANIMATION_DURATION_MS)
                        .setInterpolator(CONTENT_INTERPOLATOR)
                        .start();
            }
        }

        if (!finishActionAdded) {
            activity.finish();
        }
    }

    public static void setupAnimatedBack(AppCompatActivity activity) {
        activity.getOnBackPressedDispatcher().addCallback(
                activity,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        closeWithContentAnimation(activity);
                    }
                }
        );
    }

    public static void switchContent(View outgoing, View incoming, boolean movingForward) {
        View root = outgoing.getRootView().findViewById(R.id.main);
        float width = root.getWidth();
        float outgoingOffset = movingForward ? -width : width;
        float incomingOffset = movingForward ? width : -width;

        incoming.setTranslationX(incomingOffset);
        incoming.setVisibility(View.VISIBLE);

        outgoing.animate()
                .translationX(outgoingOffset)
                .setDuration(CONTENT_ANIMATION_DURATION_MS)
                .setInterpolator(CONTENT_INTERPOLATOR)
                .withEndAction(() -> {
                    outgoing.setVisibility(View.GONE);
                    outgoing.setTranslationX(0f);
                })
                .start();

        incoming.animate()
                .translationX(0f)
                .setDuration(CONTENT_ANIMATION_DURATION_MS)
                .setInterpolator(CONTENT_INTERPOLATOR)
                .start();
    }

    private static void openTab(
            AppCompatActivity activity,
            Intent intent,
            int currentItemId,
            int destinationItemId
    ) {
        int direction = getTabPosition(destinationItemId) > getTabPosition(currentItemId)
                ? DIRECTION_FROM_RIGHT
                : DIRECTION_FROM_LEFT;
        openWithContentAnimation(activity, intent, direction);
    }

    private static void openWithContentAnimation(
            AppCompatActivity activity,
            Intent intent,
            int direction
    ) {
        intent.putExtra(EXTRA_ANIMATE_CONTENT, true);
        intent.putExtra(EXTRA_ANIMATION_DIRECTION, direction);
        activity.startActivity(
                intent,
                ActivityOptionsCompat.makeCustomAnimation(activity, 0, 0).toBundle()
        );
    }

    private static void animateContentIfRequested(AppCompatActivity activity, BottomNavigationView bottomNav) {
        if (!activity.getIntent().getBooleanExtra(EXTRA_ANIMATE_CONTENT, false)) {
            return;
        }

        View rootView = activity.findViewById(R.id.main);
        if (!(rootView instanceof ViewGroup)) {
            return;
        }

        ViewGroup root = (ViewGroup) rootView;
        int direction = activity.getIntent().getIntExtra(
                EXTRA_ANIMATION_DIRECTION,
                DIRECTION_FROM_RIGHT
        );

        root.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                root.getViewTreeObserver().removeOnPreDrawListener(this);
                float startOffset = root.getWidth() * direction;

                for (int index = 0; index < root.getChildCount(); index++) {
                    View child = root.getChildAt(index);
                    if (child != bottomNav) {
                        child.setTranslationX(startOffset);
                    }
                }

                root.post(() -> animateContentIntoPlace(root, bottomNav));
                return true;
            }
        });
    }

    private static void animateContentIntoPlace(ViewGroup root, BottomNavigationView bottomNav) {
        for (int index = 0; index < root.getChildCount(); index++) {
            View child = root.getChildAt(index);
            if (child == bottomNav) {
                continue;
            }

            child.animate()
                    .translationX(0f)
                    .setDuration(CONTENT_ANIMATION_DURATION_MS)
                    .setInterpolator(CONTENT_INTERPOLATOR)
                    .start();
        }
    }

    private static int getTabPosition(int itemId) {
        if (itemId == R.id.nav_home) {
            return 1;
        }
        if (itemId == R.id.nav_wishlist) {
            return 2;
        }
        if (itemId == R.id.nav_compare) {
            return 3;
        }
        if (itemId == R.id.nav_compatibility) {
            return 4;
        }
        if (itemId == R.id.nav_search) {
            return 5;
        }
        return 1;
    }
}
