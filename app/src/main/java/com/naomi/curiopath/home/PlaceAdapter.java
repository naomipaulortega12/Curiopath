package com.naomi.curiopath.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.naomi.curiopath.R;
import com.naomi.curiopath.favorites.FavoritesRepository;
import com.naomi.curiopath.itinerary.ItineraryManager;
import com.naomi.curiopath.model.Interest;
import com.naomi.curiopath.model.InterestCatalog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.ViewHolder> {

    private final List<Place> places;
    private final Set<String> favoritedPlaceIds = new HashSet<>();
    private long lastClickTime = 0;

    public PlaceAdapter(List<Place> places) {
        this.places = places != null ? new ArrayList<>(places) : new ArrayList<>();
    }

    public void updatePlaces(List<Place> newPlaces) {
        this.places.clear();
        if (newPlaces != null) {
            this.places.addAll(newPlaces);
        }
        notifyDataSetChanged();
    }

    public void setFavoriteIds(Set<String> favoriteIds) {
        favoritedPlaceIds.clear();
        if (favoriteIds != null) {
            favoritedPlaceIds.addAll(favoriteIds);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_place, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Place place = places.get(position);

        holder.txtName.setText(place.getName());
        holder.txtDescription.setText(place.getDescription());

        // Category Tag
        String categoryText = place.getCategory();
        Interest matchingInterest = InterestCatalog.getInterestById(place.getCategory());
        if (matchingInterest != null) {
            categoryText = matchingInterest.getIcon() + " " + matchingInterest.getName();
        }
        holder.txtCategory.setText(categoryText);

        // Cost formatting with "Estimated" label when applicable
        String costFormatted;
        if (place.getMinCost() == 0.0 && place.getMaxCost() == 0.0) {
            costFormatted = "Free";
        } else {
            String baseCost = (place.getMinCost() == place.getMaxCost())
                    ? "$" + String.format(Locale.US, "%.2f", place.getMinCost())
                    : "$" + String.format(Locale.US, "%.2f", place.getMinCost()) + " – $" + String.format(Locale.US, "%.2f", place.getMaxCost());

            if (place.isEstimated()) {
                costFormatted = "Est. cost " + baseCost + " (Estimated)";
            } else {
                costFormatted = "Est. cost " + baseCost;
            }
        }
        holder.txtCost.setText(costFormatted);

        // Formatted Duration
        holder.txtDuration.setText("Est. time " + formatDuration(place.getEstimatedDurationMinutes()));

        // Heart favorite state
        boolean isFav = favoritedPlaceIds.contains(place.getId());
        holder.btnHeart.setImageResource(isFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

        holder.btnHeart.setOnClickListener(v -> {
            // Debounce rapid double taps (400ms threshold)
            long currentClickTime = System.currentTimeMillis();
            if (currentClickTime - lastClickTime < 400) {
                return;
            }
            lastClickTime = currentClickTime;

            boolean currentlyFav = favoritedPlaceIds.contains(place.getId());
            boolean targetFav = !currentlyFav;

            // Optimistic update
            if (targetFav) {
                favoritedPlaceIds.add(place.getId());
                holder.btnHeart.setImageResource(R.drawable.ic_heart_filled);
            } else {
                favoritedPlaceIds.remove(place.getId());
                holder.btnHeart.setImageResource(R.drawable.ic_heart_outline);
            }

            // Persist to Firestore
            if (targetFav) {
                FavoritesRepository.addFavorite(place, new FavoritesRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                    }

                    @Override
                    public void onError(String error) {
                        favoritedPlaceIds.remove(place.getId());
                        holder.btnHeart.setImageResource(R.drawable.ic_heart_outline);
                        Toast.makeText(v.getContext(), "Could not save favorite", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                FavoritesRepository.removeFavorite(place.getId(), new FavoritesRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                    }

                    @Override
                    public void onError(String error) {
                        favoritedPlaceIds.add(place.getId());
                        holder.btnHeart.setImageResource(R.drawable.ic_heart_filled);
                        Toast.makeText(v.getContext(), "Could not remove favorite", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        // Add to itinerary button
        holder.btnAddItinerary.setOnClickListener(v -> {
            boolean added = ItineraryManager.getInstance().addPlace(place);
            if (added) {
                Toast.makeText(v.getContext(), "Added to itinerary", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(v.getContext(), "Place already in itinerary", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    private String formatDuration(int minutes) {
        if (minutes < 60) {
            return minutes + " min";
        }
        int hours = minutes / 60;
        int rem = minutes % 60;
        if (rem == 0) {
            return hours + " h";
        }
        return hours + " h " + rem + " min";
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCategory, txtName, txtDescription, txtCost, txtDuration;
        ImageView btnHeart, btnAddItinerary;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtName = itemView.findViewById(R.id.txtName);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtCost = itemView.findViewById(R.id.txtCost);
            txtDuration = itemView.findViewById(R.id.txtDuration);
            btnHeart = itemView.findViewById(R.id.btnHeart);
            btnAddItinerary = itemView.findViewById(R.id.btnAddItinerary);
        }
    }
}
