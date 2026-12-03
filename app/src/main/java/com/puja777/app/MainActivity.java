package com.puja777.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final String SUPABASE_URL = "https://eppnxbafsxswxnorbutq.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_Z1hxi1FebCthVCz_Wuz1fg__r3oknhs";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView heading(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Color.rgb(28, 35, 48));
        view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private void showForm() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(dp(28), dp(24), dp(28), dp(24));
        page.setBackgroundColor(Color.rgb(246, 248, 252));

        page.addView(heading("Puja 777", 30), new LinearLayout.LayoutParams(-1, dp(70)));

        EditText name = new EditText(this);
        name.setSingleLine(true);
        name.setHint("Enter Name");
        name.setTextColor(Color.BLACK);
        name.setTextSize(18);
        page.addView(name, fieldParams());

        EditText mobile = new EditText(this);
        mobile.setSingleLine(true);
        mobile.setHint("Enter Mobile / User Code");
        mobile.setTextColor(Color.BLACK);
        mobile.setTextSize(18);
        LinearLayout.LayoutParams mobileParams = fieldParams();
        mobileParams.topMargin = dp(14);
        page.addView(mobile, mobileParams);

        Button next = new Button(this);
        next.setText("NEXT");
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, dp(54));
        buttonParams.topMargin = dp(22);
        page.addView(next, buttonParams);

        next.setOnClickListener(v -> {
            String enteredName = name.getText().toString().trim();
            String enteredMobile = mobile.getText().toString().trim();
            if (enteredName.isEmpty() || enteredMobile.isEmpty()) {
                Toast.makeText(this, "Please enter Name and Mobile / User Code", Toast.LENGTH_SHORT).show();
                return;
            }
            next.setEnabled(false);
            next.setText("SUBMITTING...");
            executor.execute(() -> submitDetails(enteredName, enteredMobile, next));
        });
        setContentView(page);
    }

    private LinearLayout.LayoutParams fieldParams() {
        return new LinearLayout.LayoutParams(-1, dp(58));
    }

    private void submitDetails(String name, String mobile, Button next) {
        HttpURLConnection connection = null;
        int responseCode = -1;
        try {
            URL url = new URL(SUPABASE_URL + "/rest/v1/submissions");
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setDoOutput(true);
            connection.setRequestProperty("apikey", SUPABASE_KEY);
            connection.setRequestProperty("Authorization", "Bearer " + SUPABASE_KEY);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Prefer", "return=minimal");
            JSONObject body = new JSONObject();
            body.put("Name", name);
            body.put("mobile", mobile);
            byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(bytes);
            }
            responseCode = connection.getResponseCode();
            if (responseCode >= 200 && responseCode < 300) {
                runOnUiThread(this::showCongratulations);
            } else {
                final int code = responseCode;
                runOnUiThread(() -> {
                    next.setEnabled(true);
                    next.setText("NEXT");
                    Toast.makeText(this, "Submission failed (" + code + "). Check Supabase table and permissions.", Toast.LENGTH_LONG).show();
                });
            }
        } catch (Exception e) {
            runOnUiThread(() -> {
                next.setEnabled(true);
                next.setText("NEXT");
                Toast.makeText(this, "Connection error. Please try again.", Toast.LENGTH_LONG).show();
            });
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private void showCongratulations() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(dp(24), dp(24), dp(24), dp(24));
        page.setBackgroundColor(Color.rgb(246, 248, 252));
        TextView message = heading("Congratulations!", 30);
        message.setTextColor(Color.rgb(22, 150, 85));
        page.addView(message, new LinearLayout.LayoutParams(-1, dp(100)));
        page.addView(heading("Your details submitted successfully.", 17),
                new LinearLayout.LayoutParams(-1, dp(60)));
        setContentView(page);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showForm();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
