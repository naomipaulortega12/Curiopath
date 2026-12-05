package com.naomi.curiopath.home;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.naomi.curiopath.BuildConfig;
import com.naomi.curiopath.R;
import com.naomi.curiopath.api.PlacesRepository;
import com.naomi.curiopath.favorites.FavoritesRepository;
import com.naomi.curiopath.model.CategoryConstants;
import com.naomi.curiopath.model.InterestCatalog;
import com.naomi.curiopath.onboarding.Interest;
import com.naomi.curiopath.onboarding.InterestAdapter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HomeFragment extends Fragment {

    private static final String TAG = "CURIOPATH_HOME";
    private static final double CHICAGO_LAT = 41.8781;
    private static final double CHICAGO_LNG = -87.6298;

    private FusedLocationProviderClient fusedLocationClient;
    private InterestAdapter interestAdapter;
    private PlaceAdapter placeAdapter;
    private List<Place> allPlaces;

    private EditText edtBudget;
    private EditText edtTimeHours;
    private EditText edtTimeMinutes;
    private RecyclerView rvPlaces;
    private TextView txtEmptyState;

    private List<String> onboardingInterests = new ArrayList<>();
    private List<String> hiddenInterests = new ArrayList<>();
    private boolean initialLoadDone = false;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                if ((fineLocationGranted != null && fineLocationGranted) || (coarseLocationGranted != null && coarseLocationGranted)) {
                    Log.d(TAG, "Location permission granted.");
                    getUserLocationAndFetchPlaces();
                } else {
                    Log.w(TAG, "Location permission denied. Defaulting to Chicago pilot location.");
                    fetchPlacesForLocation(CHICAGO_LAT, CHICAGO_LNG);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        if (getContext() != null) {
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(getContext());
        }

        String apiKey = BuildConfig.PLACES_API_KEY;
        Log.d(TAG, "API Key configured: " + (apiKey != null && !apiKey.isEmpty()));

        RecyclerView rvInterests = view.findViewById(R.id.rvInterests);
        edtBudget = view.findViewById(R.id.edtBudget);
        edtTimeHours = view.findViewById(R.id.edtTimeHours);
        edtTimeMinutes = view.findViewById(R.id.edtTimeMinutes);
        Button btnFindPlaces = view.findViewById(R.id.btnFindPlaces);
        rvPlaces = view.findViewById(R.id.rvPlaces);
        txtEmptyState = view.findViewById(R.id.txtEmptyState);

        // Initial setup with empty interest adapter
        interestAdapter = new InterestAdapter(new ArrayList<>(), InterestAdapter.LayoutMode.HORIZONTAL);
        rvInterests.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvInterests.setNestedScrollingEnabled(false);
        rvInterests.setAdapter(interestAdapter);

        // Set up Places RecyclerView
        allPlaces = new ArrayList<>();
        placeAdapter = new PlaceAdapter(new ArrayList<>());
        rvPlaces.setLayoutManager(new LinearLayoutManager(getContext()));
        rvPlaces.setNestedScrollingEnabled(false);
        rvPlaces.setAdapter(placeAdapter);

        // Load favorite IDs and user profile data from Firestore
        loadFavoritesAndProfile();

        // Listener for Find Places button
        btnFindPlaces.setOnClickListener(v -> getUserLocationAndFetchPlaces());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (initialLoadDone) {
            // Safely reload hiddenInterests and activityDurations without wiping user selections, budget, time, or results
            reloadHiddenInterestsAndDurationsOnResume();
        }
    }

    private void loadFavoritesAndProfile() {
        FavoritesRepository.loadFavoriteIds(new FavoritesRepository.FavoritesCallback() {
            @Override
            public void onFavoritesLoaded(Set<String> favoriteIds) {
                if (favoriteIds != null) {
                    placeAdapter.setFavoriteIds(favoriteIds);
                }
                loadUserProfileFromFirestore();
            }

            @Override
            public void onError(String error) {
                loadUserProfileFromFirestore();
            }
        });
    }

    private void loadUserProfileFromFirestore() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            if (doc.contains("interests")) {
                                List<String> list = (List<String>) doc.get("interests");
                                if (list != null) onboardingInterests = list;
                            }
                            if (doc.contains("hiddenInterests")) {
                                List<String> list = (List<String>) doc.get("hiddenInterests");
                                if (list != null) hiddenInterests = list;
                            }
                        }

                        updateVisibleInterestsAdapter();

                        if (!initialLoadDone) {
                            // Apply initial preselection: only onboarding interests that are NOT hidden
                            applyInitialPreselection();
                            initialLoadDone = true;
                        }

                        getUserLocationAndFetchPlaces();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error loading user profile: " + e);
                        updateVisibleInterestsAdapter();
                        if (!initialLoadDone) {
                            initialLoadDone = true;
                        }
                        getUserLocationAndFetchPlaces();
                    });
        } else {
            updateVisibleInterestsAdapter();
            initialLoadDone = true;
            getUserLocationAndFetchPlaces();
        }
    }

    private void reloadHiddenInterestsAndDurationsOnResume() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        List<String> newHidden = new ArrayList<>();
                        if (doc.contains("hiddenInterests")) {
                            List<String> list = (List<String>) doc.get("hiddenInterests");
                            if (list != null) newHidden = list;
                        }
                        hiddenInterests = newHidden;

                        // Update adapter with new visible categories
                        updateVisibleInterestsAdapter();

                        // Remove from current selection any interest that is now hidden
                        List<String> currentSelected = interestAdapter.getSelectedNames();
                        List<String> updatedSelected = new ArrayList<>();
                        Set<String> hiddenSet = new HashSet<>();
                        for (String h : hiddenInterests) hiddenSet.add(h.toLowerCase());

                        for (String sel : currentSelected) {
                            if (!hiddenSet.contains(sel.toLowerCase())) {
                                updatedSelected.add(sel);
                            }
                        }
                        interestAdapter.setSelectedInterests(updatedSelected);
                    }
                });
    }

    private void updateVisibleInterestsAdapter() {
        List<CategoryConstants.CategoryMeta> allCategories = CategoryConstants.getAllCategories();
        Set<String> hiddenSet = new HashSet<>();
        for (String h : hiddenInterests) {
            hiddenSet.add(h.toLowerCase());
        }

        List<Interest> visibleInterests = new ArrayList<>();
        for (CategoryConstants.CategoryMeta meta : allCategories) {
            if (!hiddenSet.contains(meta.getKey().toLowerCase())) {
                visibleInterests.add(new Interest(meta.getDisplayName(), meta.getIcon()));
            }
        }

        // Preserve current selections if possible
        List<String> previousSelections = interestAdapter != null ? interestAdapter.getSelectedNames() : new ArrayList<>();
        interestAdapter = new InterestAdapter(visibleInterests, InterestAdapter.LayoutMode.HORIZONTAL);
        RecyclerView rvInterests = getView() != null ? getView().findViewById(R.id.rvInterests) : null;
        if (rvInterests != null) {
            rvInterests.setAdapter(interestAdapter);
        }
        interestAdapter.setSelectedInterests(previousSelections);
    }

    private void applyInitialPreselection() {
        Set<String> hiddenSet = new HashSet<>();
        for (String h : hiddenInterests) {
            hiddenSet.add(h.toLowerCase());
        }

        List<String> preselected = new ArrayList<>();
        for (String fav : onboardingInterests) {
            if (!hiddenSet.contains(fav.toLowerCase())) {
                preselected.add(fav);
            }
        }
        interestAdapter.setSelectedInterests(preselected);
    }

    @SuppressLint("MissingPermission")
    private void getUserLocationAndFetchPlaces() {
        if (getContext() == null) {
            fetchPlacesForLocation(CHICAGO_LAT, CHICAGO_LNG);
            return;
        }

        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
            fetchPlacesForLocation(CHICAGO_LAT, CHICAGO_LNG);
            return;
        }

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        double lat = location.getLatitude();
                        double lng = location.getLongitude();
                        Log.d(TAG, "User GPS Location: " + lat + ", " + lng);
                        fetchPlacesForLocation(lat, lng);
                    } else {
                        fusedLocationClient.getLastLocation().addOnSuccessListener(lastLoc -> {
                            if (lastLoc != null) {
                                fetchPlacesForLocation(lastLoc.getLatitude(), lastLoc.getLongitude());
                            } else {
                                Log.w(TAG, "Location unavailable, defaulting to Chicago.");
                                fetchPlacesForLocation(CHICAGO_LAT, CHICAGO_LNG);
                            }
                        }).addOnFailureListener(e -> fetchPlacesForLocation(CHICAGO_LAT, CHICAGO_LNG));
                    }
                })
                .addOnFailureListener(e -> fetchPlacesForLocation(CHICAGO_LAT, CHICAGO_LNG));
    }

    private void showErrorState(String message) {
        allPlaces = new ArrayList<>();
        placeAdapter.updatePlaces(allPlaces);
        txtEmptyState.setText(message);
        txtEmptyState.setVisibility(View.VISIBLE);
        rvPlaces.setVisibility(View.GONE);
    }

    private void fetchPlacesForLocation(double lat, double lng) {
        if (!ChicagoGeofence.isWithinChicago(lat, lng)) {
            showErrorState("Curiopath is not available in your area yet");
            return;
        }

        List<String> selectedNames = interestAdapter.getSelectedNames();
        if (selectedNames.isEmpty()) {
            allPlaces = new ArrayList<>();
            filterPlaces();
            return;
        }

        List<com.naomi.curiopath.model.Interest> selectedInterests = new ArrayList<>();
        for (String name : selectedNames) {
            com.naomi.curiopath.model.Interest interest = InterestCatalog.getInterestById(name);
            if (interest != null) {
                selectedInterests.add(interest);
            } else {
                selectedInterests.add(new com.naomi.curiopath.model.Interest(name, "📍"));
            }
        }

        PlacesRepository.fetchNearbyPlaces(getContext(), lat, lng, selectedInterests, new PlacesRepository.PlacesCallback() {
            @Override
            public void onSuccess(List<Place> places) {
                if (places != null) {
                    allPlaces = places;
                } else {
                    allPlaces = new ArrayList<>();
                }
                filterPlaces();
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Error fetching places: " + errorMessage);
                showErrorState(errorMessage);
            }
        });
    }

    private void filterPlaces() {
        List<String> selectedNames = interestAdapter.getSelectedNames();

        if (selectedNames.isEmpty()) {
            placeAdapter.updatePlaces(new ArrayList<>());
            txtEmptyState.setText("No interests selected. Please select at least one interest.");
            txtEmptyState.setVisibility(View.VISIBLE);
            rvPlaces.setVisibility(View.GONE);
            return;
        }

        double maxBudget = Double.MAX_VALUE;
        String budgetStr = edtBudget != null ? edtBudget.getText().toString().trim() : "";
        if (!budgetStr.isEmpty()) {
            try {
                maxBudget = Double.parseDouble(budgetStr);
            } catch (NumberFormatException ignored) {
            }
        }

        int maxTimeMinutes = Integer.MAX_VALUE;
        String hoursStr = edtTimeHours != null ? edtTimeHours.getText().toString().trim() : "";
        String minutesStr = edtTimeMinutes != null ? edtTimeMinutes.getText().toString().trim() : "";

        if (!hoursStr.isEmpty() || !minutesStr.isEmpty()) {
            int hours = 0;
            int minutes = 0;
            if (!hoursStr.isEmpty()) {
                try {
                    hours = Integer.parseInt(hoursStr);
                } catch (NumberFormatException ignored) {
                }
            }
            if (!minutesStr.isEmpty()) {
                try {
                    minutes = Integer.parseInt(minutesStr);
                } catch (NumberFormatException ignored) {
                }
            }
            int totalMinutes = (hours * 60) + minutes;
            if (totalMinutes > 0) {
                maxTimeMinutes = totalMinutes;
            }
        }

        List<Place> filteredPlaces = new ArrayList<>();
        if (allPlaces != null) {
            for (Place place : allPlaces) {
                boolean matchesCategory = false;
                for (String name : selectedNames) {
                    if (name.equalsIgnoreCase(place.getCategory())) {
                        matchesCategory = true;
                        break;
                    }
                }

                boolean matchesBudget = place.getMinCost() <= maxBudget;
                boolean matchesTime = place.getEstimatedDurationMinutes() <= maxTimeMinutes;

                if (matchesCategory && matchesBudget && matchesTime) {
                    filteredPlaces.add(place);
                }
            }
        }

        placeAdapter.updatePlaces(filteredPlaces);
        if (filteredPlaces.isEmpty()) {
            txtEmptyState.setText("No places match. Try selecting more interests, a higher budget or more time.");
            txtEmptyState.setVisibility(View.VISIBLE);
            rvPlaces.setVisibility(View.GONE);
        } else {
            txtEmptyState.setVisibility(View.GONE);
            rvPlaces.setVisibility(View.VISIBLE);
        }
    }
}
