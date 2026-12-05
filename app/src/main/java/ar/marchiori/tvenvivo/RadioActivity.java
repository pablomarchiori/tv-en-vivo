package ar.marchiori.tvenvivo;

import android.app.Activity;
import android.app.UiModeManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import java.util.List;

public class RadioActivity extends Activity {
    private Catalog catalog;
    private List<Catalog.Source> radios;
    private ExoPlayer player;
    private int index=0, shift=0;
    private boolean black=false,idle=false, tv=false;
    private FrameLayout root;
    private LinearLayout panel,controls;
    private ImageView logo;
    private TextView station, detail, metadata, status, hint;
    private Button play;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private final Runnable idleTask=()->{idle=true;controls.setVisibility(View.GONE);hint.setVisibility(View.GONE);move();};
    private final Runnable movement=new Runnable(){@Override public void run(){if(idle&&!black){move();handler.postDelayed(this,12000);}}};
    private void move(){
        int[] xs={0,-18,18,0,14,-14}, ys={-12,0,10,16,-16,0};
        int n=shift++%xs.length;panel.animate().translationX(dp(xs[n])).translationY(dp(ys[n])).setDuration(2000).start();
        handler.removeCallbacks(movement);handler.postDelayed(movement,12000);
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        UiModeManager mode=(UiModeManager)getSystemService(UI_MODE_SERVICE);
        tv=mode!=null&&mode.getCurrentModeType()==Configuration.UI_MODE_TYPE_TELEVISION;
        if(tv)setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        catalog=new Catalog(this);radios=catalog.radios;
        if(radios.isEmpty()){finish();return;}
        String key=state==null?getIntent().getStringExtra("source"):state.getString("source");
        for(int i=0;i<radios.size();i++)if(radios.get(i).key().equals(key))index=i;
        build();
        player=new ExoPlayer.Builder(this).build();
        player.setAudioAttributes(new AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(),true);
        player.addListener(new Player.Listener(){
            @Override public void onPlaybackStateChanged(int s){
                if(s==Player.STATE_BUFFERING)status.setText("Conectando…");
                else if(s==Player.STATE_READY)status.setText(player.getPlayWhenReady()?"● En vivo":"En pausa");
                else if(s==Player.STATE_ENDED)status.setText("Emisión finalizada");
            }
            @Override public void onIsPlayingChanged(boolean playing){
                play.setText(playing?"Pausar":"Reproducir");
                if(playing){status.setText("● En vivo");catalog.setLast(radios.get(index));}
                else if(player.getPlaybackState()==Player.STATE_READY)status.setText("En pausa");
            }
            @Override public void onMediaMetadataChanged(MediaMetadata m){
                String artist=m.artist==null?"":m.artist.toString();String title=m.title==null?"":m.title.toString();
                metadata.setText(artist.isEmpty()?title:title.isEmpty()?artist:artist+" · "+title);
            }
            @Override public void onPlayerError(PlaybackException e){
                status.setText("No se pudo reproducir la señal");play.setText("Reintentar");
            }
        });
        start();
        if(state!=null&&state.getBoolean("paused"))player.pause();
        wake();
    }
    private TextView text(String s,int size,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setMaxLines(2);return t;
    }
    private void build(){
        root=new FrameLayout(this);root.setBackgroundColor(Color.BLACK);
        panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setGravity(Gravity.CENTER);panel.setPadding(dp(22),dp(10),dp(22),dp(10));
        FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER);root.addView(panel,pp);
        status=text("Conectando…",14,0xFF92B4A7);panel.addView(status);
        logo=new ImageView(this);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);logo.setAlpha(0.72f);
        panel.addView(logo,new LinearLayout.LayoutParams(dp(tv?150:140),dp(tv?76:100)));
        station=text("",tv?26:23,0xFFB9C6C1);panel.addView(station);
        detail=text("",14,0xFF81978E);panel.addView(detail);
        metadata=text("",tv?18:16,0xFFB9C6C1);LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(-1,dp(48));panel.addView(metadata,mp);
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER);bar.setOrientation(LinearLayout.HORIZONTAL);
        for(int i=0;i<19;i++){View b=new View(this);b.setBackgroundColor(0xFF40655A);
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(4),dp(5+(int)(15*Math.sin((i+1)*0.29)*Math.sin((i+1)*0.29))));bp.setMargins(dp(2),0,dp(2),0);bar.addView(b,bp);}
        panel.addView(bar,new LinearLayout.LayoutParams(-1,dp(30)));
        controls=new LinearLayout(this);controls.setGravity(Gravity.CENTER);controls.setOrientation(LinearLayout.HORIZONTAL);
        Button prev=button("◀",()->change(-1));play=button("Pausar",()->toggle());Button next=button("▶",()->change(1));
        controls.addView(prev);controls.addView(play);controls.addView(next);panel.addView(controls);
        Button blank=button("Pantalla negra",()->blank());Button back=button("Volver",()->finish());
        LinearLayout more=new LinearLayout(this);more.setGravity(Gravity.CENTER);more.addView(blank);more.addView(back);
        // The secondary controls hide along with the primary controls in idle mode.
        LinearLayout allControls=new LinearLayout(this);allControls.setOrientation(LinearLayout.VERTICAL);allControls.setGravity(Gravity.CENTER);
        panel.removeView(controls);allControls.addView(controls);allControls.addView(more);panel.addView(allControls);controls=allControls;
        hint=text(tv?"OK: reproducir/pausar · ← → cambiar señal · Atrás: volver":"Tocá la pantalla para mostrar los controles",12,0xFF71877F);panel.addView(hint);
        setContentView(root);
        if(tv)play.requestFocus();
    }
    private Button button(String s,Runnable action){
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(13);b.setTextColor(0xFFD2DBD6);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF263832));
        b.setOnClickListener(v->{wake();action.run();});return b;
    }
    private void start(){
        Catalog.Source s=radios.get(index);station.setText(s.name);detail.setText(s.label);metadata.setText("");status.setText("Conectando…");
        Bitmap b=MainActivity.logo(this,s.logo);logo.setImageBitmap(b);logo.setVisibility(b==null?View.GONE:View.VISIBLE);
        MediaItem.Builder m=new MediaItem.Builder().setUri(s.url);
        if(s.url.contains(".m3u8"))m.setMimeType(MimeTypes.APPLICATION_M3U8);
        player.setMediaItem(m.build());player.prepare();player.play();
    }
    private void toggle(){
        if(player==null)return;
        if(player.getPlayerError()!=null||player.getPlaybackState()==Player.STATE_IDLE){start();return;}
        if(player.getPlayWhenReady())player.pause();else player.play();
    }
    private void change(int direction){index=(index+direction+radios.size())%radios.size();start();}
    private void wake(){
        black=false;idle=false;panel.setVisibility(View.VISIBLE);controls.setVisibility(View.VISIBLE);hint.setVisibility(View.VISIBLE);
        panel.animate().translationX(0).translationY(0).setDuration(150).start();
        handler.removeCallbacks(idleTask);handler.removeCallbacks(movement);handler.postDelayed(idleTask,30000);
    }
    private void blank(){
        black=true;idle=false;handler.removeCallbacks(idleTask);handler.removeCallbacks(movement);panel.setVisibility(View.INVISIBLE);
    }
    @Override public boolean dispatchTouchEvent(MotionEvent e){
        if(e.getAction()==MotionEvent.ACTION_DOWN&&(black||idle)){wake();return true;}
        if(e.getAction()==MotionEvent.ACTION_DOWN)wake();
        return super.dispatchTouchEvent(e);
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e){
        if(e.getAction()==KeyEvent.ACTION_DOWN && e.getKeyCode()!=KeyEvent.KEYCODE_BACK && tv){
            int k=e.getKeyCode();
            if(black||idle){wake();play.requestFocus();return true;}
            wake();
            if(k==KeyEvent.KEYCODE_DPAD_LEFT){change(-1);return true;}
            if(k==KeyEvent.KEYCODE_DPAD_RIGHT){change(1);return true;}
            if((k==KeyEvent.KEYCODE_DPAD_CENTER||k==KeyEvent.KEYCODE_ENTER)&&getCurrentFocus()==play){toggle();return true;}
        }
        if(e.getAction()==KeyEvent.ACTION_UP && tv && (e.getKeyCode()==KeyEvent.KEYCODE_DPAD_LEFT||e.getKeyCode()==KeyEvent.KEYCODE_DPAD_RIGHT))return true;
        return super.dispatchKeyEvent(e);
    }
    @Override protected void onSaveInstanceState(Bundle s){super.onSaveInstanceState(s);s.putString("source",radios.get(index).key());s.putBoolean("paused",player!=null&&!player.getPlayWhenReady());}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(player!=null){player.release();player=null;}super.onDestroy();}
}
