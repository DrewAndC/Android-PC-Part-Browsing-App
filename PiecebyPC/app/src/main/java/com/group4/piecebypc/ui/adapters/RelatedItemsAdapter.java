package com.group4.piecebypc.ui.adapters;

import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.group4.piecebypc.R;
import com.group4.piecebypc.models.Product;

import java.util.List;

public class RelatedItemsAdapter extends RecyclerView.Adapter<RelatedItemsAdapter.RelatedItemViewHolder> {

    // Percentage of available screen width used by each related item card
    private static final double CARD_WIDTH_SCREEN_RATIO = 0.74;
    private List<Product> products;
    private final OnRelatedItemClickListener listener;

    // Callback interface used when a related product is selected
    public interface OnRelatedItemClickListener {
        void onRelatedItemClick(Product product);
    }

    public RelatedItemsAdapter(List<Product> products, OnRelatedItemClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    // Refresh adapter contents when related products are updated
    public void updateData(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RelatedItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_related_item, parent, false);

        // Dynamically size cards based on available screen width
        applyResponsiveCardSize(parent, view);

        return new RelatedItemViewHolder(view);
    }

    // Bind related product information to carousel card
    @Override
    public void onBindViewHolder(@NonNull RelatedItemViewHolder holder, int position) {

        Product product = products.get(position);

        holder.title.setText(product.getName());
        holder.price.setText(holder.itemView.getContext().getString(
                R.string.price_format,
                product.getPrice()
        ));

        holder.progressRelatedItemImage.setVisibility(View.VISIBLE);
        holder.image.setImageResource(android.R.drawable.ic_menu_camera);

        // Load the first product image with caching and loading indicator
        if (product.getImageUrls() != null
                && !product.getImageUrls().isEmpty()) {

            Glide.with(holder.itemView.getContext())
                    .load(product.getImageUrls().get(0))
                    .thumbnail(0.25f)
                    .override(500, 500)
                    .centerCrop()
                    .placeholder(
                            android.R.drawable.ic_menu_gallery
                    )
                    .error(
                            android.R.drawable.ic_menu_report_image
                    )
                    .diskCacheStrategy(
                            DiskCacheStrategy.ALL
                    )
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {

                        @Override
                        public boolean onLoadFailed(
                                com.bumptech.glide.load.engine.GlideException e,
                                Object model,
                                com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                boolean isFirstResource) {

                            holder.progressRelatedItemImage.setVisibility(View.GONE);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(
                                android.graphics.drawable.Drawable resource,
                                Object model,
                                com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                com.bumptech.glide.load.DataSource dataSource,
                                boolean isFirstResource) {

                            holder.progressRelatedItemImage.setVisibility(View.GONE);
                            return false;
                        }
                    })
                    .into(holder.image);

        } else {

            holder.progressRelatedItemImage.setVisibility(View.GONE);
        }

        // Handle related product selection
        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {
                listener.onRelatedItemClick(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return products == null ? 0 : products.size();
    }

    // Dynamically size carousel cards relative to screen width
    private void applyResponsiveCardSize(ViewGroup parent, View view) {

        int screenWidth = parent.getResources().getDisplayMetrics().widthPixels;

        int horizontalPadding = parent.getPaddingStart() + parent.getPaddingEnd();

        int availableWidth = Math.max(0, screenWidth - horizontalPadding);

        int minWidth = dpToPx(parent, 240);
        int maxWidth = dpToPx(parent, 350);

        int cardWidth = clamp(
                (int) (availableWidth * CARD_WIDTH_SCREEN_RATIO),
                minWidth,
                maxWidth
        );

        RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(
                cardWidth,
                ViewGroup.LayoutParams.MATCH_PARENT
        );

        params.setMarginEnd(dpToPx(parent, 18));

        view.setLayoutParams(params);
    }

    // Convert density independent pixels (dp) to pixels
    private int dpToPx(View view, int dp) {

        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                view.getResources().getDisplayMetrics()
        );
    }

    // Restrict a value to a min and max range
    private int clamp(int value, int min, int max) {

        return Math.max(min, Math.min(max, value));
    }

    // ViewHolder for displaying a related product card
    public static class RelatedItemViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView price;
        ImageView image;
        ProgressBar progressRelatedItemImage;

        public RelatedItemViewHolder(@NonNull View itemView) {

            super(itemView);

            // Cache view references for RecyclerView performance
            title = itemView.findViewById(R.id.text_related_item_name);
            price = itemView.findViewById(R.id.text_related_item_price);
            image = itemView.findViewById(R.id.image_related_item);
            progressRelatedItemImage = itemView.findViewById(R.id.progress_related_item_image);
        }
    }
}
