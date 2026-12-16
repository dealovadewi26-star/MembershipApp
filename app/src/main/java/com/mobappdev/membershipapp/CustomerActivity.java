package com.mobappdev.membershipapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CustomerActivity extends AppCompatActivity {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private TextView profile;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer);
        profile = findViewById(R.id.txtProfile);
        ListView list = findViewById(R.id.listProduct);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        list.setAdapter(adapter);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            finish();
        });

        seedProducts();
        loadProfile();
    }

    private void seedProducts() {
        addProduct("p1", "Espresso", 18000);
        addProduct("p2", "Americano", 22000);
        addProduct("p3", "Cappuccino", 28000);
        addProduct("p4", "Caffe Latte", 30000);
    }

    private void addProduct(String id, String name, int price) {
        Map<String, Object> p = new HashMap<>();
        p.put("name", name);
        p.put("price", price);
        db.collection("products").document(id).set(p);
    }

    private void loadProfile() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("users").document(uid).get().addOnSuccessListener(user -> {
            String type = user.getString("membership");
            String info = "Name: " + user.getString("name")
                    + "\nEmail: " + user.getString("email")
                    + "\nMembership: " + type;
            db.collection("memberships").document(type).get()
                    .addOnSuccessListener(m -> {
                        long discount = 0;
                        if (m.exists()) {
                            discount = m.getLong("discount");
                            profile.setText(info + "\nBenefit: " + m.getString("benefit")
                                    + "\nDiscount: " + discount + "%");
                        } else {
                            profile.setText(info);
                        }
                        loadProducts(m.exists(), discount);
                    })
                    .addOnFailureListener(ex -> toast(ex.getMessage()));
        }).addOnFailureListener(ex -> toast(ex.getMessage()));
    }

    private void loadProducts(boolean member, long discount) {
        db.collection("products").get()
                .addOnSuccessListener(result -> {
                    adapter.clear();
                    for (QueryDocumentSnapshot d : result) {
                        double price = d.getDouble("price");
                        String row = d.getString("name") + "\nNormal price: " + rupiah(price);
                        if (member) {
                            row += "\nMember price: " + rupiah(price * (100 - discount) / 100);
                        }
                        adapter.add(row);
                    }
                })
                .addOnFailureListener(ex -> toast(ex.getMessage()));
    }

    private String rupiah(double value) {
        return String.format(new Locale("id", "ID"), "Rp %,.0f", value);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}