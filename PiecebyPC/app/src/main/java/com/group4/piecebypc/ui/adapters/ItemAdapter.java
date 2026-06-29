package com.group4.piecebypc.ui.adapters;

import android.graphics.drawable.Drawable;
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

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    // variables
    private List<Product> items;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Product product);
    }

    // constructor
    public ItemAdapter(List <Product> items, OnItemClickListener listener){
        this.items = items;
        this.listener = listener;
    }

    // update dataset when user types into search bar
    public void updateData(List<Product> newItems) {
        this.items = newItems;
        // clear screen and use new data
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemAdapter.ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // inflate XML layout for a signle row item
        View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_row, parent, false);

        // wrap layout view inside viewholder container and return
        return new ItemViewHolder(layoutView);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemAdapter.ItemViewHolder holder, int position) {
        // grab product corresponding to row's position
        Product currentProduct = items.get(position);

        // populate ui text elements with product data
        holder.textName.setText(currentProduct.getName());
        holder.textPrice.setText(holder.itemView.getContext().getString(
                R.string.price_format,
                currentProduct.getPrice()
        ));
        holder.progress.setVisibility(View.VISIBLE);

        Glide.with(holder.imageThumbnail)
                .load(getFirstImageUrl(currentProduct))
                .error(android.R.drawable.ic_menu_camera)
                .fitCenter()
                .listener(new RequestListener<>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        holder.progress.setVisibility(View.GONE);
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        holder.progress.setVisibility(View.GONE);
                        return false;
                    }
                })
                .into(holder.imageThumbnail);

        // setup click handler for entire item row
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    // pass clicked item back to calling activity
                    listener.onItemClick(currentProduct);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        if (items != null) {
            return items.size();
        }
        return 0;
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView textName;
        TextView textPrice;
        ImageView imageThumbnail;
        ProgressBar progress;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.text_product_name);
            textPrice = itemView.findViewById(R.id.text_product_price);
            imageThumbnail = itemView.findViewById(R.id.image_product_thumbnail);
            progress = itemView.findViewById(R.id.progress_product_thumbnail);
        }
    }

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
}
