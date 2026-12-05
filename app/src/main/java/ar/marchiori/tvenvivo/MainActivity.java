package ar.marchiori.tvenvivo;

import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {
    private static final String YOUTUBE = "com.google.android.youtube.tv";
    private static final String BASE = "https://www.youtube.com/";
    private LinearLayout content;
    private View first;
    private int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF111720);
        root.setPadding(dp(28), dp(16), dp(28), dp(12));
        TextView title = text("TV en Vivo", 28, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);
        root.addView(text("Flechas: elegir  •  OK: abrir canal  •  Atrás: volver", 14, 0xFFB8C6D9));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setFocusable(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setDescendantFocusability(LinearLayout.FOCUS_AFTER_DESCENDANTS);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        Map<String,List<String[]>> groups = new LinkedHashMap<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(getAssets().open("canales.txt"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] a = line.split("\\|", -1);
                if (a.length == 4) groups.computeIfAbsent(a[0], k -> new ArrayList<>()).add(a);
            }
        } catch (Exception ex) {
            content.addView(text("No se pudo cargar la grilla", 20, Color.WHITE));
        }
        for (Map.Entry<String,List<String[]>> g : groups.entrySet()) group(g.getKey(), g.getValue());
        if (first != null) first.requestFocus();
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        return t;
    }
    private GradientDrawable shape(int fill, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill); d.setCornerRadius(dp(9)); d.setStroke(dp(3), stroke);
        return d;
    }
    private void group(String name, List<String[]> entries) {
        TextView header = text(name, 18, 0xFFB8C6D9);
        header.setPadding(0, dp(15), 0, dp(6));
        content.addView(header);
        LinearLayout row = null;
        for (int i = 0; i < entries.size(); i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                content.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
            final String[] e = entries.get(i);
            String source = e[2].equals("yt") ? "YouTube" : e[2].equals("web") ? "Web oficial" : "Pendiente";
            TextView tile = text(e[1] + "\n" + source, 18, Color.WHITE);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(dp(5), dp(6), dp(5), dp(6));
            tile.setFocusable(true);
            tile.setClickable(true);
            tile.setId(View.generateViewId());
            StateListDrawable bg = new StateListDrawable();
            bg.addState(new int[]{android.R.attr.state_focused}, shape(0xFF365B84, 0xFFE2F1FF));
            bg.addState(new int[]{}, shape(0xFF253343, 0xFF253343));
            tile.setBackground(bg);
            tile.setOnClickListener(v -> open(e));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(76), 1);
            lp.setMargins(0, dp(4), dp(8), dp(4));
            row.addView(tile, lp);
            if (first == null) first = tile;
        }
        int remainder = entries.size() % 3;
        if (row != null && remainder != 0) for (int i = remainder; i < 3; i++) {
            View spacer = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(76), 1);
            lp.setMargins(0, dp(4), dp(8), dp(4));
            row.addView(spacer, lp);
        }
    }
    private void open(String[] e) {
        if (e[2].equals("pending")) {
            Toast.makeText(this, "Señal directa aún no confirmada", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = Uri.parse(e[2].equals("yt") ? BASE + e[3] : e[3]);
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        if (e[2].equals("yt")) intent.setPackage(YOUTUBE);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (ActivityNotFoundException missing) {
                Toast.makeText(this, "No hay una aplicación para abrir este canal", Toast.LENGTH_LONG).show();
            }
        }
    }
}
