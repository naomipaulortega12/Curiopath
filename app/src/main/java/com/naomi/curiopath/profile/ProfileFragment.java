package com.naomi.curiopath.profile;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.google.firebase.firestore.SetOptions;
import com.naomi.curiopath.R;
import com.naomi.curiopath.auth.Login;
import com.naomi.curiopath.itinerary.ItineraryManager;
import com.naomi.curiopath.model.CategoryConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private static final String TAG = "CURIOPATH_PROFILE";

    private LinearLayout layoutLoading, layoutContent;
    private TextView txtEmail;
    private EditText edtName;
    private Button btnSaveName, btnChangePassword, btnLogout, btnSaveDurations;
    private RecyclerView rvInterestsVisibility, rvDurationsConfig;

    private ProfileDurationAdapter profileDurationAdapter;

    private List<String> onboardingInterests = new ArrayList<>();
    private List<String> hiddenInterests = new ArrayList<>();
    private Map<String, Integer> activityDurations = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        layoutLoading = view.findViewById(R.id.layoutLoading);
        layoutContent = view.findViewById(R.id.layoutContent);
        txtEmail = view.findViewById(R.id.txtEmail);
        edtName = view.findViewById(R.id.edtName);
        btnSaveName = view.findViewById(R.id.btnSaveName);
        btnChangePassword = view.findViewById(R.id.btnChangePassword);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnSaveDurations = view.findViewById(R.id.btnSaveDurations);
        rvInterestsVisibility = view.findViewById(R.id.rvInterestsVisibility);
        rvDurationsConfig = view.findViewById(R.id.rvDurationsConfig);

        rvInterestsVisibility.setLayoutManager(new LinearLayoutManager(getContext()));
        rvInterestsVisibility.setNestedScrollingEnabled(false);

        rvDurationsConfig.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDurationsConfig.setNestedScrollingEnabled(false);

        loadProfileData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileData();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            loadProfileData();
        }
    }

    private void loadProfileData() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            showContentLoaded();
            return;
        }

        txtEmail.setText(user.getEmail() != null ? user.getEmail() : "");

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (!isAdded() || getView() == null) return;
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        if (name != null) {
                            edtName.setText(name);
                        } else if (user.getDisplayName() != null) {
                            edtName.setText(user.getDisplayName());
                        }

                        if (doc.contains("interests")) {
                            List<String> list = (List<String>) doc.get("interests");
                            if (list != null) onboardingInterests = list;
                        }

                        if (doc.contains("hiddenInterests")) {
                            List<String> list = (List<String>) doc.get("hiddenInterests");
                            if (list != null) hiddenInterests = list;
                        }

                        if (doc.contains("activityDurations")) {
                            Object rawObj = doc.get("activityDurations");
                            if (rawObj instanceof Map) {
                                Map<?, ?> rawMap = (Map<?, ?>) rawObj;
                                for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
                                    if (entry.getKey() instanceof String && entry.getValue() instanceof Number) {
                                        activityDurations.put((String) entry.getKey(), ((Number) entry.getValue()).intValue());
                                    }
                                }
                            }
                        }
                    }

                    setupAdapters();
                    setupListeners(user);
                    showContentLoaded();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load profile data: " + e.getMessage());
                    if (!isAdded() || getView() == null) return;
                    Toast.makeText(getContext(), "Could not load profile data", Toast.LENGTH_SHORT).show();
                    setupAdapters();
                    setupListeners(user);
                    showContentLoaded();
                });
    }

    private void showContentLoaded() {
        if (layoutLoading != null) layoutLoading.setVisibility(View.GONE);
        if (layoutContent != null) layoutContent.setVisibility(View.VISIBLE);
    }

    private void setupAdapters() {
        List<CategoryConstants.CategoryMeta> allCategories = CategoryConstants.getAllCategories();

        InterestVisibilityAdapter interestVisibilityAdapter = new InterestVisibilityAdapter(allCategories, onboardingInterests, hiddenInterests, (hiddenKeys, toggledItem, attemptedVisible) -> {
            hiddenInterests = hiddenKeys;
            saveHiddenInterestsToFirestore();
        });
        rvInterestsVisibility.setAdapter(interestVisibilityAdapter);

        profileDurationAdapter = new ProfileDurationAdapter(allCategories, activityDurations);
        rvDurationsConfig.setAdapter(profileDurationAdapter);
    }

    private void setupListeners(FirebaseUser user) {
        // Save Name
        btnSaveName.setOnClickListener(v -> {
            String newName = edtName.getText().toString().trim();
            if (newName.isEmpty()) {
                Toast.makeText(getContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSaveName.setEnabled(false);
            Map<String, Object> data = new HashMap<>();
            data.put("name", newName);

            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .set(data, SetOptions.merge())
                    .addOnSuccessListener(unused -> {
                        if (isAdded()) btnSaveName.setEnabled(true);
                        Toast.makeText(getContext(), "Name updated successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        if (isAdded()) btnSaveName.setEnabled(true);
                        Toast.makeText(getContext(), "Could not update name", Toast.LENGTH_SHORT).show();
                    });
        });

        // Change Password
        btnChangePassword.setOnClickListener(v -> {
            String email = user.getEmail();
            if (email == null || email.isEmpty()) {
                Toast.makeText(getContext(), "No email address found", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                    .addOnSuccessListener(unused -> Toast.makeText(getContext(), "Password reset email sent", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });

        // Log out
        btnLogout.setOnClickListener(v ->
            new AlertDialog.Builder(getContext())
                    .setTitle("Log out")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Log out", (dialog, which) -> {
                        ItineraryManager.getInstance().clear();
                        FirebaseAuth.getInstance().signOut();
                        Intent intent = new Intent(getContext(), Login.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show()
        );

        // Save Durations
        btnSaveDurations.setOnClickListener(v -> {
            btnSaveDurations.setEnabled(false);
            Map<String, Integer> newDurations = profileDurationAdapter.getAllActivityDurations();
            activityDurations = newDurations;

            Map<String, Object> data = new HashMap<>();
            data.put("activityDurations", newDurations);

            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .set(data, SetOptions.merge())
                    .addOnSuccessListener(unused -> {
                        if (isAdded()) btnSaveDurations.setEnabled(true);
                        Toast.makeText(getContext(), "Durations saved successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        if (isAdded()) btnSaveDurations.setEnabled(true);
                        Toast.makeText(getContext(), "Could not save durations", Toast.LENGTH_SHORT).show();
                    });
        });
    }

    private void saveHiddenInterestsToFirestore() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("hiddenInterests", hiddenInterests);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .set(data, SetOptions.merge())
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save hidden interests: " + e.getMessage());
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Could not update interest visibility", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
