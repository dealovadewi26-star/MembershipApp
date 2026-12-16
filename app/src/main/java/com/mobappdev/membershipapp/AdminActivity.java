package com.mobappdev.membershipapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.HashMap;
import java.util.Map;

public class AdminActivity extends AppCompatActivity {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        EditText type = findViewById(R.id.txtType);
        EditText benefit = findViewById(R.id.txtBenefit);
        EditText discount = findViewById(R.id.txtDiscount);
        ListView list = findViewById(R.id.listMembership);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        list.setAdapter(adapter);

        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            String t = type.getText().toString().trim();
            String b = benefit.getText().toString().trim();
            int disc;
            try {
                disc = Integer.parseInt(discount.getText().toString().trim());
            } catch (NumberFormatException ex) {
                disc = -1;
            }
            if (t.isEmpty() || t.contains("/") || b.isEmpty() || disc < 0 || disc > 100) {
                toast("Check type, benefit and discount (0-100)");
                return;
            }
            Map<String, Object> m = new HashMap<>();
            m.put("type", t);
            m.put("benefit", b);
            m.put("discount", disc);
            db.collection("memberships").document(t).set(m)
                    .addOnSuccessListener(x -> {
                        toast("Membership saved");
                        type.setText("");
                        benefit.setText("");
                        discount.setText("");
                        loadMemberships();
                    })
                    .addOnFailureListener(ex -> toast(ex.getMessage()));
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            finish();
        });

        loadMemberships();
    }

    private void loadMemberships() {
        db.collection("memberships").get()
                .addOnSuccessListener(result -> {
                    adapter.clear();
                    for (QueryDocumentSnapshot d : result) {
                        adapter.add(d.getId() + " - " + d.getLong("discount") + "%\n"
                                + d.getString("benefit"));
                    }
                })
                .addOnFailureListener(ex -> toast(ex.getMessage()));
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}