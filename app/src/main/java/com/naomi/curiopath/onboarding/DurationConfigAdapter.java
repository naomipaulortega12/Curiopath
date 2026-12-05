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
    private final List<CategoryConstants.CategoryMeta> allCategories;
    private final List<String> userSelectedKeys;

    public DurationConfigAdapter(List<String> userSelectedKeys) {
        this.userSelectedKeys = userSelectedKeys != null ? userSelectedKeys : new ArrayList<>();
        this.allCategories = CategoryConstants.getAllCategories();
        this.items = new ArrayList<>();

        for (CategoryConstants.CategoryMeta meta : allCategories) {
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

        // Temporarily remove listener to prevent unwanted side-effects during view recycling/binding
        holder.spinner.setOnItemSelectedListener(null);
        holder.spinner.setAdapter(spinnerAdapter);

        // Determine correct spinner index based on selectedMinutes
        int targetIndex = 0;
        int currentVal = item.getSelectedMinutes();
        if (currentVal == 30) {
            targetIndex = 1;
        } else if (currentVal == 60) {
            targetIndex = 2;
        } else if (currentVal >= 120) {
            targetIndex = 3;
        } else {
            targetIndex = 0; // Default
        }

        holder.spinner.setSelection(targetIndex);

        // Re-attach selection listener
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

    public Map<String, Integer> getAllActivityDurations() {
        Map<String, Integer> durations = new HashMap<>();

        Map<String, Integer> userChoices = new HashMap<>();
        for (DurationItem item : items) {
            userChoices.put(item.getKey().toLowerCase(), item.getSelectedMinutes());
        }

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
