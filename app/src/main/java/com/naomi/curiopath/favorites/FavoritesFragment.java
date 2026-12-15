package com.naomi.curiopath.favorites;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.naomi.curiopath.R;
import com.naomi.curiopath.home.Place;
import com.naomi.curiopath.home.PlaceAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoritesFragment extends Fragment {

    private static final String TAG = "CURIOPATH_FAV_FRAG";

    private PlaceAdapter placeAdapter;
    private RecyclerView rvFavorites;
    private TextView txtEmptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        rvFavorites = view.findViewById(R.id.rvFavorites);
        txtEmptyState = view.findViewById(R.id.txtEmptyState);

        placeAdapter = new PlaceAdapter(new ArrayList<>());
        rvFavorites.setLayoutManager(new LinearLayoutManager(getContext()));
        rvFavorites.setNestedScrollingEnabled(false);
        rvFavorites.setAdapter(placeAdapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            loadFavorites();
        }
    }

    private void loadFavorites() {
        FavoritesRepository.loadFavoriteIds(new FavoritesRepository.FavoritesCallback() {
            @Override
            public void onFavoritesLoaded(Set<String> favoriteIds) {
                if (isAdded() && placeAdapter != null && favoriteIds != null) {
                    placeAdapter.setFavoriteIds(favoriteIds);
                }
                FavoritesRepository.loadFavoritePlaces(new FavoritesRepository.PlaceListCallback() {
                    @Override
                    public void onPlacesLoaded(List<Place> places) {
                        if (!isAdded() || placeAdapter == null || rvFavorites == null || txtEmptyState == null) return;
                        List<Place> safePlaces = places != null ? places : new ArrayList<>();
                        placeAdapter.updatePlaces(safePlaces);
                        if (safePlaces.isEmpty()) {
                            txtEmptyState.setVisibility(View.VISIBLE);
                            rvFavorites.setVisibility(View.GONE);
                        } else {
                            txtEmptyState.setVisibility(View.GONE);
                            rvFavorites.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "Error loading favorite places: " + error);
                        if (!isAdded() || placeAdapter == null || rvFavorites == null || txtEmptyState == null) return;
                        placeAdapter.updatePlaces(new ArrayList<>());
                        txtEmptyState.setVisibility(View.VISIBLE);
                        rvFavorites.setVisibility(View.GONE);
                    }
                });
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error loading favorite IDs: " + error);
            }
        });
    }
}
