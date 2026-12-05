package com.naomi.curiopath.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.naomi.curiopath.MainActivity;
import com.naomi.curiopath.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Onboarding extends AppCompatActivity {
    private static final int MIN_INTERESTS = 3;
    private static final String TAG = "CURIOPATH_ONBOARDING";

    private enum Step {
        INTERESTS,
        DURATIONS
    }

    private Step currentStep = Step.INTERESTS;
    private InterestAdapter interestAdapter;
    private DurationConfigAdapter durationAdapter;
    private List<String> selectedInterestNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        showInterestsStep();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentStep == Step.DURATIONS) {
                    showInterestsStep();
                } else {
                    finish();
                }
            }
        });
    }

    private void showInterestsStep() {
        currentStep = Step.INTERESTS;
        setContentView(R.layout.activity_onboarding);

        Button btnContinue = findViewById(R.id.btnContinue);
        RecyclerView rvInterests = findViewById(R.id.rvInterests);

        // Build the list of interests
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

        interestAdapter = new InterestAdapter(interests);
        // Restore previous selections if returning from Step 2 via back navigation
        if (!selectedInterestNames.isEmpty()) {
            interestAdapter.setSelectedInterests(selectedInterestNames);
        }

        rvInterests.setLayoutManager(new GridLayoutManager(this, 3));
        rvInterests.setAdapter(interestAdapter);

        btnContinue.setOnClickListener(v -> {
            selectedInterestNames = interestAdapter.getSelectedNames();
            if (selectedInterestNames.size() < MIN_INTERESTS) {
                Toast.makeText(this, "Pick at least " + MIN_INTERESTS + " interests",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            showDurationsStep();
        });

        applySystemInsets(findViewById(R.id.main), btnContinue);
    }

    private void showDurationsStep() {
        currentStep = Step.DURATIONS;
        setContentView(R.layout.activity_onboarding_durations);

        Button btnFinish = findViewById(R.id.btnFinish);
        RecyclerView rvDurations = findViewById(R.id.rvDurations);

        durationAdapter = new DurationConfigAdapter(selectedInterestNames);
        rvDurations.setLayoutManager(new LinearLayoutManager(this));
        rvDurations.setAdapter(durationAdapter);

        btnFinish.setOnClickListener(v -> saveOnboardingDataAndFinish(btnFinish));

        applySystemInsets(findViewById(R.id.main), btnFinish);
    }

    private void saveOnboardingDataAndFinish(Button btnFinish) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        btnFinish.setEnabled(false);

        // Get all activity durations (user selected choices for chosen interests, defaults for the rest)
        Map<String, Integer> activityDurations = durationAdapter.getAllActivityDurations();

        // Single merge update to Firestore under users/{uid}
        Map<String, Object> data = new HashMap<>();
        data.put("interests", selectedInterestNames);
        data.put("activityDurations", activityDurations);
        data.put("onboardingCompleted", true);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "Onboarding completed successfully. Interests: " + selectedInterestNames + ", Durations: " + activityDurations);
                    Intent intent = new Intent(Onboarding.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    btnFinish.setEnabled(true);
                    Log.e(TAG, "Save onboarding failed: " + e);
                    Toast.makeText(Onboarding.this, "Could not save your preferences",
                            Toast.LENGTH_LONG).show();
                });
    }

    private void applySystemInsets(View rootView, Button bottomButton) {
        if (rootView == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int extra = (int) (24 * getResources().getDisplayMetrics().density);
            v.setPadding(
                    systemBars.left + extra,
                    systemBars.top + extra,
                    systemBars.right + extra,
                    extra);

            if (bottomButton != null) {
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) bottomButton.getLayoutParams();
                // Add systemBars.bottom plus extra padding so the button clears the navigation bar completely
                params.bottomMargin = systemBars.bottom + (int) (12 * getResources().getDisplayMetrics().density);
                bottomButton.setLayoutParams(params);
            }
            return insets;
        });
    }
}
