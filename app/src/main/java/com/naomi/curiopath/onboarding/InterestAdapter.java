package com.naomi.curiopath.onboarding;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.naomi.curiopath.R;

import java.util.ArrayList;
import java.util.List;

public class InterestAdapter extends RecyclerView.Adapter<InterestAdapter.ViewHolder> {

    public enum LayoutMode {
        GRID_VERTICAL,
        HORIZONTAL
    }

    private final List<Interest> interests;
    private final LayoutMode layoutMode;

    public InterestAdapter(List<Interest> interests) {
        this(interests, LayoutMode.GRID_VERTICAL);
    }

    public InterestAdapter(List<Interest> interests, LayoutMode layoutMode) {
        this.interests = interests != null ? interests : new ArrayList<>();
        this.layoutMode = layoutMode != null ? layoutMode : LayoutMode.GRID_VERTICAL;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutRes = (layoutMode == LayoutMode.HORIZONTAL)
                ? R.layout.item_interest_horizontal
                : R.layout.item_interest;
        View view = LayoutInflater.from(parent.getContext())
                .inflate(layoutRes, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Interest interest = interests.get(position);
        holder.txtIcon.setText(interest.getIcon());
        holder.txtName.setText(interest.getName());
        applyStyle(holder.card, interest.isSelected());

        //Toggle selection on click
        holder.card.setOnClickListener(v -> {
            interest.setSelected(!interest.isSelected());
            applyStyle(holder.card, interest.isSelected());
        });
    }

    public void setSelectedInterests(List<String> selectedNames) {
        if (selectedNames == null) return;
        for (Interest interest : interests) {
            boolean isSelected = selectedNames.contains(interest.getName());
            interest.setSelected(isSelected);
        }
        notifyDataSetChanged();
    }

    //Selected cards get a purple border and a light purple background
    private void applyStyle(MaterialCardView card, boolean selected) {
        if (selected) {
            card.setStrokeColor(Color.parseColor("#7655C8"));
            card.setStrokeWidth(4);
            card.setCardBackgroundColor(Color.parseColor("#E9E3FA"));
        } else {
            card.setStrokeColor(Color.parseColor("#D2D9FF"));
            card.setStrokeWidth(2);
            card.setCardBackgroundColor(Color.WHITE);
        }
    }

    @Override
    public int getItemCount() {
        return interests.size();
    }

    //Returns the names of the selected interests
    public List<String> getSelectedNames() {
        List<String> selected = new ArrayList<>();
        for (Interest interest : interests) {
            if (interest.isSelected()) selected.add(interest.getName());
        }
        return selected;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView txtIcon, txtName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardInterest);
            txtIcon = itemView.findViewById(R.id.txtIcon);
            txtName = itemView.findViewById(R.id.txtName);
        }
    }
}
