package com.group4.piecebypc.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.group4.piecebypc.R;
import com.group4.piecebypc.models.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
    private List<Category> categories;
    private final OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    public CategoryAdapter(List<Category> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    public void updateData(List<Category> categories) {
        this.categories = categories;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.name.setText(getCategoryLabel(category));
        holder.icon.setImageResource(getCategoryIcon(category));
        holder.icon.setContentDescription(holder.name.getText());
        holder.itemView.setOnClickListener(v -> listener.onCategoryClick(category));
    }

    @Override
    public int getItemCount() {
        return categories == null ? 0 : categories.size();
    }

    private int getCategoryLabel(Category category) {
        switch (category.getId()) {
            case "cpu":
                return R.string.cpus;
            case "gpu":
                return R.string.graphic_cards;
            case "motherboard":
                return R.string.motherboards;
            case "psu":
                return R.string.power_supplies;
            default:
                return R.string.unknown_category;
        }
    }

    private int getCategoryIcon(Category category) {
        switch (category.getIconName()) {
            case "icon_cpu":
                return R.drawable.icon_cpu;
            case "icon_gpu":
                return R.drawable.icon_gpu;
            case "icon_mobo":
                return R.drawable.icon_mobo;
            case "icon_psu":
                return R.drawable.icon_psu;
            default:
                return R.drawable.ic_view_list;
        }
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.image_category_icon);
            name = itemView.findViewById(R.id.text_category_name);
        }
    }
}
