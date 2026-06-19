package com.example.testbarcode;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScanActivity extends AppCompatActivity {

    private TextView txtBarcode;
    private TextView txtPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        txtBarcode = findViewById(R.id.txtBarcode);
        txtPrice = findViewById(R.id.txtPrice);

        Button btnScan = findViewById(R.id.btnScan);

        btnScan.setOnClickListener(v -> {

            Toast.makeText(this,
                    "Opening Scanner...",
                    Toast.LENGTH_LONG).show();

            IntentIntegrator integrator =
                    new IntentIntegrator(ScanActivity.this);

            integrator.setDesiredBarcodeFormats(
                    IntentIntegrator.ALL_CODE_TYPES);


            integrator.setPrompt("Scan Product Barcode");
            integrator.setBeepEnabled(true);
            integrator.initiateScan();
        });
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            @Nullable Intent data) {

        super.onActivityResult(
                requestCode,
                resultCode,
                data);

        IntentResult result =
                IntentIntegrator.parseActivityResult(
                        requestCode,
                        resultCode,
                        data);

        if(result != null && result.getContents() != null){

            String barcode = result.getContents();

            txtBarcode.setText("Barcode: " + barcode);

            // Call API
            getPrice(barcode);
        }
    }

    private void getPrice(String barcode) {

        RetrofitClient.getApiService()
                .getPrices()
                .enqueue(new Callback<List<PriceData>>() {

                    @Override
                    public void onResponse(
                            Call<List<PriceData>> call,
                            Response<List<PriceData>> response) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            List<PriceData> items =
                                    response.body();

                            boolean found = false;

                            for (PriceData item : items) {

                                if (item.getItem()
                                        .contains(barcode)) {

                                    double marketPrice = item.getPrice();

// Example store price for demo
                                    double storePrice = 16.90;

                                    double difference = storePrice - marketPrice;
                                    double percentage = (difference / marketPrice) * 100;

                                    String resultText =
                                            "Store Price: RM " + storePrice +
                                                    "\nMarket Price: RM " + marketPrice +
                                                    "\nDifference: RM " +
                                                    String.format("%.2f", difference);

                                    if (percentage > 0) {

                                        resultText +=
                                                "\n\n⚠️ " +
                                                        String.format("%.1f", percentage) +
                                                        "% higher than market average";

                                    } else {

                                        resultText +=
                                                "\n\n✅ Fair Price";
                                    }

                                    txtPrice.setText(resultText);

                                    found = true;
                                    break;
                                }
                            }

                            if (!found) {

                                txtPrice.setText(
                                        "No matching item found");
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<PriceData>> call,
                            Throwable t) {

                        txtPrice.setText(
                                "API Error");
                    }
                });
    }
}