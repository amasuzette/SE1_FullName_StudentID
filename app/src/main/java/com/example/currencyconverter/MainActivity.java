package com.example.currencyconverter;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    // Declare interface components
    EditText amountIn;
    Spinner tCSpinner;
    Button convertBtn, clearBtn;
    ProgressBar progressBar;

    TextView targetCurrencyText;
    TextView exchangeRateText;
    TextView convertedAmountText;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        amountIn = findViewById(R.id.amountIn);
        tCSpinner = findViewById(R.id.tCSpinner);
        convertBtn = findViewById(R.id.convertBtn);
        clearBtn = findViewById(R.id.clearBtn);
        progressBar = findViewById(R.id.progressBar);

        targetCurrencyText = findViewById(R.id.targetCurrencyText);
        exchangeRateText = findViewById(R.id.exchangeRateText);
        convertedAmountText = findViewById(R.id.convertedAmountText);

        String[] currencies = {"GHS", "EUR", "GBP"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                currencies
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        tCSpinner.setAdapter(adapter);
        convertBtn.setOnClickListener(v -> convertCurrency());
        clearBtn.setOnClickListener(v -> clearFields());
    }
    private void convertCurrency() {
        String amountText = amountIn.getText().toString().trim();
        if (amountText.isEmpty()) {
            amountIn.setError("Please enter an amount");
            return;
        }
        double amount;

        try {
            amount = Double.parseDouble(amountText);

            if (Double.isNaN(amount) || Double.isInfinite(amount)
                    || amount <= 0) {
                amountIn.setError("Enter a valid positive amount");
                return;
            }

        } catch (NumberFormatException e) {
            amountIn.setError("Enter a valid number");
            return;
        }
        String selectedCurrency =
                tCSpinner.getSelectedItem().toString();
        progressBar.setVisibility(View.VISIBLE);
        convertBtn.setEnabled(false);
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(
                        "https://open.er-api.com/v6/latest/USD"
                );
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new Exception("Server error: " + responseCode);
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream())
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject jsonObject =
                        new JSONObject(response.toString());

                if (!"success".equals(jsonObject.optString("result"))) {
                    throw new Exception("Exchange rate service failed");
                }

                JSONObject rates = jsonObject.getJSONObject("rates");

                if (!rates.has(selectedCurrency)) {
                    throw new Exception("Currency rate unavailable");
                }

                double exchangeRate = rates.getDouble(selectedCurrency);

                CurrencyConverter conversion = new CurrencyConverter(
                        amount,
                        exchangeRate,
                        selectedCurrency
                );

                double result = conversion.convertCurrency();


                runOnUiThread(() -> {

                    DecimalFormat formatter =
                            new DecimalFormat("#,##0.00");

                    targetCurrencyText.setText(
                            conversion.getTargetCurrency()
                    );

                    DecimalFormat rateFormatter =
                            new DecimalFormat("0.0000");

                    exchangeRateText.setText(
                            "1 USD = " + rateFormatter.format(exchangeRate) + " " + selectedCurrency
                    );

                    convertedAmountText.setText(
                            selectedCurrency + " " + formatter.format(result)
                    );
                    Toast.makeText(
                            MainActivity.this,
                            "Conversion completed successfully!",
                            Toast.LENGTH_SHORT
                    ).show();

                    progressBar.setVisibility(View.GONE);
                    convertBtn.setEnabled(true);
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    progressBar.setVisibility(View.GONE);
                    convertBtn.setEnabled(true);

                    Toast.makeText(
                            MainActivity.this,
                            "Conversion failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    private void clearFields() {

        amountIn.setText("");
        tCSpinner.setSelection(0);

        targetCurrencyText.setText("--");
        exchangeRateText.setText("--");
        convertedAmountText.setText("--");

        progressBar.setVisibility(View.GONE);
        convertBtn.setEnabled(true);
    }
}





