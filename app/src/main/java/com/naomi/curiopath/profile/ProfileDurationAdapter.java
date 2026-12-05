package com.naomi.curiopath.profile;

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

public class ProfileDurationAdapter extends RecyclerView.Adapter<ProfileDurationAdapter.ViewHolder> {

    public static class DurationItem {
        private final CategoryConstants.CategoryMeta meta;
        private int selectedMinutes;

        public DurationItem(CategoryConstants.CategoryMeta meta, int savedMinutes) {
            this.meta = meta;
            this.selectedMinutes = savedMinutes > 0 ? savedMinutes : meta.getDefaultDurationMinutes();
        }

        public CategoryConstants.CategoryMeta getMeta() { return meta; }
        public int getSelectedMinutes() { return selectedMinutes; }
        public void setSelectedMinutes(int selectedMinutes) { this.selectedMinutes = selectedMinutes; }
    }

    private final List<DurationItem> items;

    public ProfileDurationAdapter(List<CategoryConstants.CategoryMeta> allCategories, Map<String, Integer> savedDurations) {
        this.items = new ArrayList<>();
        Map<String, Integer> durations = savedDurations != null ? savedDurations : new HashMap<>();

        for (CategoryConstants.CategoryMeta meta : allCategories) {
            String key = meta.getKey().toLowerCase();
            int saved = durations.containsKey(key) ? durations.get(key) : meta.getDefaultDurationMinutes();
            items.add(new DurationItem(meta, saved));
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_duration_config, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DurationItem item = items.get(position);
        holder.txtTitle.setText(item.getMeta().getIcon() + " " + item.getMeta().getDisplayName());

        List<String> spinnerLabels = new ArrayList<>();
        spinnerLabels.add("Default (" + item.getMeta().getDefaultDurationMinutes() + " min)");
        spinnerLabels.add("30 minutes");
        spinnerLabels.add("1 hour");
        spinnerLabels.add("2 hours or more");

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                holder.itemView.getContext(),
                android.R.layout.simple_spinner_item,
                spinnerLabels
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        holder.spinner.setOnItemSelectedListener(null);
        holder.spinner.setAdapter(spinnerAdapter);

        int targetIndex;
        int currentVal = item.getSelectedMinutes();
        if (currentVal == 30) targetIndex = 1;
        else if (currentVal == 60) targetIndex = 2;
        else if (currentVal >= 120) targetIndex = 3;
        else targetIndex = 0;

        holder.spinner.setSelection(targetIndex);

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
                        item.setSelectedMinutes(item.getMeta().getDefaultDurationMinutes());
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
        Map<String, Integer> map = new HashMap<>();
        for (DurationItem item : items) {
            map.put(item.getMeta().getKey().toLowerCase(), item.getSelectedMinutes());
        }
        return map;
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
