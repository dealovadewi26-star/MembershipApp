package com.mobappdev.membershipapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EditText email = findViewById(R.id.txtEmail);
        EditText password = findViewById(R.id.txtPassword);

        findViewById(R.id.btnRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString();
            if (e.isEmpty() || p.isEmpty()) {
                toast("Input email and password");
                return;
            }
            FirebaseAuth.getInstance().signInWithEmailAndPassword(e, p)
                    .addOnSuccessListener(r -> openHome(r.getUser().getUid()))
                    .addOnFailureListener(ex -> toast("Login failed: " + ex.getMessage()));
        });
    }

    private void openHome(String uid) {
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        toast("User data not found");
                        return;
                    }
                    Class<?> target = "admin".equals(doc.getString("role"))
                            ? AdminActivity.class : CustomerActivity.class;
                    startActivity(new Intent(this, target));
                })
                .addOnFailureListener(ex -> toast(ex.getMessage()));
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}