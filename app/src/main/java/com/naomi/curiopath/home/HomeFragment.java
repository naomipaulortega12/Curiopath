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
import com.naomi.curiopath.model.InterestCatalog;
import com.naomi.curiopath.onboarding.Interest;
import com.naomi.curiopath.onboarding.InterestAdapter;

import java.util.ArrayList;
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

        // Set up Interests RecyclerView (2-column grid with horizontal compact cards)
        List<Interest> interests = new ArrayList<>();
        interests.add(new Interest("Cafés", "☕"));
        interests.add(new Interest("Food", "🍽️"));
        interests.add(new Interest("Books", "📚"));
        interests.add(new Interest("Museums", "🏛️"));
        interests.add(new Interest("Nature", "🌿"));
        interests.add(new Interest("Shopping", "🛍️"));
        interests.add(new Interest("Arts", "🎨"));
        interests.add(new Interest("Entertainment", "🎬"));
        interests.add(new Interest("Nightlife", "🍸"));
        interests.add(new Interest("Wellness", "🧘"));
        interests.add(new Interest("History", "🏰"));
        interests.add(new Interest("Activities", "🎯"));

        interestAdapter = new InterestAdapter(interests, InterestAdapter.LayoutMode.HORIZONTAL);
        rvInterests.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvInterests.setNestedScrollingEnabled(false);
        rvInterests.setAdapter(interestAdapter);

        // Set up Places RecyclerView
        allPlaces = new ArrayList<>();
        placeAdapter = new PlaceAdapter(new ArrayList<>());
        rvPlaces.setLayoutManager(new LinearLayoutManager(getContext()));
        rvPlaces.setNestedScrollingEnabled(false);
        rvPlaces.setAdapter(placeAdapter);

        // Load favorite IDs once into a Set<String> and load user interests from Firestore
        loadFavoritesAndInterests();

        // Listener for Find Places button
        btnFindPlaces.setOnClickListener(v -> getUserLocationAndFetchPlaces());

        return view;
    }

    private void loadFavoritesAndInterests() {
        FavoritesRepository.loadFavoriteIds(new FavoritesRepository.FavoritesCallback() {
            @Override
            public void onFavoritesLoaded(Set<String> favoriteIds) {
                if (favoriteIds != null) {
                    placeAdapter.setFavoriteIds(favoriteIds);
                }
                loadUserInterestsFromFirestore();
            }

            @Override
            public void onError(String error) {
                loadUserInterestsFromFirestore();
            }
        });
    }

    private void loadUserInterestsFromFirestore() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists() && doc.contains("interests")) {
                            List<String> savedInterests = (List<String>) doc.get("interests");
                            if (savedInterests != null && !savedInterests.isEmpty()) {
                                interestAdapter.setSelectedInterests(savedInterests);
                            }
                        }
                        getUserLocationAndFetchPlaces();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error loading user interests: " + e);
                        getUserLocationAndFetchPlaces();
                    });
        } else {
            getUserLocationAndFetchPlaces();
        }
    }

    @SuppressLint("MissingPermission")
    private void getUserLocationAndFetchPlaces() {
        if (getContext() == null) {
            fetchPlacesForLocation(CHICAGO_LAT, CHICAGO_LNG);
            return;
        }

        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request permissions in background, but fall back to Chicago default location so UI is not blocked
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
        // Pilot city check: Chicago area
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

        // Build list of selected Interest objects for PlacesRepository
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

        // If no interest is selected, no places are shown
        if (selectedNames.isEmpty()) {
            placeAdapter.updatePlaces(new ArrayList<>());
            txtEmptyState.setText("No interests selected. Please select at least one interest.");
            txtEmptyState.setVisibility(View.VISIBLE);
            rvPlaces.setVisibility(View.GONE);
            return;
        }

        // 1. Budget Filter in USD
        double maxBudget = Double.MAX_VALUE;
        String budgetStr = edtBudget != null ? edtBudget.getText().toString().trim() : "";
        if (!budgetStr.isEmpty()) {
            try {
                maxBudget = Double.parseDouble(budgetStr);
            } catch (NumberFormatException ignored) {
            }
        }

        // 2. Available Time Filter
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

        // 3. Filter Places (A place is shown only if its minimum estimated cost fits the user's budget and its visit time fits the available time)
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

        // 4. Update UI & Empty State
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
