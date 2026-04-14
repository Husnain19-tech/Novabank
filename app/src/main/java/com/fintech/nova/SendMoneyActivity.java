package com.fintech.nova;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView; // Added for Custom Arrow
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

public class SendMoneyActivity extends AppCompatActivity {

    private String receiverId;
    private EditText etAmount;
    private TextView tvId;
    private AppCompatButton btnPay;
    private ImageView btnBack; // Custom Back Button

    private FirebaseFirestore db;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_money);

        // 1. Firebase Initialize
        db = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            finish(); // Security check
        }

        // 2. Views connect karna
        tvId = findViewById(R.id.tvReceiverId);
        etAmount = findViewById(R.id.etAmount);
        btnPay = findViewById(R.id.btnPayNow);
        btnBack = findViewById(R.id.btnBack); // Custom ID link

        // 3. Custom Back Arrow Logic
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> onBackPressed());
        }

        // Default Support Bar (Optional)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Send Money");
        }

        // 4. Scanner se bheji gayi ID hasil karna
        receiverId = getIntent().getStringExtra("RECEIVER_ID");
        if (receiverId != null) {
            tvId.setText(receiverId); // Direct ID show kar rahi hain as per XML
        }

        // 5. Pay Button Logic
        btnPay.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();

            if (amountStr.isEmpty()) {
                Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show();
                return;
            }

            double amountToSend;
            try {
                amountToSend = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount format", Toast.LENGTH_SHORT).show();
                return;
            }

            if (amountToSend <= 0) {
                Toast.makeText(this, "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }

            if (receiverId == null || receiverId.equals(currentUserId)) {
                Toast.makeText(this, "You cannot send money to yourself or invalid ID", Toast.LENGTH_SHORT).show();
                return;
            }

            performTransaction(amountToSend);
        });
    }

    private void performTransaction(double amount) {
        btnPay.setEnabled(false); // Double click prevention

        DocumentReference senderRef = db.collection("users").document(currentUserId);
        DocumentReference receiverRef = db.collection("users").document(receiverId);

        db.runTransaction(transaction -> {
            DocumentSnapshot senderSnap = transaction.get(senderRef);
            DocumentSnapshot receiverSnap = transaction.get(receiverRef);

            // Receiver exist karta hai ya nahi check karein
            if (!receiverSnap.exists()) {
                throw new FirebaseFirestoreException("Receiver not found", FirebaseFirestoreException.Code.NOT_FOUND);
            }

            Double senderBalance = senderSnap.getDouble("balance");
            Double receiverBalance = receiverSnap.getDouble("balance");

            if (senderBalance == null) senderBalance = 0.0;
            if (receiverBalance == null) receiverBalance = 0.0;

            if (senderBalance >= amount) {
                transaction.update(senderRef, "balance", senderBalance - amount);
                transaction.update(receiverRef, "balance", receiverBalance + amount);
            } else {
                throw new FirebaseFirestoreException("Insufficient Balance", FirebaseFirestoreException.Code.ABORTED);
            }

            return null;
        }).addOnSuccessListener(aVoid -> {
            Intent intent = new Intent(SendMoneyActivity.this, SuccessActivity.class);
            startActivity(intent);
            finish();
        }).addOnFailureListener(e -> {
            btnPay.setEnabled(true);
            Toast.makeText(this, "Transaction Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}