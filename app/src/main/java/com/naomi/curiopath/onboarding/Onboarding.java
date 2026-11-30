package com.naomi.curiopath.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.naomi.curiopath.MainActivity;
import com.naomi.curiopath.home.HomeFragment;
import com.naomi.curiopath.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Onboarding extends AppCompatActivity {
    private static final int MIN_INTERESTS = 3;

    private InterestAdapter adapter;
    private Button btnContinue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onboarding);

        btnContinue = findViewById(R.id.btnContinue);
        RecyclerView rvInterests = findViewById(R.id.rvInterests);

        //Build the list of interests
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

        //Grid with 3 columns
        adapter = new InterestAdapter(interests);
        rvInterests.setLayoutManager(new GridLayoutManager(this, 3));
        rvInterests.setAdapter(adapter);

        btnContinue.setOnClickListener(v -> saveInterests());

        //System bars + the 28dp margin
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int extra = (int) (28 * getResources().getDisplayMetrics().density);
            v.setPadding(
                    systemBars.left + extra,
                    systemBars.top + extra,
                    systemBars.right + extra,
                    systemBars.bottom + extra);
            return insets;
        });
    }

    private void saveInterests() {
        List<String> selected = adapter.getSelectedNames();

        //Validate the minimum
        if (selected.size() < MIN_INTERESTS) {
            Toast.makeText(this, "Pick at least " + MIN_INTERESTS + " interests",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        btnContinue.setEnabled(false);

        //Save interests and mark onboarding as completed
        Map<String, Object> data = new HashMap<>();
        data.put("interests", selected);
        data.put("onboardingCompleted", true);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    Log.d("CURIOPATH", "Interests saved: " + selected);
                    Intent intent = new Intent(Onboarding.this, MainActivity.class);                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    btnContinue.setEnabled(true);
                    Log.e("CURIOPATH", "Save interests failed: " + e);
                    Toast.makeText(Onboarding.this, "Could not save your interests",
                            Toast.LENGTH_LONG).show();
                });
    }
}