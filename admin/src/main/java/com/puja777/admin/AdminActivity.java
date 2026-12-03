package com.puja777.admin;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdminActivity extends Activity {
    private static final String SUPABASE_URL = "https://eppnxbafsxswxnorbutq.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_Z1hxi1FebCthVCz_Wuz1fg__r3oknhs";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private LinearLayout list;
    private TextView count;
    private TextView status;

    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(12));
        root.setBackgroundColor(Color.rgb(12, 18, 32));

        TextView title = text("PUJA 777  /  ADMIN", 24, Color.WHITE, true);
        root.addView(title);
        TextView subtitle = text("User submissions", 14, Color.LTGRAY, false);
        root.addView(subtitle);
        count = text("Total users: ...", 18, Color.rgb(115, 220, 170), true);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(48));
        cp.topMargin = dp(12);
        root.addView(count, cp);
        Button refresh = new Button(this);
        refresh.setText("REFRESH LIST");
        root.addView(refresh, new LinearLayout.LayoutParams(-1, dp(48)));
        status = text("Loading records...", 14, Color.LTGRAY, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(36));
        sp.topMargin = dp(8);
        root.addView(status, sp);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        refresh.setOnClickListener(v -> loadRecords());
        loadRecords();
    }

    private void loadRecords() {
        status.setText("Loading records...");
        executor.execute(() -> {
            HttpURLConnection c = null;
            try {
                URL url = new URL(SUPABASE_URL + "/rest/v1/submissions?select=Name,mobile,created_at&order=created_at.desc&limit=500");
                c = (HttpURLConnection) url.openConnection();
                c.setRequestMethod("GET");
                c.setConnectTimeout(15000);
                c.setReadTimeout(15000);
                c.setRequestProperty("apikey", SUPABASE_KEY);
                c.setRequestProperty("Authorization", "Bearer " + SUPABASE_KEY);
                int code = c.getResponseCode();
                InputStream in = code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                String response = out.toString("UTF-8");
                if (code < 200 || code >= 300) throw new Exception("Supabase error " + code + ": " + response);
                JSONArray rows = new JSONArray(response);
                runOnUiThread(() -> showRows(rows));
            } catch (Exception e) {
                String message = e.getMessage() == null ? "Network error" : e.getMessage();
                runOnUiThread(() -> status.setText("Could not load: " + message));
            } finally { if (c != null) c.disconnect(); }
        });
    }

    private void showRows(JSONArray rows) {
        list.removeAllViews();
        count.setText("Total users: " + rows.length());
        status.setText(rows.length() == 0 ? "No submissions yet." : "Latest submissions first");
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row == null) continue;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackgroundColor(Color.rgb(27, 38, 58));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.bottomMargin = dp(10);
            list.addView(card, p);
            card.addView(text("#" + (i + 1) + "   " + row.optString("Name", ""), 18, Color.WHITE, true));
            card.addView(text("Mobile / User Code: " + row.optString("mobile", ""), 15, Color.rgb(220, 228, 240), false));
            card.addView(text(row.optString("created_at", ""), 12, Color.LTGRAY, false));
        }
    }

    @Override protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
