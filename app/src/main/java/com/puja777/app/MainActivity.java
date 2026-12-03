package com.puja777.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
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

        TextView title = heading("Puja 777", 30);
        page.addView(title, new LinearLayout.LayoutParams(-1, dp(70)));

        EditText name = new EditText(this);
        name.setSingleLine(true);
        name.setHint("Enter Name");
        name.setTextColor(Color.BLACK);
        name.setTextSize(18);
        page.addView(name, fieldParams());

        EditText pin = new EditText(this);
        pin.setSingleLine(true);
        pin.setHint("Enter PIN");
        pin.setInputType(2);
        pin.setTextColor(Color.BLACK);
        pin.setTextSize(18);
        LinearLayout.LayoutParams pinParams = fieldParams();
        pinParams.topMargin = dp(14);
        page.addView(pin, pinParams);

        Button next = new Button(this);
        next.setText("NEXT");
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, dp(54));
        buttonParams.topMargin = dp(22);
        page.addView(next, buttonParams);

        next.setOnClickListener(v -> {
            if (name.getText().toString().trim().isEmpty() || pin.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "Please enter Name and PIN", Toast.LENGTH_SHORT).show();
            } else {
                showCongratulations();
            }
        });

        setContentView(page);
    }

    private LinearLayout.LayoutParams fieldParams() {
        return new LinearLayout.LayoutParams(-1, dp(58));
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

        TextView subtitle = heading("Your details submitted successfully.", 17);
        page.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(60)));

        setContentView(page);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showForm();
    }
}
