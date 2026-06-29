package com.group4.piecebypc.ui.adapters;

import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.group4.piecebypc.R;
import com.group4.piecebypc.models.Product;

import java.util.List;

public class TopPicksAdapter extends RecyclerView.Adapter<TopPicksAdapter.TopPickViewHolder> {
    // each card uses about three quarters of the screen so part of the next card stays visible
    private static final double CARD_WIDTH_SCREEN_RATIO = 0.74;

    private List<Product> products;
    private final OnTopPickClickListener listener;

    public interface OnTopPickClickListener {
        // sends the clicked product back to the home activity instead of opening a page in the adapter
        void onTopPickClick(Product product);
    }

    // stores the starting products and the action to run when a card is clicked
    public TopPicksAdapter(List<Product> products, OnTopPickClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    // replaces the adapter data when firestore returns a newer top picks list
    public void updateData(List<Product> products) {
        this.products = products;
        // replaces the old top picks and tells the recyclerview to draw the cards again
        notifyDataSetChanged();
    }

    // inflates the xml for one top picks card and gives it a responsive width
    @NonNull
    @Override
    public TopPickViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_top_pick, parent, false);
        applyResponsiveCardSize(parent, view);
        return new TopPickViewHolder(view);
    }

    // puts the product at this position into a reused card and starts its image request
    @Override
    public void onBindViewHolder(@NonNull TopPickViewHolder holder, int position) {
        // fills a reused card with the product name price image and a fresh loading state
        Product product = products.get(position);
        holder.title.setText(product.getName());
        holder.price.setText(holder.itemView.getContext().getString(
                R.string.price_format,
                product.getPrice()
        ));
        holder.progress.setVisibility(View.VISIBLE);

        Glide.with(holder.image)
                .load(getFirstImageUrl(product))
                .error(android.R.drawable.ic_menu_camera)
                .centerCrop()
                .listener(new RequestListener<>() {
                    // runs when glide cannot load the image and allows the error icon to appear
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        // hides the loading spinner when the image fails so it does not spin forever
                        holder.progress.setVisibility(View.GONE);
                        return false;
                    }

                    // runs when glide has loaded the image and is ready to place it in the card
                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        // hides the loading spinner as soon as glide finishes showing the image
                        holder.progress.setVisibility(View.GONE);
                        return false;
                    }
                })
                .into(holder.image);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTopPickClick(product);
            }
        });
    }

    // tells the recyclerview how many top picks cards it needs to display
    @Override
    public int getItemCount() {
        return products == null ? 0 : products.size();
    }

    // finds the first usable image because some products can contain empty image entries
    private String getFirstImageUrl(Product product) {
        if (product.getImageUrls() == null) {
            return null;
        }

        for (String imageUrl : product.getImageUrls()) {
            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                return imageUrl.trim();
            }
        }

        return null;
    }

    private void applyResponsiveCardSize(ViewGroup parent, View view) {
        // works out a responsive card width but keeps it between the minimum and maximum sizes
        int screenWidth = parent.getResources().getDisplayMetrics().widthPixels;
        int horizontalPadding = parent.getPaddingStart() + parent.getPaddingEnd();
        int availableWidth = Math.max(0, screenWidth - horizontalPadding);

        int minWidth = dpToPx(parent, 240);
        int maxWidth = dpToPx(parent, 350);
        int cardWidth = clamp((int) (availableWidth * CARD_WIDTH_SCREEN_RATIO), minWidth, maxWidth);

        RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(
                cardWidth,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        params.setMarginEnd(dpToPx(parent, 18));
        view.setLayoutParams(params);
    }

    // converts dp values into pixels using the current device screen density
    private int dpToPx(View view, int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                view.getResources().getDisplayMetrics()
        );
    }

    // keeps a calculated card width inside the chosen minimum and maximum sizes
    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static class TopPickViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView price;
        ImageView image;
        ProgressBar progress;

        // connects the views inside one card so they can be reused while scrolling
        public TopPickViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.text_top_pick_name);
            price = itemView.findViewById(R.id.text_top_pick_price);
            image = itemView.findViewById(R.id.image_top_pick);
            progress = itemView.findViewById(R.id.progress_top_pick_image);
        }
    }
}
