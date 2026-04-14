package com.fintech.nova;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.android.gms.tasks.OnCompleteListener;
import java.util.List;

public class WalletViewModel extends ViewModel {

    private final WalletRepository repository;
    private final MutableLiveData<Double> balance = new MutableLiveData<>();
    private final MutableLiveData<String> userName = new MutableLiveData<>();
    private final MutableLiveData<List<Transaction>> transactions = new MutableLiveData<>();

    // Loading state handle karne ke liye
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public WalletViewModel() {
        repository = new WalletRepository();
        loadData();
    }

    public void loadData() {
        isLoading.setValue(true); // Animation start

        // Repository se data fetch karna
        repository.fetchUserData(balance, userName);

        // Transactions fetch karna
        // Note: Kyunki fetchTransactions snapshot listener use karta hai,
        // toh data foran mil jata hai ya connection setup hote hi mil jata hai.
        repository.fetchTransactions(transactions);

        // Filhal testing ke liye yahan false kar rahe hain.
        // Ideally, jab list empty na ho ya pehli baar data aa jaye tab false hona chahiye.
        isLoading.setValue(false);
    }

    // Encapsulation: Getters
    public LiveData<Double> getBalance() { return balance; }
    public LiveData<String> getUserName() { return userName; }
    public LiveData<List<Transaction>> getTransactions() { return transactions; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    // Money Transfer Logic
    public void performTransfer(String phone, double amount, OnCompleteListener<Void> listener) {
        isLoading.setValue(true); // Transfer ke waqt loader dikhayein
        repository.transferMoney(phone, amount, task -> {
            isLoading.setValue(false); // Task complete hote hi loader khatam
            listener.onComplete(task);
        });
    }
}