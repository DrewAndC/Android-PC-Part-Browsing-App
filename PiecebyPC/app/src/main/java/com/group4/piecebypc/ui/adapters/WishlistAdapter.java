package com.group4.piecebypc.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.group4.piecebypc.R;
import com.group4.piecebypc.managers.WishlistManager;
import com.group4.piecebypc.models.Product;

import java.util.List;

public class WishlistAdapter
        extends RecyclerView.Adapter<WishlistAdapter.ViewHolder> {

    private final List<Product> products;
    private final OnProductClickListener listener;
    private final OnProductRemovedListener removedListener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public interface OnProductRemovedListener {
        void onProductRemoved();
    }

    public WishlistAdapter(
            List<Product> products,
            OnProductClickListener listener,
            OnProductRemovedListener removedListener
    ) {
        // Store wishlist products and callback interface
        this.products = products;
        this.listener = listener;
        this.removedListener = removedListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        // Inflate a wishlist item card layout for RecyclerView
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_wishlisted_item, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Product product = products.get(position);

        // Open the selected product's details page
        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));

        holder.wishlistButton.setOnClickListener(v -> {

            // Ask the user to confirm removal before removing wishlisted item from wishlist
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle(R.string.remove_wishlist_title)
                    .setMessage(R.string.remove_wishlist_message)
                    .setPositiveButton(R.string.remove, (dialog, which) -> {

                        // Remove product from persistent wishlist storage
                        WishlistManager.getInstance(
                                holder.itemView.getContext()
                        ).remove(
                                product.getId(),
                                holder.itemView.getContext()
                        );

                        int adapterPosition =
                                holder.getAdapterPosition();

                        if (adapterPosition != RecyclerView.NO_POSITION) {

                            // Remove item from adapter data source
                            products.remove(adapterPosition);

                            // Update RecyclerView to reflect item removal
                            notifyItemRemoved(adapterPosition);

                            notifyItemRangeChanged(
                                    adapterPosition,
                                    products.size()
                            );

                            // Notify parent screen that wishlist contents changed
                            removedListener.onProductRemoved();
                        }
                    })

                    .setNegativeButton(R.string.cancel, null)

                    .show();
        });

        holder.name.setText(product.getName());

        // Format product price using application string resources
        holder.price.setText(holder.itemView.getContext().getString(
                R.string.price_format,
                product.getPrice()
        ));

        if (product.getImageUrls() != null
                && !product.getImageUrls().isEmpty()) {

            // Load first available product image using Glide
            Glide.with(holder.image)
                    .load(product.getImageUrls().get(0))
                    .centerCrop()
                    .into(holder.image);
        }
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        // Cached view references to improve RecyclerView performance
        TextView name;
        TextView price;
        ImageView image;
        ImageView wishlistButton;

        ViewHolder(View itemView) {
            super(itemView);

            name = itemView.findViewById(
                    R.id.text_product_name
            );

            price = itemView.findViewById(
                    R.id.text_product_price
            );

            image = itemView.findViewById(
                    R.id.image_product_thumbnail
            );

            wishlistButton = itemView.findViewById(
                    R.id.button_remove_wishlist
            );
        }
    }
}
