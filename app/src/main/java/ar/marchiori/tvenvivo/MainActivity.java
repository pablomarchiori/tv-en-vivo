package ar.marchiori.tvenvivo;

import android.app.Activity;
import android.app.AlertDialog;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String YOUTUBE = "com.google.android.youtube.tv";
    private static final String VLC = "org.videolan.vlc";
    private static final String BASE = "https://www.youtube.com/";
    private LinearLayout content;
    private ScrollView scroll;
    private View first;
    private View selected;
    private View footerLink;
    private View lastChannel;
    private int savedNumber;
    private int number;
    private final Map<String, List<String>> iptv = new LinkedHashMap<>();
    private int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        savedNumber = state == null
            ? getPreferences(MODE_PRIVATE).getInt("selected", 0)
            : state.getInt("selected", 0);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF10161E);
        root.setPadding(dp(32), dp(18), dp(32), dp(12));
        TextView title = text("TV en Vivo", 24, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);
        TextView hint = text("↑ ↓ Elegir   ·   OK Ver canal", 13, 0xFFABB7C6);
        hint.setPadding(0, 0, 0, dp(8));
        root.addView(hint);

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setFocusable(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setDescendantFocusability(LinearLayout.FOCUS_AFTER_DESCENDANTS);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        addFooter(root);
        setContentView(root);

        loadAlternatives();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                getAssets().open("canales.txt"), StandardCharsets.UTF_8))) {
            String line, lastGroup = "";
            while ((line = r.readLine()) != null) {
                String[] a = line.split("\\|", -1);
                if (a.length != 4) continue;
                if (!a[0].equals(lastGroup)) {
                    section(a[0]);
                    lastGroup = a[0];
                }
                addChannel(a);
            }
        } catch (Exception ex) {
            content.addView(text("No se pudo cargar la grilla", 18, Color.WHITE));
        }
        if (lastChannel != null && footerLink != null) {
            lastChannel.setNextFocusDownId(footerLink.getId());
            footerLink.setNextFocusUpId(lastChannel.getId());
        }
        View target = selected == null ? first : selected;
        if (target != null) {
            target.requestFocus();
            scroll.post(() -> scroll.scrollTo(0, Math.max(0, target.getTop() - dp(42))));
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("selected", savedNumber);
    }

    @Override protected void onPause() {
        getPreferences(MODE_PRIVATE).edit().putInt("selected", savedNumber).apply();
        super.onPause();
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }

    private GradientDrawable shape(int fill, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(4));
        if (stroke != 0) d.setStroke(dp(2), stroke);
        return d;
    }

    private void section(String name) {
        TextView header = text(name, 14, 0xFF8EABC8);
        header.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        header.setPadding(dp(8), 0, 0, 0);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(24));
        hp.topMargin = dp(8);
        content.addView(header, hp);
    }

    private void addChannel(final String[] entry) {
        final int channelNumber = ++number;
        final List<String[]> options = new ArrayList<>();
        if (entry[2].equals("yt") || entry[2].equals("hls")) options.add(entry);
        List<String> extra = iptv.get(entry[1]);
        if (extra != null) for (String url : extra) options.add(new String[]{entry[0], entry[1], "hls", url});
        final boolean active = !options.isEmpty();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), 0, dp(12), 0);
        row.setId(1000 + channelNumber);
        row.setFocusable(active);
        row.setClickable(active);

        TextView num = text(String.format(java.util.Locale.ROOT, "%02d", channelNumber),
            14, active ? 0xFFB4C3D1 : 0xFF637080);
        row.addView(num, new LinearLayout.LayoutParams(dp(36), -1));
        addLogo(row, channelNumber, entry[1]);
        TextView name = text(entry[1], 16, active ? Color.WHITE : 0xFF8793A0);
        row.addView(name, new LinearLayout.LayoutParams(0, -1, 1));
        int iptvCount = 0;
        for (String[] option : options) if (option[2].equals("hls")) iptvCount++;
        String source = entry[2].equals("yt")
            ? (iptvCount > 0 ? "YouTube + IPTV " + iptvCount : "YouTube")
            : (iptvCount > 0 ? (entry[1].equals("TRU") ? "VLC" : "IPTV " + iptvCount) : "Sin señal directa");
        TextView type = text(source, 13, active ? 0xFFB4C3D1 : 0xFF8793A0);
        type.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        row.addView(type, new LinearLayout.LayoutParams(dp(135), -1));

        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused}, shape(0xFF254D73, 0xFFB4D9FF));
        bg.addState(new int[]{}, shape(active ? 0xFF192430 : 0xFF141C25, 0));
        row.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(36));
        lp.bottomMargin = dp(2);
        content.addView(row, lp);

        if (!active) return;
        if (first == null) first = row;
        lastChannel = row;
        if (channelNumber == savedNumber) selected = row;
        row.setOnFocusChangeListener((v, focused) -> {
            if (focused) {
                savedNumber = channelNumber;
                selected = v;
            }
        });
        row.setOnClickListener(v -> {
            savedNumber = channelNumber;
            selected = v;
            if (options.size() == 1) open(options.get(0));
            else chooseSource(entry[1], options);
        });
    }

    private void addFooter(LinearLayout root) {
        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(8), 0, dp(8), 0);
        footer.setId(View.generateViewId());
        footerLink = footer;
        footer.setFocusable(true);
        footer.setClickable(true);
        footer.setContentDescription("Mirada Nerd, www.marchiori.ar");
        ImageView mark = new ImageView(this);
        mark.setImageResource(R.drawable.mirada_nerd);
        mark.setScaleType(ImageView.ScaleType.FIT_CENTER);
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(20), dp(20));
        mp.rightMargin = dp(6);
        footer.addView(mark, mp);
        TextView signature = text("Mirada Nerd · www.marchiori.ar", 12, 0xFFABB7C6);
        footer.addView(signature, new LinearLayout.LayoutParams(-2, -1));
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused}, shape(0xFF254D73, 0xFFB4D9FF));
        bg.addState(new int[]{}, shape(0xFF10161E, 0));
        footer.setBackground(bg);
        footer.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.marchiori.ar")));
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(this, "No hay navegador disponible · www.marchiori.ar", Toast.LENGTH_LONG).show();
            }
        });
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, dp(32));
        fp.topMargin = dp(4);
        root.addView(footer, fp);
    }

    private void addLogo(LinearLayout row, int n, String name) {
        Bitmap bitmap = null;
        try (InputStream in = getAssets().open(String.format(java.util.Locale.ROOT, "logos/%02d.png", n))) {
            bitmap = BitmapFactory.decodeStream(in);
        } catch (Exception ignored) { }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(29));
        lp.setMargins(0, 0, dp(10), 0);
        if (bitmap != null) {
            ImageView logo = new ImageView(this);
            logo.setImageBitmap(bitmap);
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logo.setBackground(shape(0xFFF0F2F4, 0));
            logo.setPadding(dp(2), dp(2), dp(2), dp(2));
            logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(logo, lp);
        } else {
            String initials = name.length() <= 3 ? name : name.substring(0, 2).toUpperCase(java.util.Locale.ROOT);
            TextView fallback = text(initials, 12, 0xFFB4C3D1);
            fallback.setGravity(Gravity.CENTER);
            fallback.setBackground(shape(0xFF303D4A, 0));
            row.addView(fallback, lp);
        }
    }

    private void loadAlternatives() {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                getAssets().open("alternativas.txt"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] a = line.split("\\|", 2);
                if (a.length != 2 || !a[1].startsWith("https://")) continue;
                iptv.computeIfAbsent(a[0], k -> new ArrayList<>()).add(a[1]);
            }
        } catch (Exception ex) {
            Toast.makeText(this, "No se pudieron cargar las alternativas IPTV", Toast.LENGTH_SHORT).show();
        }
    }

    private void chooseSource(String name, List<String[]> options) {
        String[] labels = new String[options.size()];
        int n = 0;
        for (int i = 0; i < options.size(); i++) {
            String[] option = options.get(i);
            if (option[2].equals("yt")) labels[i] = "YouTube";
            else {
                n++;
                String host = Uri.parse(option[3]).getHost();
                labels[i] = "IPTV " + n + " · " + (host == null ? "VLC" : host);
            }
        }
        new AlertDialog.Builder(this).setTitle(name)
            .setItems(labels, (dialog, which) -> open(options.get(which)))
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void open(String[] entry) {
        final boolean yt = entry[2].equals("yt");
        final Uri uri = Uri.parse(yt ? BASE + entry[3] : entry[3]);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        if (yt) {
            intent.setData(uri);
            intent.setPackage(YOUTUBE);
        } else {
            intent.setDataAndType(uri, "video/*");
            intent.setPackage(VLC);
        }
        try {
            // Keep the launcher activity alive. The external app owns its Back navigation.
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, yt ? "No se encontró YouTube"
                : "No se encontró VLC", Toast.LENGTH_LONG).show();
        }
    }
}
