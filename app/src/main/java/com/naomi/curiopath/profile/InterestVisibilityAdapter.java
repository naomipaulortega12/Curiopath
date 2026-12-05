package com.naomi.curiopath.profile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.naomi.curiopath.R;
import com.naomi.curiopath.model.CategoryConstants;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InterestVisibilityAdapter extends RecyclerView.Adapter<InterestVisibilityAdapter.ViewHolder> {

    public static class Item {
        private final CategoryConstants.CategoryMeta meta;
        private final boolean isFavorite;
        private boolean visible;

        public Item(CategoryConstants.CategoryMeta meta, boolean isFavorite, boolean visible) {
            this.meta = meta;
            this.isFavorite = isFavorite;
            this.visible = visible;
        }

        public CategoryConstants.CategoryMeta getMeta() { return meta; }
        public boolean isFavorite() { return isFavorite; }
        public boolean isVisible() { return visible; }
        public void setVisible(boolean visible) { this.visible = visible; }
    }

    private final List<Item> items;
    private final OnVisibilityChangedListener listener;

    public interface OnVisibilityChangedListener {
        void onVisibilityChanged(List<String> hiddenKeys, Item toggledItem, boolean attemptedVisible);
    }

    public InterestVisibilityAdapter(List<CategoryConstants.CategoryMeta> allCategories, List<String> onboardingInterests, List<String> hiddenKeys, OnVisibilityChangedListener listener) {
        this.listener = listener;
        this.items = new ArrayList<>();
        Set<String> favorites = onboardingInterests != null ? new HashSet<>(onboardingInterests) : new HashSet<>();
        Set<String> hidden = hiddenKeys != null ? new HashSet<>(hiddenKeys) : new HashSet<>();

        for (CategoryConstants.CategoryMeta meta : allCategories) {
            boolean isFav = false;
            for (String fav : favorites) {
                if (fav.equalsIgnoreCase(meta.getKey()) || fav.equalsIgnoreCase(meta.getDisplayName())) {
                    isFav = true;
                    break;
                }
            }
            boolean isVisible = !hidden.contains(meta.getKey().toLowerCase());
            items.add(new Item(meta, isFav, isVisible));
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_interest_visibility, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Item item = items.get(position);
        holder.txtIcon.setText(item.getMeta().getIcon());
        holder.txtName.setText(item.getMeta().getDisplayName());

        if (item.isFavorite()) {
            holder.txtFavoriteBadge.setVisibility(View.VISIBLE);
        } else {
            holder.txtFavoriteBadge.setVisibility(View.GONE);
        }

        holder.switchVisible.setOnCheckedChangeListener(null);
        holder.switchVisible.setChecked(item.isVisible());

        holder.switchVisible.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked) {
                // Trying to hide. Check rule: at least 6 must stay visible (max 6 hidden)
                int hiddenCount = 0;
                for (Item it : items) {
                    if (!it.isVisible()) hiddenCount++;
                }
                if (hiddenCount >= 6) {
                    buttonView.setChecked(true);
                    Toast.makeText(buttonView.getContext(), "At least 6 interests must stay visible", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            item.setVisible(isChecked);
            if (listener != null) {
                List<String> currentHidden = new ArrayList<>();
                for (Item it : items) {
                    if (!it.isVisible()) {
                        currentHidden.add(it.getMeta().getKey().toLowerCase());
                    }
                }
                listener.onVisibilityChanged(currentHidden, item, isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtIcon, txtName, txtFavoriteBadge;
        Switch switchVisible;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtIcon = itemView.findViewById(R.id.txtIcon);
            txtName = itemView.findViewById(R.id.txtName);
            txtFavoriteBadge = itemView.findViewById(R.id.txtFavoriteBadge);
            switchVisible = itemView.findViewById(R.id.switchVisible);
        }
    }
}
