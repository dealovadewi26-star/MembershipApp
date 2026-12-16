package com.mobappdev.membershipapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    private static final String NONE = "Non Membership";
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        EditText name = findViewById(R.id.txtName);
        EditText email = findViewById(R.id.txtEmail);
        EditText password = findViewById(R.id.txtPassword);
        RadioGroup roles = findViewById(R.id.groupRole);
        Spinner spinner = findViewById(R.id.spinnerMembership);

        List<String> types = new ArrayList<>();
        types.add(NONE);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, types);
        spinner.setAdapter(adapter);
        db.collection("memberships").get().addOnSuccessListener(result -> {
            for (QueryDocumentSnapshot d : result) types.add(d.getId());
            adapter.notifyDataSetChanged();
        });

        roles.setOnCheckedChangeListener((g, id) ->
                spinner.setVisibility(id == R.id.radioAdmin ? View.GONE : View.VISIBLE));

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            String e = email.getText().toString().trim();
            String p = password.getText().toString();
            if (n.isEmpty() || e.isEmpty() || p.length() < 6) {
                toast("Fill all fields, password min 6 characters");
                return;
            }
            boolean admin = roles.getCheckedRadioButtonId() == R.id.radioAdmin;
            v.setEnabled(false);
            FirebaseAuth auth = FirebaseAuth.getInstance();
            auth.createUserWithEmailAndPassword(e, p)
                    .addOnSuccessListener(r -> {
                        Map<String, Object> user = new HashMap<>();
                        user.put("name", n);
                        user.put("email", e);
                        user.put("role", admin ? "admin" : "customer");
                        user.put("membership", admin ? NONE : spinner.getSelectedItem().toString());
                        db.collection("users").document(r.getUser().getUid()).set(user)
                                .addOnSuccessListener(x -> {
                                    auth.signOut();
                                    toast("Register success, please login");
                                    finish();
                                })
                                .addOnFailureListener(ex -> {
                                    v.setEnabled(true);
                                    toast("Save failed: " + ex.getMessage());
                                });
                    })
                    .addOnFailureListener(ex -> {
                        v.setEnabled(true);
                        toast("Register failed: " + ex.getMessage());
                    });
        });
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}