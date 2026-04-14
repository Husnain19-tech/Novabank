package com.fintech.nova;

import androidx.lifecycle.MutableLiveData;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WalletRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final String uid = FirebaseAuth.getInstance().getUid();

    // 1. Fetch User Balance & Name (Real-time Snapshot)
    public void fetchUserData(MutableLiveData<Double> balance, MutableLiveData<String> name) {
        if (uid == null) return;

        db.collection("users").document(uid).addSnapshotListener((snapshot, error) -> {
            if (error != null) return;

            if (snapshot != null && snapshot.exists()) {
                balance.setValue(snapshot.getDouble("balance"));
                name.setValue(snapshot.getString("name"));
            }
        });
    }

    // 2. Fetch Transactions List (Real-time Snapshot)
    public void fetchTransactions(MutableLiveData<List<Transaction>> transactionLiveData) {
        if (uid == null) return;

        db.collection("users").document(uid).collection("transactions")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    if (value != null) {
                        List<Transaction> list = new ArrayList<>();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            String title = doc.getString("title");
                            Double amt = doc.getDouble("amount");
                            String type = doc.getString("type");
                            Timestamp time = doc.getTimestamp("timestamp");

                            // Icon logic: Debit ke liye send icon, Credit ke liye default
                            int icon = (type != null && type.equalsIgnoreCase("Debit"))
                                    ? R.drawable.ic_send : R.drawable.ic_transaction_default;

                            list.add(new Transaction(title, amt, type, time, icon));
                        }
                        transactionLiveData.setValue(list);
                    }
                });
    }

    // 3. Money Transfer Transaction Logic (Dual-Logging Enabled)
    public void transferMoney(String receiverId, double amount, OnCompleteListener<Void> listener) {
        if (uid == null) return;

        DocumentReference senderRef = db.collection("users").document(uid);
        DocumentReference receiverRef = db.collection("users").document(receiverId);

        db.runTransaction(transaction -> {
            DocumentSnapshot senderSnap = transaction.get(senderRef);
            DocumentSnapshot receiverSnap = transaction.get(receiverRef);

            if (!receiverSnap.exists()) {
                throw new FirebaseFirestoreException("Receiver not found", FirebaseFirestoreException.Code.NOT_FOUND);
            }

            Double currentBalance = senderSnap.getDouble("balance");

            if (currentBalance != null && currentBalance >= amount) {
                // A. Balances Update Karein
                transaction.update(senderRef, "balance", currentBalance - amount);
                transaction.update(receiverRef, "balance", FieldValue.increment(amount));

                // B. Sender Log (Debit)
                Map<String, Object> debitLog = new HashMap<>();
                debitLog.put("title", "Sent to: " + receiverId); // Aap yahan receiver ka name bhi save kar sakti hain
                debitLog.put("amount", amount);
                debitLog.put("type", "Debit");
                debitLog.put("timestamp", FieldValue.serverTimestamp());
                transaction.set(senderRef.collection("transactions").document(), debitLog);

                // C. Receiver Log (Credit)
                Map<String, Object> creditLog = new HashMap<>();
                creditLog.put("title", "Received from User"); // Aap yahan sender ka name fetch kar ke dal sakti hain
                creditLog.put("amount", amount);
                creditLog.put("type", "Credit");
                creditLog.put("timestamp", FieldValue.serverTimestamp());
                transaction.set(receiverRef.collection("transactions").document(), creditLog);

                return null;
            } else {
                throw new FirebaseFirestoreException("Insufficient Balance", FirebaseFirestoreException.Code.ABORTED);
            }
        }).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                listener.onComplete(Tasks.forResult(null));
            } else {
                listener.onComplete(Tasks.forException(task.getException()));
            }
        });
    }
}