package com.example.openendedlab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    private final List<Category> categoryList;
    private final OnCategoryClickListener listener;

    public CategoryAdapter(List<Category> categoryList, OnCategoryClickListener listener) {
        this.categoryList = categoryList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categoryList.get(position);
        holder.tvCategoryName.setText(category.getName());

        if (category.isSelected()) {
            holder.cardCategory.setCardBackgroundColor(holder.itemView.getContext().getColor(R.color.blue_primary));
            holder.tvCategoryName.setTextColor(holder.itemView.getContext().getColor(R.color.text_on_primary));
        } else {
            holder.cardCategory.setCardBackgroundColor(holder.itemView.getContext().getColor(R.color.blue_card_bg));
            holder.tvCategoryName.setTextColor(holder.itemView.getContext().getColor(R.color.blue_primary));
        }

        holder.itemView.setOnClickListener(v -> {
            for (Category c : categoryList) {
                c.setSelected(false);
            }
            category.setSelected(true);
            notifyDataSetChanged();
            if (listener != null) {
                listener.onCategoryClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categoryList != null ? categoryList.size() : 0;
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardCategory;
        TextView tvCategoryName;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            cardCategory = itemView.findViewById(R.id.cardCategory);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
        }
    }
}