package com.naomi.curiopath.auth;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.naomi.curiopath.MainActivity;
import com.naomi.curiopath.home.HomeFragment;
import com.naomi.curiopath.onboarding.Onboarding;
import com.naomi.curiopath.R;

public class Login extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private Button btnLogin;
    private TextView txtGoRegister, txtForgotPassword;
    private EditText edtEmail, edtPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        //Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        //Find view by Id
        btnLogin = findViewById(R.id.btnLogin);
        txtGoRegister = findViewById(R.id.txtGoRegister);
        txtForgotPassword = findViewById(R.id.txtForgotPassword);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);

        btnLogin.setOnClickListener(view -> signIn());
        txtGoRegister.setOnClickListener(view ->
                startActivity(new Intent(this, Register.class)));
        txtForgotPassword.setOnClickListener(v -> resetPassword());


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int extra = (int) (28 * getResources().getDisplayMetrics().density); // 28dp a píxeles
            v.setPadding(
                    systemBars.left + extra,
                    systemBars.top + extra,
                    systemBars.right + extra,
                    systemBars.bottom + extra);
            return insets;
        });
    }

    private void signIn() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d("CURIOPATH", "Login OK");
                        checkOnboarding();
                    } else {
                        Toast.makeText(Login.this, "Incorrect email or password", Toast.LENGTH_SHORT).show();
                        Log.e("CURIOPATH", "Sign-in failed: " + task.getException());
                    }
                });
    }

    private void resetPassword() {
        String email = edtEmail.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, "Enter your email first", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(Login.this, "Reset email sent", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(Login.this, "Failed: " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkOnboarding() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        //Read onboardingCompleted from Firestore to decide the next screen
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    Boolean done = doc.getBoolean("onboardingCompleted");
                    Class<?> target = (done != null && done) ? MainActivity.class : Onboarding.class;                    startActivity(new Intent(Login.this, target));
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e("CURIOPATH", "Could not read profile: " + e);
                    Toast.makeText(Login.this, "Could not load your profile", Toast.LENGTH_LONG).show();
                });
    }
}