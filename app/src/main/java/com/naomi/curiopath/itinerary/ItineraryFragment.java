package com.naomi.curiopath.itinerary;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.naomi.curiopath.R;
import com.naomi.curiopath.home.Place;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ItineraryFragment extends Fragment implements ItineraryManager.OnItineraryChangedListener {

    private static final String TAG = "CURIOPATH_ITIN_FRAG";

    private TextView txtTotalCost, txtTotalTime, txtTimeHelper, txtBudgetWarning, txtEmptyCurrent, txtEmptySaved;
    private RecyclerView rvCurrentPlaces, rvSavedItineraries;
    private Button btnSaveItinerary, btnOpenRoute;

    private ItineraryPlaceAdapter currentPlacesAdapter;
    private SavedItineraryAdapter savedItinerariesAdapter;

    private final double userBudget = 100.0; // default budget in USD

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_itinerary, container, false);

        txtTotalCost = view.findViewById(R.id.txtTotalCost);
        txtTotalTime = view.findViewById(R.id.txtTotalTime);
        txtTimeHelper = view.findViewById(R.id.txtTimeHelper);
        txtBudgetWarning = view.findViewById(R.id.txtBudgetWarning);
        txtEmptyCurrent = view.findViewById(R.id.txtEmptyCurrent);
        txtEmptySaved = view.findViewById(R.id.txtEmptySaved);
        rvCurrentPlaces = view.findViewById(R.id.rvCurrentPlaces);
        rvSavedItineraries = view.findViewById(R.id.rvSavedItineraries);
        btnSaveItinerary = view.findViewById(R.id.btnSaveItinerary);
        btnOpenRoute = view.findViewById(R.id.btnOpenRoute);

        // Setup Current Places RecyclerView
        currentPlacesAdapter = new ItineraryPlaceAdapter();
        rvCurrentPlaces.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCurrentPlaces.setNestedScrollingEnabled(false);
        rvCurrentPlaces.setAdapter(currentPlacesAdapter);

        // Setup Saved Itineraries RecyclerView
        savedItinerariesAdapter = new SavedItineraryAdapter(new SavedItineraryAdapter.SavedItineraryListener() {
            @Override
            public void onOpen(Itinerary itinerary) {
                ItineraryManager.getInstance().setCurrentPlaces(itinerary.getPlaces());
                Toast.makeText(getContext(), "Opened '" + itinerary.getName() + "'", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onRename(Itinerary itinerary) {
                promptRenameItinerary(itinerary);
            }

            @Override
            public void onDelete(Itinerary itinerary) {
                ItineraryRepository.deleteItinerary(itinerary.getId(), new ItineraryRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(getContext(), "Itinerary deleted", Toast.LENGTH_SHORT).show();
                        loadSavedItineraries();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(getContext(), "Could not delete itinerary", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        rvSavedItineraries.setLayoutManager(new LinearLayoutManager(getContext()));
        rvSavedItineraries.setNestedScrollingEnabled(false);
        rvSavedItineraries.setAdapter(savedItinerariesAdapter);

        btnSaveItinerary.setOnClickListener(v -> promptSaveItinerary());
        btnOpenRoute.setOnClickListener(v -> openGoogleMapsRoute());

        loadUserBudget();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        ItineraryManager.getInstance().setListener(this);
        recomputeAndRefreshUI();
        loadSavedItineraries();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            ItineraryManager.getInstance().setListener(this);
            recomputeAndRefreshUI();
            loadSavedItineraries();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        ItineraryManager.getInstance().setListener(null);
    }

    @Override
    public void onItineraryChanged() {
        recomputeAndRefreshUI();
    }

    private void loadUserBudget() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (isAdded()) recomputeAndRefreshUI();
                    });
        }
    }

    private void recomputeAndRefreshUI() {
        if (!isAdded() || getView() == null) return;
        List<Place> places = ItineraryManager.getInstance().getCurrentPlaces();
        currentPlacesAdapter.setPlaces(places);

        if (places.isEmpty()) {
            txtEmptyCurrent.setVisibility(View.VISIBLE);
            rvCurrentPlaces.setVisibility(View.GONE);
            txtTotalCost.setText("Estimated total: $0");
            txtTotalTime.setText("Estimated total time: ~0 min");
            txtTimeHelper.setVisibility(View.GONE);
            txtBudgetWarning.setVisibility(View.GONE);
            return;
        }

        txtEmptyCurrent.setVisibility(View.GONE);
        rvCurrentPlaces.setVisibility(View.VISIBLE);
        txtTimeHelper.setVisibility(View.VISIBLE);

        double totalMin = 0.0;
        double totalMax = 0.0;
        int totalVisit = 0;

        for (Place p : places) {
            totalMin += p.getMinCost();
            totalMax += p.getMaxCost();
            totalVisit += p.getEstimatedDurationMinutes();
        }

        int walkingTime = DistanceCalculator.calculateWalkingTimeMinutes(places);
        int totalTime = totalVisit + walkingTime;

        String costStr;
        if (totalMin == totalMax) {
            costStr = String.format(Locale.US, "$%.0f", totalMin);
        } else {
            costStr = String.format(Locale.US, "$%.0f–$%.0f", totalMin, totalMax);
        }
        txtTotalCost.setText("Estimated total: " + costStr);
        txtTotalTime.setText("Estimated total time: ~" + formatDuration(totalTime));

        if (totalMax > userBudget) {
            txtBudgetWarning.setVisibility(View.VISIBLE);
        } else {
            txtBudgetWarning.setVisibility(View.GONE);
        }
    }

    private void openGoogleMapsRoute() {
        List<Place> places = ItineraryManager.getInstance().getCurrentPlaces();
        if (places == null || places.size() < 2) {
            Toast.makeText(getContext(), "Add at least 2 places to see a route", Toast.LENGTH_SHORT).show();
            return;
        }

        Place originPlace = places.get(0);
        Place destPlace = places.get(places.size() - 1);

        String origin = originPlace.getLatitude() + "," + originPlace.getLongitude();
        String destination = destPlace.getLatitude() + "," + destPlace.getLongitude();

        StringBuilder waypointsBuilder = new StringBuilder();
        if (places.size() > 2) {
            List<Place> intermediate = places.subList(1, places.size() - 1);
            if (intermediate.size() > 9) {
                Toast.makeText(getContext(), "Google Maps supports up to 9 intermediate stops. Showing the first 9.", Toast.LENGTH_LONG).show();
                intermediate = intermediate.subList(0, 9);
            }
            for (int i = 0; i < intermediate.size(); i++) {
                Place p = intermediate.get(i);
                if (i > 0) {
                    waypointsBuilder.append("%7C");
                }
                waypointsBuilder.append(p.getLatitude()).append(",").append(p.getLongitude());
            }
        }

        String url = "https://www.google.com/maps/dir/?api=1&origin=" + origin +
                "&destination=" + destination +
                (waypointsBuilder.length() > 0 ? "&waypoints=" + waypointsBuilder.toString() : "") +
                "&travelmode=walking";

        if (url.length() > 2048) {
            Toast.makeText(getContext(), "Route URL is too long for Google Maps", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "Could not open Google Maps", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadSavedItineraries() {
        ItineraryRepository.loadItineraries(new ItineraryRepository.ItineraryListCallback() {
            @Override
            public void onItinerariesLoaded(List<Itinerary> itineraries) {
                if (!isAdded() || savedItinerariesAdapter == null || txtEmptySaved == null || rvSavedItineraries == null) return;
                List<Itinerary> list = itineraries != null ? itineraries : new ArrayList<>();
                savedItinerariesAdapter.setItineraries(list);
                if (list.isEmpty()) {
                    txtEmptySaved.setVisibility(View.VISIBLE);
                    rvSavedItineraries.setVisibility(View.GONE);
                } else {
                    txtEmptySaved.setVisibility(View.GONE);
                    rvSavedItineraries.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to load saved itineraries: " + error);
                if (!isAdded() || savedItinerariesAdapter == null || txtEmptySaved == null || rvSavedItineraries == null) return;
                txtEmptySaved.setVisibility(View.VISIBLE);
                rvSavedItineraries.setVisibility(View.GONE);
            }
        });
    }

    private void promptSaveItinerary() {
        List<Place> places = ItineraryManager.getInstance().getCurrentPlaces();
        if (places.isEmpty()) {
            Toast.makeText(getContext(), "Add places to your itinerary before saving", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Save Itinerary");

        final EditText input = new EditText(getContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint("Enter itinerary name (e.g. Weekend in Loop)");
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) {
                name = "My Itinerary";
            }
            ItineraryRepository.saveItinerary(null, name, places, new ItineraryRepository.ActionCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(getContext(), "Itinerary saved successfully!", Toast.LENGTH_SHORT).show();
                    loadSavedItineraries();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(getContext(), "Could not save itinerary: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void promptRenameItinerary(Itinerary itinerary) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Rename Itinerary");

        final EditText input = new EditText(getContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(itinerary.getName());
        builder.setView(input);

        builder.setPositiveButton("Rename", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                ItineraryRepository.renameItinerary(itinerary.getId(), newName, new ItineraryRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(getContext(), "Itinerary renamed", Toast.LENGTH_SHORT).show();
                        loadSavedItineraries();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(getContext(), "Could not rename", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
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

    // --- Adapters ---

    private static class ItineraryPlaceAdapter extends RecyclerView.Adapter<ItineraryPlaceAdapter.ViewHolder> {
        private final List<Place> places = new ArrayList<>();

        public void setPlaces(List<Place> newPlaces) {
            places.clear();
            if (newPlaces != null) places.addAll(newPlaces);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_itinerary_place, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Place place = places.get(position);
            holder.txtName.setText(place.getName());

            String costStr = (place.getMinCost() == place.getMaxCost())
                    ? String.format(Locale.US, "$%.0f", place.getMinCost())
                    : String.format(Locale.US, "$%.0f–$%.0f", place.getMinCost(), place.getMaxCost());
            holder.txtDetails.setText("Cost: " + costStr + " • " + place.getEstimatedDurationMinutes() + " min");

            holder.btnUp.setOnClickListener(v -> ItineraryManager.getInstance().movePlaceUp(position));
            holder.btnDown.setOnClickListener(v -> ItineraryManager.getInstance().movePlaceDown(position));
            holder.btnRemove.setOnClickListener(v -> ItineraryManager.getInstance().removePlace(place.getId()));
        }

        @Override
        public int getItemCount() {
            return places.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtName, txtDetails;
            ImageView btnUp, btnDown, btnRemove;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                txtName = itemView.findViewById(R.id.txtName);
                txtDetails = itemView.findViewById(R.id.txtDetails);
                btnUp = itemView.findViewById(R.id.btnUp);
                btnDown = itemView.findViewById(R.id.btnDown);
                btnRemove = itemView.findViewById(R.id.btnRemove);
            }
        }
    }

    private static class SavedItineraryAdapter extends RecyclerView.Adapter<SavedItineraryAdapter.ViewHolder> {
        private final List<Itinerary> itineraries = new ArrayList<>();
        private final SavedItineraryListener listener;

        public interface SavedItineraryListener {
            void onOpen(Itinerary itinerary);
            void onRename(Itinerary itinerary);
            void onDelete(Itinerary itinerary);
        }

        public SavedItineraryAdapter(SavedItineraryListener listener) {
            this.listener = listener;
        }

        public void setItineraries(List<Itinerary> list) {
            itineraries.clear();
            if (list != null) itineraries.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_saved_itinerary, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Itinerary itin = itineraries.get(position);
            holder.txtName.setText(itin.getName());

            int count = itin.getPlaces() != null ? itin.getPlaces().size() : 0;
            String costStr = String.format(Locale.US, "$%.0f–$%.0f", itin.getTotalMinCost(), itin.getTotalMaxCost());
            holder.txtSummary.setText(count + " places • " + costStr + " • ~" + formatDurationStatic(itin.getTotalTimeMinutes()));

            holder.btnOpen.setOnClickListener(v -> {
                if (listener != null) listener.onOpen(itin);
            });
            holder.btnRename.setOnClickListener(v -> {
                if (listener != null) listener.onRename(itin);
            });
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(itin);
            });
        }

        @Override
        public int getItemCount() {
            return itineraries.size();
        }

        private static String formatDurationStatic(int minutes) {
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

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtName, txtSummary;
            Button btnOpen;
            ImageView btnRename, btnDelete;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                txtName = itemView.findViewById(R.id.txtName);
                txtSummary = itemView.findViewById(R.id.txtSummary);
                btnOpen = itemView.findViewById(R.id.btnOpen);
                btnRename = itemView.findViewById(R.id.btnRename);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}
