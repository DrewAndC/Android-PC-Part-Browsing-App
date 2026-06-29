package com.group4.piecebypc.ui.adapters;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.group4.piecebypc.R;

import java.util.List;

public class ImageSliderAdapter
        extends RecyclerView.Adapter<ImageSliderAdapter.ImageViewHolder> {

    private final List<String> imageUrls;

    public ImageSliderAdapter(List<String> imageUrls) {
        // Store image URLs to be displayed in the slider
        this.imageUrls = imageUrls;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        // Inflate the layout used for each image in the slider
        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_image_slider,
                        parent,
                        false
                );

        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ImageViewHolder holder,
            int position) {

        // Display loading indicator while image is being fetched
        holder.progress.setVisibility(View.VISIBLE);

        Glide.with(holder.imageView)
                .load(imageUrls.get(position))
                // Display a fallback image if loading fails
                .error(android.R.drawable.ic_menu_camera)
                .fitCenter()
                .listener(new RequestListener<>() {
                    @Override
                    public boolean onLoadFailed(
                            @Nullable GlideException error,
                            Object model,
                            Target<Drawable> target,
                            boolean isFirstResource) {
                        // Hide loading indicator when image loading fails
                        holder.progress.setVisibility(View.GONE);
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(
                            Drawable resource,
                            Object model,
                            Target<Drawable> target,
                            DataSource dataSource,
                            boolean isFirstResource) {
                        // Hide loading indicator once image is displayed
                        holder.progress.setVisibility(View.GONE);
                        return false;
                    }
                })
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return imageUrls.size();
    }

    static class ImageViewHolder
            extends RecyclerView.ViewHolder {

        // Cached view references for improved RecyclerView performance
        ImageView imageView;
        ProgressBar progress;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView =
                    itemView.findViewById(
                            R.id.image_slider_item
                    );
            progress = itemView.findViewById(
                    R.id.progress_slider_image
            );
        }
    }
}
