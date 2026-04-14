package com.fintech.nova;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView; // Naya import
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;

public class AdminActivity extends AppCompatActivity {

    private TextView tvTotalUsersCount, tvTotalVolume;
    private RecyclerView rvAdminTransactions;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ImageView btnBack; // Custom Back Button declaration

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // 1. Initialize Firebase & Views
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        tvTotalUsersCount = findViewById(R.id.tvTotalUsersCount);
        tvTotalVolume = findViewById(R.id.tvTotalVolume);
        rvAdminTransactions = findViewById(R.id.rvAdminTransactions);

        // --- CUSTOM BACK ARROW LOGIC ---
        btnBack = findViewById(R.id.btnBack); // XML wali ID
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> onBackPressed());
        }

        // 2. Default ActionBar Back (Agar use kar rahi hain toh theek hai, warna custom kafi hai)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Admin Control");
        }

        // 3. Security Check & Data Loading
        checkAdminAccess();
    }

    private void checkAdminAccess() {
        String uid = mAuth.getUid();
        if (uid == null) { finish(); return; }

        db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String role = documentSnapshot.getString("role");
                if ("admin".equals(role)) {
                    loadAdminStats();
                } else {
                    Toast.makeText(this, "Access Denied!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } else {
                finish();
            }
        }).addOnFailureListener(e -> finish());
    }

    private void loadAdminStats() {
        // Fetch Total Users Count
        db.collection("users").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                int count = task.getResult().size();
                tvTotalUsersCount.setText(String.valueOf(count));
            }
        });

        // Fetch Global Transaction Volume
        db.collection("transactions").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                double totalAmount = 0;
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Double amount = document.getDouble("amount");
                    if (amount != null) totalAmount += amount;
                }
                tvTotalVolume.setText("PKR " + String.format("%,.0f", totalAmount));
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}