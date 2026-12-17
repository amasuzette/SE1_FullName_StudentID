package com.example.currencyconverter;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CurrencyConverter {
        private double amount;
        private double exchangeRate;
        private String targetCurrency;

        public CurrencyConverter(double amount, double exchangeRate, String targetCurrency) {
            this.amount = amount;
            this.exchangeRate = exchangeRate;
            this.targetCurrency = targetCurrency;
        }
        public double convertCurrency() {
            return amount * exchangeRate;
        }
        public double getAmount() {
            return amount;
        }
        public double getExchangeRate() {
            return exchangeRate;
        }
        public String getTargetCurrency() {
            return targetCurrency;
        }

}
