package io.github.viferor.avisos;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.util.Log;
import java.util.List;
public class Sonar extends Service{
static final int ID=7;
static volatile boolean vivo;
private static Sonar yo;
private final Handler h=new Handler(Looper.getMainLooper());
private final AudioAttributes at=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
private MediaPlayer mp;
private AudioFocusRequest foco;
private PowerManager.WakeLock luz;
static void canal(Context c){
NotificationChannel n=new NotificationChannel("alarma","Avisos a pantalla completa",NotificationManager.IMPORTANCE_HIGH);
n.setSound(null,null);
n.setBypassDnd(true);
n.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
c.getSystemService(NotificationManager.class).createNotificationChannel(n);
}
@Override public IBinder onBind(Intent i){return null;}
@Override public int onStartCommand(Intent i,int f,int s){
yo=this;vivo=true;
canal(this);
List<Aviso> l=Agenda.visibles(this);
Intent v=new Intent(this,Pantalla.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
PendingIntent p=PendingIntent.getActivity(this,3,v,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
Notification n=new Notification.Builder(this,"alarma").setSmallIcon(R.drawable.campana).setColor(getColor(R.color.acento)).setContentTitle(l.isEmpty()?"Avisos":l.get(0).t).setContentText(l.size()>1?"Y "+(l.size()-1)+" más. Toca para verlos":"Toca para verlo y quitarlo").setCategory(Notification.CATEGORY_ALARM).setVisibility(Notification.VISIBILITY_PUBLIC).setOngoing(true).setAutoCancel(false).setContentIntent(p).setFullScreenIntent(p,true).build();
startForeground(ID,n);
if(l.isEmpty()){acaba(true);return START_NOT_STICKY;}
h.removeCallbacksAndMessages(null);
calla();
boolean primera=false;
for(Aviso x:l)primera|=x.v<=1;
long dura=primera?120000:60000;
luz=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"avisos:sonar");
luz.acquire(dura+10000);
if(!llamada())suena();
vibra();
abre();
Pantalla.refresca();
h.postDelayed(()->acaba(false),dura);
return START_NOT_STICKY;
}
private boolean llamada(){int m=getSystemService(AudioManager.class).getMode();return m==AudioManager.MODE_IN_CALL||m==AudioManager.MODE_IN_COMMUNICATION||m==AudioManager.MODE_RINGTONE;}
private void abre(){
if(!Pantalla.visible&&!llamada()&&Settings.canDrawOverlays(this)){
try{startActivity(new Intent(this,Pantalla.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_NO_USER_ACTION));}catch(Exception e){Log.e("Avisos","abre",e);}
}
h.postDelayed(this::abre,4000);
}
private void suena(){
foco=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).setAudioAttributes(at).build();
getSystemService(AudioManager.class).requestAudioFocus(foco);
Uri u=RingtoneManager.getActualDefaultRingtoneUri(this,RingtoneManager.TYPE_ALARM);
if(u==null||!toca(u))toca(Uri.parse("android.resource://"+getPackageName()+"/"+R.raw.tono));
}
private boolean toca(Uri u){
MediaPlayer m=new MediaPlayer();
try{m.setAudioAttributes(at);m.setDataSource(this,u);m.setLooping(true);m.prepare();m.start();mp=m;return true;}
catch(Exception e){Log.e("Avisos","toca",e);m.release();return false;}
}
private void vibra(){getSystemService(Vibrator.class).vibrate(VibrationEffect.createWaveform(new long[]{0,600,400,600,1400},0),at);}
private void calla(){
if(mp!=null){mp.release();mp=null;}
getSystemService(Vibrator.class).cancel();
if(foco!=null){getSystemService(AudioManager.class).abandonAudioFocusRequest(foco);foco=null;}
if(luz!=null){if(luz.isHeld())luz.release();luz=null;}
}
private void acaba(boolean todo){
h.removeCallbacksAndMessages(null);
calla();
vivo=false;yo=null;
stopForeground(todo?STOP_FOREGROUND_REMOVE:STOP_FOREGROUND_DETACH);
stopSelf();
Pantalla.refresca();
}
static void silencio(){if(yo!=null)yo.calla();}
static void pausa(Context c){Agenda.espera(c);if(yo!=null)yo.acaba(false);}
static void fin(Context c){
if(yo!=null)yo.acaba(true);
c.getSystemService(NotificationManager.class).cancel(ID);
}
@Override public void onDestroy(){h.removeCallbacksAndMessages(null);calla();if(yo==this){vivo=false;yo=null;}super.onDestroy();}
}
