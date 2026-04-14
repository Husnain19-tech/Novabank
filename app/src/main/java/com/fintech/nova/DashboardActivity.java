package com.fintech.nova;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.airbnb.lottie.LottieAnimationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;

public class DashboardActivity extends AppCompatActivity {

    private WalletViewModel viewModel;
    private TransactionAdapter adapter;
    private TextView tvBalance, tvUserName;
    private ImageView ivToggleBalance, ivLogout;
    private LottieAnimationView loader;
    private RecyclerView rvTransactions;
    private Button btnAdminPanel;
    private boolean isBalanceVisible = true;
    private Double currentRawBalance = 0.0;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = FirebaseFirestore.getInstance();

        // 1. Views Initialize
        tvBalance = findViewById(R.id.tvBalance);
        tvUserName = findViewById(R.id.tvUserName);
        ivToggleBalance = findViewById(R.id.ivToggleBalance);
        ivLogout = findViewById(R.id.ivLogout);
        btnAdminPanel = findViewById(R.id.btn_admin_panel);
        loader = findViewById(R.id.loaderAnimation);

        // RecyclerView Setup
        rvTransactions = findViewById(R.id.rvTransactions);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(new ArrayList<>());
        rvTransactions.setAdapter(adapter);

        // 2. ViewModel Setup
        viewModel = new ViewModelProvider(this).get(WalletViewModel.class);

        // 3. Security Check (Admin Role)
        checkAdminRole();

        // 4. Observation & Actions
        observeViewModel();
        setupClickListeners();
    }

    private void checkAdminRole() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String role = documentSnapshot.getString("role");
                    if ("admin".equals(role)) {
                        btnAdminPanel.setVisibility(View.VISIBLE);
                    } else {
                        btnAdminPanel.setVisibility(View.GONE);
                    }
                }
            });
        }
    }

    private void observeViewModel() {
        viewModel.getUserName().observe(this, name -> {
            if (name != null) tvUserName.setText("Hi, " + name);
        });

        viewModel.getBalance().observe(this, balance -> {
            currentRawBalance = balance != null ? balance : 0.0;
            updateBalanceUI();
        });

        viewModel.getTransactions().observe(this, list -> {
            if (list != null) {
                adapter = new TransactionAdapter(list);
                rvTransactions.setAdapter(adapter);
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            if (loader != null) {
                if (isLoading) {
                    loader.setVisibility(View.VISIBLE);
                    loader.playAnimation();
                    rvTransactions.setAlpha(0.5f);
                } else {
                    loader.setVisibility(View.GONE);
                    loader.cancelAnimation();
                    rvTransactions.setAlpha(1.0f);
                }
            }
        });
    }

    private void setupClickListeners() {
        // Admin Panel Navigation
        btnAdminPanel.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, AdminActivity.class));
        });

        // Hide/Show Balance Toggle
        ivToggleBalance.setOnClickListener(v -> {
            isBalanceVisible = !isBalanceVisible;
            updateBalanceUI();
            ivToggleBalance.setImageResource(isBalanceVisible ?
                    R.drawable.ic_eye_open : R.drawable.ic_eye_closed);
        });

        // Logout Logic
        ivLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Send Money - Zero Balance Check
        findViewById(R.id.btnSend).setOnClickListener(v -> {
            if (currentRawBalance != null && currentRawBalance > 0) {
                startActivity(new Intent(DashboardActivity.this, SendMoneyActivity.class));
            } else {
                Toast.makeText(this, "Balance zero ha! Pehle paise add karein.", Toast.LENGTH_SHORT).show();
            }
        });

        // QR Scanner - Zero Balance Check
        findViewById(R.id.btnScan).setOnClickListener(v -> {
            if (currentRawBalance != null && currentRawBalance > 0) {
                startActivity(new Intent(DashboardActivity.this, QRScannerActivity.class));
            } else {
                Toast.makeText(this, "Balance zero ha! Aap scan nahi kar sakte.", Toast.LENGTH_SHORT).show();
            }
        });

        // Receive Money
        View btnReceive = findViewById(R.id.btnReceive);
        if (btnReceive != null) {
            btnReceive.setOnClickListener(v -> {
                startActivity(new Intent(DashboardActivity.this, ReceiveMoneyActivity.class));
            });
        }
    }

    private void updateBalanceUI() {
        if (isBalanceVisible) {
            tvBalance.setText("PKR " + String.format("%,.0f", currentRawBalance));
        } else {
            tvBalance.setText("PKR ••••••");
        }
    }
}