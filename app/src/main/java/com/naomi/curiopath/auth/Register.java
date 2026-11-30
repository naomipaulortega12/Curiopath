package com.naomi.curiopath.auth;

import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.naomi.curiopath.onboarding.Onboarding;
import com.naomi.curiopath.R;

import java.util.HashMap;
import java.util.Map;

import android.content.Intent;

public class Register extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private EditText edtName, edtEmail, edtPassword, edtConfirmPassword;
    private Button btnRegister;
    private TextView txtGoLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        //Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        //Find views by id
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        txtGoLogin = findViewById(R.id.txtGoLogin);

        //Click listeners
        btnRegister.setOnClickListener(v -> registerUser());
        txtGoLogin.setOnClickListener(v -> finish()); //Go back to Login

        //Only system bars here: the 28dp margin is already in the XML
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void registerUser() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String confirm = edtConfirmPassword.getText().toString().trim();

        //Validate empty fields
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        //Validate email format
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Invalid email");
            return;
        }

        //Firebase requires at least 6 characters
        if (password.length() < 6) {
            edtPassword.setError("Minimum 6 characters");
            return;
        }

        //Both passwords must match
        if (!password.equals(confirm)) {
            edtConfirmPassword.setError("Passwords do not match");
            return;
        }

        //Disable the button to avoid double clicks
        btnRegister.setEnabled(false);

        //Create the account in Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        saveUserProfile(name, email);
                    } else {
                        btnRegister.setEnabled(true);
                        Log.e("CURIOPATH", "Register failed: " + task.getException());
                        Toast.makeText(Register.this,
                                "Could not create account. Is the email already in use?",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUserProfile(String name, String email) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        //Basic profile data. onboardingCompleted decides if the user sees Onboarding
        Map<String, Object> profile = new HashMap<>();
        profile.put("name", name);
        profile.put("email", email);
        profile.put("onboardingCompleted", false);

        Log.d("CURIOPATH", "Saving profile for uid: " + user.getUid());

        //Save the profile in Firestore under users/{uid}
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .set(profile)
                .addOnSuccessListener(unused -> {
                    Log.d("CURIOPATH", "Profile saved");
                    //Go straight to Onboarding
                    Intent intent = new Intent(Register.this, Onboarding.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);
                    Log.e("CURIOPATH", "Save profile failed: " + e);
                    Toast.makeText(Register.this, "Account created, but profile was not saved",
                            Toast.LENGTH_LONG).show();
                });
    }
}