package ar.marchiori.tvenvivo;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.UiModeManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final String TV_YT = "com.google.android.youtube.tv";
    private static final String MOBILE_YT = "com.google.android.youtube";
    private static final String VLC = "org.videolan.vlc";
    private static final String BASE = "https://www.youtube.com/";
    private Catalog catalog;
    private boolean tv;
    private LinearLayout root, content, quick;
    private ScrollView scroll;
    private View footer;
    private String quickState = "";
    private final java.util.Map<Catalog.Channel, TextView> stars = new java.util.LinkedHashMap<>();
    private static final String EXTERNAL_LIST = "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ar.m3u";
    private String selectedKey = "";
    private final List<View> channelRows = new ArrayList<>();
    private int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        UiModeManager mode = (UiModeManager)getSystemService(UI_MODE_SERVICE);
        tv = mode != null && mode.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION;
        if (tv) setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        catalog = new Catalog(this);
        selectedKey = getPreferences(MODE_PRIVATE).getString("channel_focus", "");
        build();
    }
    @Override protected void onResume() {
        super.onResume();
        if (quick != null) refreshQuick();
    }
    @Override protected void onPause() {
        getPreferences(MODE_PRIVATE).edit().putString("channel_focus", selectedKey).apply();
        super.onPause();
    }
    private void build() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF10161E);
        root.setPadding(dp(tv?32:12), dp(tv?18:12), dp(tv?32:12), dp(8));
        TextView title = text("TV en Vivo", 24, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD); root.addView(title);
        TextView hint = text(tv ? "↑ ↓ Elegir  ·  OK Abrir  ·  → Estrella: favoritos"
            : "Tocá para abrir · ☆ Favoritos por fuente", 12, 0xFFABB7C6);
        hint.setSingleLine(false); hint.setPadding(0,0,0,dp(8)); root.addView(hint);
        scroll = new ScrollView(this);
        scroll.setFillViewport(true); scroll.setFocusable(false);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setDescendantFocusability(LinearLayout.FOCUS_AFTER_DESCENDANTS);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        quick = new LinearLayout(this); quick.setOrientation(LinearLayout.VERTICAL); content.addView(quick);
        String group = "";
        for (Catalog.Channel c : catalog.channels) {
            if (!c.group.equals(group)) { section(content, c.group); group = c.group; }
            addChannel(c);
        }
        addExternalList();
        addFooter();
        setContentView(root);
        refreshQuick();
        View target = content.findViewWithTag(selectedKey);
        if (target == null && !channelRows.isEmpty()) target = channelRows.get(0);
        if (target != null && tv) target.requestFocus();
    }
    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL); t.setSingleLine(true); t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }
    private GradientDrawable shape(int fill, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(fill); d.setCornerRadius(dp(4));
        if(stroke!=0)d.setStroke(dp(2),stroke); return d;
    }
    private StateListDrawable background() {
        StateListDrawable d = new StateListDrawable();
        d.addState(new int[]{android.R.attr.state_focused}, shape(0xFF254D73,0xFFB4D9FF));
        d.addState(new int[]{android.R.attr.state_pressed}, shape(0xFF254D73,0));
        d.addState(new int[]{}, shape(0xFF192430,0)); return d;
    }
    private void section(LinearLayout parent, String name) {
        TextView h=text(name,14,0xFF8EABC8); h.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        h.setPadding(dp(8),0,0,0);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(24));p.topMargin=dp(8);
        parent.addView(h,p);
    }
    static Bitmap logo(Activity a, int n) {
        try(InputStream in=a.getAssets().open(String.format(java.util.Locale.ROOT,"logos/%02d.png",n))) {
            return BitmapFactory.decodeStream(in);
        } catch(Exception e) { return null; }
    }
    private LinearLayout row(LinearLayout parent,String name,String label,String note,int logo,String prefix) {
        LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(8),0,dp(8),0);
        r.setFocusable(true);r.setClickable(true);r.setId(View.generateViewId());
        r.setBackground(background());
        TextView num=text(prefix,12,0xFFB4C3D1);
        r.addView(num,new LinearLayout.LayoutParams(dp(tv?36:26),-1));
        Bitmap b=logo(this,logo); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(tv?48:42),dp(tv?29:32));lp.rightMargin=dp(8);
        if(b!=null){ImageView im=new ImageView(this);im.setImageBitmap(b);im.setScaleType(ImageView.ScaleType.FIT_CENTER);
            im.setBackground(shape(0xFFF0F2F4,0));im.setPadding(dp(2),dp(2),dp(2),dp(2));r.addView(im,lp);}
        else {TextView f=text(name.substring(0,Math.min(2,name.length())).toUpperCase(java.util.Locale.ROOT),12,0xFFB4C3D1);
            f.setGravity(Gravity.CENTER);f.setBackground(shape(0xFF303D4A,0));r.addView(f,lp);}
        LinearLayout labels=new LinearLayout(this);labels.setOrientation(LinearLayout.VERTICAL);labels.setGravity(Gravity.CENTER_VERTICAL);
        labels.addView(text(name,16,Color.WHITE),new LinearLayout.LayoutParams(-1,-2));
        if(!note.isEmpty())labels.addView(text(note,11,0xFFB4C3D1),new LinearLayout.LayoutParams(-1,-2));
        r.addView(labels,new LinearLayout.LayoutParams(0,-1,1));
        TextView type=text(label,tv?13:11,0xFFB4C3D1);type.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
        r.addView(type,new LinearLayout.LayoutParams(dp(tv?145:86),-1));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(tv?(note.isEmpty()?36:46):56));p.bottomMargin=dp(2);
        parent.addView(r,p);
        return r;
    }
    private void addChannel(Catalog.Channel c) {
        int iptv=0, radio=0; boolean yt=false;
        for(Catalog.Source s:c.sources){if(s.type.equals("hls"))iptv++;else if(s.type.equals("radio"))radio++;else yt=true;}
        String label=radio>0?(radio>1?"Radio "+radio:"Radio"):yt?(iptv>0?(tv?"YouTube + IPTV "+iptv:"YT + IPTV "+iptv):"YouTube"):"IPTV";
        String note=Catalog.clips(c.name)?(c.name.equals("Canal U")?"YouTube: contenidos y programas":"YouTube: programas / videos"):"";
        LinearLayout r=row(content,c.name,label,note,c.logo,String.format(java.util.Locale.ROOT,"%02d",c.logo));
        TextView star=text("☆",22,0xFFB4C3D1);
        star.setGravity(Gravity.CENTER);
        star.setId(View.generateViewId());
        star.setFocusable(true);star.setClickable(true);
        star.setBackground(background());
        star.setContentDescription("Favoritos de "+c.name);
        r.addView(star,new LinearLayout.LayoutParams(dp(tv?44:42),-1));
        stars.put(c,star);
        r.setNextFocusRightId(star.getId());star.setNextFocusLeftId(r.getId());
        star.setOnFocusChangeListener((v,focused)->{if(focused)selectedKey=c.name;});
        star.setOnClickListener(v->choose(c,true));
        r.setTag(c.name);channelRows.add(r);
        r.setOnFocusChangeListener((v,f)->{if(f)selectedKey=c.name;});
        r.setOnClickListener(v->{selectedKey=c.name;if(c.sources.size()==1)open(c.sources.get(0));else choose(c,false);});
        r.setOnLongClickListener(v->{choose(c,true);return true;});
        updateStar(c,star);
    }
    private void updateStar(Catalog.Channel c,TextView star) {
        int count=0;
        for(Catalog.Source s:c.sources)if(catalog.isFavorite(s))count++;
        star.setText(count==0?"☆":"★");
        star.setTextColor(count==0?0xFFB4C3D1:0xFFFFD277);
        star.setContentDescription("Favoritos de "+c.name+": "+count+" de "+c.sources.size());
    }
    private void choose(Catalog.Channel c,boolean favorite) {
        String[] labels=new String[c.sources.size()];
        boolean[] checked=new boolean[labels.length];
        for(int i=0;i<labels.length;i++){
            Catalog.Source s=c.sources.get(i);
            checked[i]=catalog.isFavorite(s);
            labels[i]=s.label+(favorite?"":checked[i]?"  ★":"");
        }
        AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle(favorite?"Favoritos · "+c.name:c.name);
        if(favorite){
            dialog.setMultiChoiceItems(labels,checked,(d,w,isChecked)->checked[w]=isChecked)
                .setPositiveButton("Guardar",(d,w)->{
                    for(int i=0;i<checked.length;i++)if(checked[i]!=catalog.isFavorite(c.sources.get(i)))catalog.toggle(c.sources.get(i));
                    refreshQuick();toast("Favoritos actualizados");
                });
        }else dialog.setItems(labels,(d,w)->open(c.sources.get(w)))
            .setNeutralButton("Favoritos",(d,w)->choose(c,true));
        dialog.setNegativeButton("Cancelar",null).show();
    }
    private void refreshQuick() {
        for(java.util.Map.Entry<Catalog.Channel,TextView> e:stars.entrySet())updateStar(e.getKey(),e.getValue());
        Catalog.Source last=catalog.last();
        List<Catalog.Source> favorites=new ArrayList<>();
        for(Catalog.Source s:catalog.all.values())if(catalog.isFavorite(s))favorites.add(s);
        StringBuilder state=new StringBuilder(last==null?"":last.key());
        for(Catalog.Source s:favorites)state.append("\n").append(s.key());
        if(state.toString().equals(quickState)&&quick.getChildCount()>0)return;
        quickState=state.toString();
        View oldFocus=getCurrentFocus();Object oldTag=oldFocus==null?null:oldFocus.getTag();
        boolean restore=oldFocus!=null&&oldFocus.getParent()==quick;
        quick.removeAllViews();
        if(last!=null){section(quick,"Último acceso");shortcut(last,"↶",false);}
        section(quick,"Favoritos");
        if(favorites.isEmpty()){
            TextView empty=text("Usá la estrella ☆ de cada canal para agregar fuentes.",12,0xFFABB7C6);
            empty.setSingleLine(false);empty.setPadding(dp(8),0,dp(8),dp(6));quick.addView(empty);
        }else for(Catalog.Source s:favorites)shortcut(s,"★",true);
        if(restore&&tv){
            View target=oldTag==null?null:quick.findViewWithTag(oldTag);
            if(target==null&&!channelRows.isEmpty())target=channelRows.get(0);
            if(target!=null)target.requestFocus();
        }
    }
    private void shortcut(Catalog.Source s,String icon,boolean favorite) {
        View v=row(quick,s.name,s.type.equals("yt")?"YouTube":s.type.equals("radio")?"Radio":s.label,s.type.equals("radio")?s.label:(s.type.equals("yt")&&Catalog.clips(s.name)?"Programas / videos":""),s.logo,icon);
        v.setTag((favorite?"fav:":"last:")+s.key());
        v.setOnFocusChangeListener((w,focused)->{if(focused)selectedKey=(String)w.getTag();});
        v.setOnClickListener(w->open(s));
        v.setOnLongClickListener(w->{new AlertDialog.Builder(this).setTitle(s.name+" · "+s.label)
            .setMessage(catalog.isFavorite(s)?"¿Quitar este favorito?":"¿Agregar este favorito?")
            .setPositiveButton("Sí",(d,i)->{catalog.toggle(s);refreshQuick();}).setNegativeButton("Cancelar",null).show();return true;});
    }
    private void addExternalList() {
        section(content,"Listas externas");
        View r=row(content,"IPTV-org Argentina","VLC","Lista M3U completa",0,"↗");
        r.setTag("external:ar");channelRows.add(r);
        r.setOnFocusChangeListener((v,focused)->{if(focused)selectedKey="external:ar";});
        r.setOnClickListener(v->{
            Uri uri=Uri.parse(EXTERNAL_LIST);
            String[] types={"audio/x-mpegurl","application/x-mpegURL","video/*"};
            for(String type:types)try{
                startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(uri,type).setPackage(VLC));return;
            }catch(ActivityNotFoundException ignored){}
            try{startActivity(new Intent(Intent.ACTION_VIEW,uri).setPackage(VLC));}
            catch(ActivityNotFoundException e){toast("Instalá VLC para abrir la lista IPTV");}
        });
    }
    private void addFooter() {
        TextView help=text(tv?"YouTube: presioná Atrás varias veces (aprox. 4) para volver.":"YouTube: usá Atrás para regresar.",11,0xFFABB7C6);
        help.setSingleLine(false);help.setPadding(dp(4),dp(4),dp(4),0);root.addView(help);
        LinearLayout f=new LinearLayout(this);f.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
        f.setFocusable(true);f.setClickable(true);f.setBackground(background());f.setId(View.generateViewId());
        ImageView im=new ImageView(this);im.setImageResource(R.drawable.mirada_nerd);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(20),dp(20));p.rightMargin=dp(6);f.addView(im,p);
        f.addView(text("Mirada Nerd · www.marchiori.ar",12,0xFFABB7C6),new LinearLayout.LayoutParams(-2,-1));
        f.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.marchiori.ar")));}catch(ActivityNotFoundException e){toast("No hay navegador disponible");}});
        root.addView(f,new LinearLayout.LayoutParams(-1,dp(tv?28:36)));footer=f;
        if(!channelRows.isEmpty()){View last=channelRows.get(channelRows.size()-1);last.setNextFocusDownId(f.getId());f.setNextFocusUpId(last.getId());}
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private void open(Catalog.Source s) {
        if(s.type.equals("radio")){
            Intent i=new Intent(this,RadioActivity.class);i.putExtra("source",s.key());startActivity(i);return;
        }
        if(s.type.equals("yt")){
            Uri uri=Uri.parse(BASE+s.url);
            String[] packages=tv?new String[]{TV_YT,MOBILE_YT}:new String[]{MOBILE_YT,TV_YT};
            for(String pkg:packages)try{
                startActivity(new Intent(Intent.ACTION_VIEW,uri).setPackage(pkg));catalog.setLast(s);return;
            }catch(ActivityNotFoundException ignored){}
            toast("No se encontró YouTube para este dispositivo");
        }else try{
            Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(Uri.parse(s.url),"video/*");i.setPackage(VLC);
            startActivity(i);catalog.setLast(s);
        }catch(ActivityNotFoundException e){toast("Instalá VLC para abrir las señales IPTV");}
    }
}
