package com.freedomnet.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(12, 12, 15);
    private final int PANEL = Color.rgb(27, 27, 33);
    private final int RED = Color.rgb(235, 45, 55);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(175, 175, 185);
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private TextView connection, latency, result, dnsInfo;
    private Button testButton;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildUi();
        updateConnection();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(28));
        scroll.addView(page);

        TextView brand = text("FREEDOM NET", 27, WHITE, true);
        page.addView(brand);
        TextView subtitle = text("NETWORK CONTROL CENTER  •  v1.0.0", 11, RED, true);
        LinearLayout.LayoutParams sp = params();
        sp.topMargin = dp(5);
        page.addView(subtitle, sp);

        connection = text("Проверяем соединение…", 16, WHITE, true);
        card(page, "СОСТОЯНИЕ СЕТИ", connection);

        latency = text("Нажми «Проверить интернет», чтобы измерить задержку.", 14, MUTED, false);
        card(page, "ДИАГНОСТИКА", latency);

        testButton = button("ПРОВЕРИТЬ ИНТЕРНЕТ");
        page.addView(testButton, params());
        testButton.setOnClickListener(v -> runTest());

        result = text("Результаты проверки появятся здесь.", 14, MUTED, false);
        card(page, "РЕЗУЛЬТАТ", result);

        dnsInfo = text("Защищённый DNS может повысить приватность DNS-запросов и помочь при отдельных сбоях доступа. Он не гарантирует обход блокировок и не ускоряет сам канал связи.", 14, MUTED, false);
        card(page, "ЗАЩИЩЁННЫЙ DNS", dnsInfo);

        Button dns = button("ОТКРЫТЬ НАСТРОЙКИ PRIVATE DNS");
        page.addView(dns, params());
        dns.setOnClickListener(v -> openDnsSettings());

        TextView note = text("FREEDOM NET не использует root, не подменяет трафик других приложений и не обещает обход любых сетевых ограничений. Изменения DNS выполняются в системных настройках Android.", 12, MUTED, false);
        LinearLayout.LayoutParams np = params();
        np.topMargin = dp(18);
        page.addView(note, np);

        setContentView(scroll);
    }

    private void updateConnection() {
        ConnectivityManager cm = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
        Network n = cm == null ? null : cm.getActiveNetwork();
        NetworkCapabilities caps = n == null ? null : cm.getNetworkCapabilities(n);
        String type = "Нет активного подключения";
        if (caps != null) {
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) type = "Подключено • Wi-Fi";
            else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) type = "Подключено • Мобильная сеть";
            else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) type = "Подключено • Ethernet";
            else type = "Подключено к сети";
            if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
                type += "\nAndroid пока не подтвердил доступ в интернет.";
        }
        connection.setText(type);
    }

    private void runTest() {
        testButton.setEnabled(false);
        testButton.setText("ИДЁТ ПРОВЕРКА…");
        latency.setText("Проверяем доступность нескольких HTTPS-сервисов…");
        worker.execute(() -> {
            String[] hosts = {
                "https://www.google.com/generate_204",
                "https://www.cloudflare.com/cdn-cgi/trace",
                "https://www.wikipedia.org/"
            };
            StringBuilder report = new StringBuilder();
            long total = 0; int ok = 0;
            for (String host : hosts) {
                long start = System.currentTimeMillis();
                HttpURLConnection c = null;
                try {
                    c = (HttpURLConnection)new URL(host).openConnection();
                    c.setRequestMethod("HEAD");
                    c.setConnectTimeout(5000);
                    c.setReadTimeout(5000);
                    c.setInstanceFollowRedirects(true);
                    c.getResponseCode();
                    long ms = System.currentTimeMillis() - start;
                    report.append("✓ ").append(new URL(host).getHost()).append(" — ").append(ms).append(" мс\n");
                    total += ms; ok++;
                } catch (Exception e) {
                    report.append("✕ ").append(host.replace("https://", "")).append(" — недоступен\n");
                } finally { if (c != null) c.disconnect(); }
            }
            final int count = ok;
            final String details = report.toString();
            final String avg = ok > 0 ? (total / ok) + " мс" : "нет ответа";
            runOnUiThread(() -> {
                latency.setText("Успешных проверок: " + count + " из 3\nСредняя задержка ответа: " + avg);
                result.setText(details + (count == 0 ? "\nПроверь подключение или ограничения сети." :
                    "\nЭто ориентировочная задержка HTTPS-ответа, а не точное измерение скорости тарифа."));
                testButton.setEnabled(true);
                testButton.setText("ПОВТОРИТЬ ПРОВЕРКУ");
                updateConnection();
            });
        });
    }

    private void openDnsSettings() {
        try {
            Intent i = new Intent("android.settings.PRIVATE_DNS_SETTINGS");
            startActivity(i);
        } catch (Exception e) {
            try { startActivity(new Intent(android.provider.Settings.ACTION_WIRELESS_SETTINGS)); }
            catch (Exception ignored) {
                Toast.makeText(this, "Открой Настройки → Сеть и интернет → Частный DNS", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void card(LinearLayout parent, String title, TextView body) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(14), dp(16), dp(16));
        box.setBackgroundColor(PANEL);
        TextView heading = text(title, 11, RED, true);
        box.addView(heading);
        LinearLayout.LayoutParams bp = params();
        bp.topMargin = dp(9);
        box.addView(body, bp);
        LinearLayout.LayoutParams cp = params();
        cp.topMargin = dp(16);
        parent.addView(box, cp);
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(WHITE);
        b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(RED));
        LinearLayout.LayoutParams p = params();
        p.topMargin = dp(15);
        b.setLayoutParams(p);
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout.LayoutParams params() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onDestroy() {
        super.onDestroy();
        worker.shutdownNow();
    }
}
