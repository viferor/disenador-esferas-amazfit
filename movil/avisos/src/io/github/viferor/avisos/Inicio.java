package io.github.viferor.avisos;
import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
public class Inicio extends Activity{
private final Handler h=new Handler(Looper.getMainLooper());
private LinearLayout v;
private int faltan;
@Override protected void onCreate(Bundle b){
super.onCreate(b);
Sonar.canal(this);
ScrollView s=new ScrollView(this);
v=Ui.columna(this);
int p=Ui.dp(this,20);
v.setPadding(p,p,p,p*2);
s.addView(v);
setContentView(s);
}
@Override protected void onResume(){super.onResume();Sonar.canal(this);refresca();}
@Override protected void onPause(){super.onPause();h.removeCallbacksAndMessages(null);}
@Override public void onRequestPermissionsResult(int r,String[] p,int[] g){
super.onRequestPermissionsResult(r,p,g);
if(g.length>0&&g[0]!=0&&!shouldShowRequestPermissionRationale(p[0]))abre(new Intent(r==2?Settings.ACTION_APP_NOTIFICATION_SETTINGS:Settings.ACTION_APPLICATION_DETAILS_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()),r!=2);
}
private void refresca(){
h.removeCallbacksAndMessages(null);
new Thread(()->{
Agenda.programa(this);
List<Aviso> l=Agenda.proximos(this);
int n=Agenda.visibles(this).size();
runOnUiThread(()->{if(!isDestroyed())pinta(l,n);});
}).start();
}
private void pinta(List<Aviso> l,int n){
v.removeAllViews();
v.addView(Ui.texto(this,"Avisos",32,Ui.BLANCO,true));
if(n>0){
Button b=Ui.boton(this,n==1?"Tienes un aviso sin quitar":"Tienes "+n+" avisos sin quitar",true);
b.setOnClickListener(x->startActivity(new Intent(this,Pantalla.class)));
v.addView(b,Ui.ancho(this,12));
}
faltan=0;
LinearLayout a=Ui.columna(this);
ajustes(a);
v.addView(Ui.texto(this,faltan==0?"Todo listo. Los avisos saldrán a pantalla completa.":faltan==1?"Falta un ajuste para que no se te escape nada:":"Faltan "+faltan+" ajustes para que no se te escape nada:",17,faltan==0?0xFF6FE0A0:Ui.ACENTO,false),Ui.ancho(this,8));
v.addView(a,Ui.ancho(this,0));
Button t=Ui.boton(this,"Probar en 10 segundos",faltan==0);
t.setOnClickListener(x->{new Thread(()->Agenda.prueba(this)).start();Toast.makeText(this,"Bloquea el móvil ahora",Toast.LENGTH_LONG).show();});
v.addView(t,Ui.ancho(this,20));
LinearLayout c=Ui.carta(this);
Switch s=new Switch(this);
s.setText("Avisar también de los demás eventos del calendario");
s.setTextSize(17);
s.setTextColor(Ui.BLANCO);
s.setChecked(Agenda.todos(this));
s.setOnCheckedChangeListener((x,o)->{Agenda.todos(this,o);refresca();});
c.addView(s,Ui.ancho(this,0));
c.addView(Ui.texto(this,"Apagado: solo los recordatorios que creas en el reloj. Los eventos de todo el día nunca suenan.",14,Ui.GRIS,false),Ui.ancho(this,6));
v.addView(c,Ui.ancho(this,20));
v.addView(Ui.texto(this,"Próximos avisos",20,Ui.BLANCO,true),Ui.ancho(this,24));
if(l.isEmpty())v.addView(Ui.texto(this,!Agenda.permiso(this)?"Primero da permiso para leer el calendario.":"No hay ninguno en los próximos 30 días. Si creaste uno en el reloj, abre allí Recordatorios con el móvil cerca y espera unos minutos a que se sincronice Google Calendar.",15,Ui.GRIS,false),Ui.ancho(this,8));
for(Aviso x:l.subList(0,Math.min(30,l.size()))){
LinearLayout f=Ui.carta(this);
f.addView(Ui.texto(this,x.t,17,Ui.BLANCO,true));
f.addView(Ui.texto(this,Ui.cuando(this,x.a)+(x.a<x.c?" · "+Ui.dura((x.c-x.a)/60000)+" antes":""),15,Ui.GRIS,false));
v.addView(f,Ui.ancho(this,8));
}
h.postDelayed(this::refresca,15000);
}
private void fila(LinearLayout a,String t,String d,String b,Runnable r){
faltan++;
LinearLayout f=Ui.carta(this);
f.addView(Ui.texto(this,t,17,Ui.BLANCO,true));
f.addView(Ui.texto(this,d,15,Ui.GRIS,false),Ui.ancho(this,4));
Button x=Ui.boton(this,b,true);
x.setOnClickListener(y->r.run());
f.addView(x,Ui.ancho(this,10));
a.addView(f,Ui.ancho(this,10));
}
private void ajustes(LinearLayout a){
int s=Build.VERSION.SDK_INT;
NotificationManager n=getSystemService(NotificationManager.class);
AudioManager m=getSystemService(AudioManager.class);
if(!Agenda.permiso(this))fila(a,"Calendario","Para saber a qué hora avisarte. Los datos no salen del móvil.","Permitir",()->requestPermissions(new String[]{Manifest.permission.READ_CALENDAR},1));
if(!n.areNotificationsEnabled())fila(a,"Notificaciones","Android las exige para abrir la pantalla del aviso.","Permitir",()->{
if(s>=33)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},2);
else abre(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()),false);
});
if(s>=34&&!n.canUseFullScreenIntent())fila(a,"Pantalla completa","Para que el aviso salga con el móvil bloqueado.","Activar",()->abre(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT),true));
if(!Settings.canDrawOverlays(this))fila(a,"Mostrar sobre otras apps","Para que el aviso salga también mientras usas el móvil. Busca «Avisos» en la lista. Si sale en gris: Ajustes > Aplicaciones > Avisos > menú ⋮ > Permitir ajustes restringidos.","Activar",()->abre(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION),true));
if(s>=31&&!getSystemService(AlarmManager.class).canScheduleExactAlarms())fila(a,"Alarmas","Para avisarte a la hora exacta.","Activar",()->abre(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM),true));
if(!getSystemService(PowerManager.class).isIgnoringBatteryOptimizations(getPackageName()))fila(a,"Batería","Para que el móvil no cierre la app mientras duerme.","Permitir",()->abre(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS),true));
if(!n.isNotificationPolicyAccessGranted())fila(a,"No molestar","Para que el aviso salga aunque tengas No molestar puesto. Busca «Avisos» en la lista.","Activar",()->abre(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS),false));
else if(s>=28&&(n.getNotificationPolicy().priorityCategories&NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS)==0||n.getCurrentInterruptionFilter()==NotificationManager.INTERRUPTION_FILTER_NONE)fila(a,"No molestar silencia las alarmas","El aviso saldrá en pantalla, pero sin sonido. Permite las alarmas en los ajustes de No molestar.","Abrir ajustes",()->abre(new Intent("android.settings.ZEN_MODE_SETTINGS"),false));
int max=m.getStreamMaxVolume(AudioManager.STREAM_ALARM);
if(m.getStreamVolume(AudioManager.STREAM_ALARM)<=max/5)fila(a,"Volumen de alarma muy bajo","Los avisos suenan con el volumen de las alarmas.","Subirlo",()->{m.setStreamVolume(AudioManager.STREAM_ALARM,Math.round(max*.7f),0);refresca();});
String f=Build.MANUFACTURER.toLowerCase();
if((f.contains("xiaomi")||f.contains("redmi")||f.contains("poco"))&&!Agenda.p(this).getBoolean("xiaomi",false))fila(a,"Ajustes de Xiaomi","En la ficha de la app activa «Inicio automático» y, en «Otros permisos», «Mostrar en pantalla de bloqueo» y «Abrir ventanas en segundo plano».","Abrir la ficha",()->{Agenda.p(this).edit().putBoolean("xiaomi",true).commit();abre(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS),true);});
}
private void abre(Intent i,boolean paquete){
if(paquete)i.setData(Uri.parse("package:"+getPackageName()));
try{startActivity(i);}catch(Exception e){
try{startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));}catch(Exception x){Toast.makeText(this,"Abre Ajustes y busca Avisos",Toast.LENGTH_LONG).show();}
}
}
}
