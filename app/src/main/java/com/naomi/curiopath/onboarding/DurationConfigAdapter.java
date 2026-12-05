package com.naomi.curiopath.onboarding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.naomi.curiopath.R;
import com.naomi.curiopath.model.CategoryConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DurationConfigAdapter extends RecyclerView.Adapter<DurationConfigAdapter.ViewHolder> {

    public static class DurationItem {
        private final String key;
        private final String displayName;
        private final String icon;
        private final int defaultMinutes;
        private int selectedMinutes;

        public DurationItem(String key, String displayName, String icon, int defaultMinutes) {
            this.key = key;
            this.displayName = displayName;
            this.icon = icon;
            this.defaultMinutes = defaultMinutes;
            this.selectedMinutes = defaultMinutes; // default selection
        }

        public String getKey() { return key; }
        public String getDisplayName() { return displayName; }
        public String getIcon() { return icon; }
        public int getDefaultMinutes() { return defaultMinutes; }
        public int getSelectedMinutes() { return selectedMinutes; }
        public void setSelectedMinutes(int selectedMinutes) { this.selectedMinutes = selectedMinutes; }
    }

    private final List<DurationItem> items;
    // Keep track of all 12 categories (both selected and unselected) to populate full activityDurations map
    private final List<CategoryConstants.CategoryMeta> allCategories;
    private final List<String> userSelectedKeys;

    public DurationConfigAdapter(List<String> userSelectedKeys) {
        this.userSelectedKeys = userSelectedKeys != null ? userSelectedKeys : new ArrayList<>();
        this.allCategories = CategoryConstants.getAllCategories();
        this.items = new ArrayList<>();

        // Build list of items for the RecyclerView: user selected ones first (or all categories)
        // Prompt requirement: "For each selected interest, users choose how long they usually spend on it."
        // And "Save all 12 categories in activityDurations: user-selected values for chosen interests and defaults for the rest"
        for (CategoryConstants.CategoryMeta meta : allCategories) {
            // Check if user selected this category (matching key or display name)
            if (isCategorySelected(meta)) {
                items.add(new DurationItem(meta.getKey(), meta.getDisplayName(), meta.getIcon(), meta.getDefaultDurationMinutes()));
            }
        }
    }

    private boolean isCategorySelected(CategoryConstants.CategoryMeta meta) {
        for (String sel : userSelectedKeys) {
            if (sel != null && (sel.equalsIgnoreCase(meta.getKey()) || sel.equalsIgnoreCase(meta.getDisplayName()))) {
                return true;
            }
        }
        return false;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_duration_config, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DurationItem item = items.get(position);
        holder.txtTitle.setText(item.getIcon() + " " + item.getDisplayName());

        List<String> spinnerLabels = new ArrayList<>();
        spinnerLabels.add("Default (" + item.getDefaultMinutes() + " min)");
        spinnerLabels.add("30 minutes");
        spinnerLabels.add("1 hour");
        spinnerLabels.add("2 hours or more");

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                holder.itemView.getContext(),
                android.R.layout.simple_spinner_item,
                spinnerLabels
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.spinner.setAdapter(spinnerAdapter);

        // Set current selection in spinner based on selectedMinutes
        int defaultIndex = 0;
        if (item.getSelectedMinutes() == 30) defaultIndex = 1;
        else if (item.getSelectedMinutes() == 60) defaultIndex = 2;
        else if (item.getSelectedMinutes() >= 120) defaultIndex = 3;
        else defaultIndex = 0;

        holder.spinner.setSelection(defaultIndex);

        holder.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                switch (pos) {
                    case 1:
                        item.setSelectedMinutes(30);
                        break;
                    case 2:
                        item.setSelectedMinutes(60);
                        break;
                    case 3:
                        item.setSelectedMinutes(120);
                        break;
                    case 0:
                    default:
                        item.setSelectedMinutes(item.getDefaultMinutes());
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Returns activityDurations for all 12 categories (user choices for selected, defaults for the rest),
     * stored as integers with stable lowercase keys.
     */
    public Map<String, Integer> getAllActivityDurations() {
        Map<String, Integer> durations = new HashMap<>();

        // Map user configured items
        Map<String, Integer> userChoices = new HashMap<>();
        for (DurationItem item : items) {
            userChoices.put(item.getKey().toLowerCase(), item.getSelectedMinutes());
        }

        // Populate all 12 categories
        for (CategoryConstants.CategoryMeta meta : allCategories) {
            String key = meta.getKey().toLowerCase();
            if (userChoices.containsKey(key)) {
                durations.put(key, userChoices.get(key));
            } else {
                durations.put(key, meta.getDefaultDurationMinutes());
            }
        }

        return durations;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle;
        Spinner spinner;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtInterestTitle);
            spinner = itemView.findViewById(R.id.spinnerDuration);
        }
    }
}
