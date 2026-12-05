package ar.marchiori.tvenvivo;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

final class Catalog {
    static final String PREFS = "sources_v15";
    static class Source {
        final String name, type, url, label;
        final int logo;
        Source(String name, String type, String url, String label, int logo) {
            this.name = name; this.type = type; this.url = url; this.label = label; this.logo = logo;
        }
        String key() { return name + "|" + type + "|" + url; }
    }
    static class Channel {
        final String group, name;
        final int logo;
        final List<Source> sources = new ArrayList<>();
        Channel(String group, String name, int logo) {
            this.group = group; this.name = name; this.logo = logo;
        }
    }
    final List<Channel> channels = new ArrayList<>();
    final Map<String, Source> all = new LinkedHashMap<>();
    final List<Source> radios = new ArrayList<>();
    private final SharedPreferences prefs;
    Catalog(Context c) {
        prefs = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Map<String,List<String>> iptv = new LinkedHashMap<>();
        try (BufferedReader r = reader(c, "alternativas.txt")) {
            String l;
            while ((l = r.readLine()) != null) {
                String[] p = l.split("\\|", 2);
                if (p.length == 2) iptv.computeIfAbsent(p[0], k -> new ArrayList<>()).add(p[1]);
            }
        } catch (Exception ignored) {}
        try (BufferedReader r = reader(c, "canales.txt")) {
            String l; int n = 0;
            while ((l = r.readLine()) != null) {
                String[] p = l.split("\\|", -1);
                if (p.length != 4) continue;
                Channel ch = new Channel(p[0], p[1], ++n);
                if (p[2].equals("yt")) {
                    add(ch, "yt", p[3], clips(p[1]) ? "YouTube · programas y videos" : "YouTube");
                } else if (p[2].equals("hls")) {
                    add(ch, "hls", p[3], "IPTV");
                } else if (p[2].equals("radio")) {
                    add(ch, "radio", p[3], p[1].equals("Radio Paradise") ? "Rock Mix · MP3 320" : "Radio en vivo");
                    if (p[1].equals("Radio Paradise")) {
                        add(ch, "radio", "https://stream.radioparadise.com/mp3-192", "Main Mix · MP3 192");
                        add(ch, "radio", "https://stream.radioparadise.com/rock-flac", "Rock Mix · FLAC");
                    }
                }
                List<String> extra = iptv.get(p[1]);
                if (extra != null) for (int i = 0; i < extra.size(); i++)
                    add(ch, "hls", extra.get(i), extra.size() == 1 ? "IPTV" : "IPTV " + (i+1));
                if (!ch.sources.isEmpty()) channels.add(ch);
            }
        } catch (Exception ignored) {}
    }
    private static BufferedReader reader(Context c, String path) throws java.io.IOException {
        return new BufferedReader(new InputStreamReader(c.getAssets().open(path), StandardCharsets.UTF_8));
    }
    private void add(Channel ch, String type, String url, String label) {
        Source s = new Source(ch.name, type, url, label, ch.logo);
        ch.sources.add(s); all.put(s.key(), s);
        if (type.equals("radio")) radios.add(s);
    }
    static boolean clips(String name) {
        return name.equals("Telefe") || name.equals("eltrece") || name.equals("Canal 26")
            || name.equals("Net TV") || name.equals("Canal U");
    }
    Set<String> favorites() { return new HashSet<>(prefs.getStringSet("favorites", new HashSet<>())); }
    boolean isFavorite(Source s) { return favorites().contains(s.key()); }
    void toggle(Source s) {
        Set<String> f = favorites();
        if (!f.add(s.key())) f.remove(s.key());
        prefs.edit().putStringSet("favorites", f).apply();
    }
    void setLast(Source s) { prefs.edit().putString("last", s.key()).apply(); }
    Source last() { return all.get(prefs.getString("last", "")); }
}
