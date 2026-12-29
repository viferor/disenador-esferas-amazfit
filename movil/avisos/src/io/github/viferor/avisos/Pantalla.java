package io.github.viferor.avisos;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Date;
import java.util.List;
public class Pantalla extends Activity{
static volatile boolean visible;
private static Pantalla yo;
private final Handler h=new Handler(Looper.getMainLooper());
private TextView hora,titulo,detalle,mas;
private Mantener quitar;
private String k;
@Override protected void onCreate(Bundle b){
super.onCreate(b);
yo=this;
if(android.os.Build.VERSION.SDK_INT<27)getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
LinearLayout v=Ui.columna(this);
v.setGravity(Gravity.CENTER_HORIZONTAL);
v.setPadding(Ui.dp(this,24),Ui.dp(this,96),Ui.dp(this,24),Ui.dp(this,32));
hora=Ui.texto(this,"",64,Color.WHITE,false);
hora.setGravity(Gravity.CENTER);
v.addView(hora,Ui.ancho(this,0));
ScrollView s=new ScrollView(this);
s.setFillViewport(true);
LinearLayout m=Ui.columna(this);
m.setGravity(Gravity.CENTER);
titulo=Ui.texto(this,"",36,Color.WHITE,true);
detalle=Ui.texto(this,"",20,Ui.ACENTO,false);
mas=Ui.texto(this,"",16,Ui.GRIS,false);
for(TextView t:new TextView[]{titulo,detalle,mas}){t.setGravity(Gravity.CENTER);m.addView(t,Ui.ancho(this,12));}
s.addView(m);
v.addView(s,new LinearLayout.LayoutParams(-1,0,1));
quitar=new Mantener(this,"Mantén pulsado para quitar",this::quita);
v.addView(quitar,new LinearLayout.LayoutParams(-1,Ui.dp(this,88)));
TextView l=Ui.boton(this,"Recordar en 10 minutos",false);
l.setOnClickListener(x->{if(k!=null)Agenda.aplaza(this,k);sigue();});
v.addView(l,Ui.ancho(this,16));
setContentView(v);
pinta();
}
private void quita(){if(k!=null)Agenda.quita(this,k);sigue();}
private void sigue(){
if(Agenda.visibles(this).isEmpty()){Sonar.fin(this);finishAndRemoveTask();}
else{Sonar.silencio();pinta();}
}
private void pinta(){
List<Aviso> l=Agenda.visibles(this);
if(l.isEmpty()){finishAndRemoveTask();return;}
Aviso x=l.get(0);
k=x.k();
hora.setText(Ui.hora(this,System.currentTimeMillis()));
titulo.setText(x.t);
long f=(x.c-System.currentTimeMillis()+30000)/60000;
String d=Ui.cuando(this,x.c);
if(x.a<x.c&&f>0)d+="\nFalta "+Ui.dura(f);
detalle.setText(x.l==null||x.l.isEmpty()?d:d+"\n"+x.l);
mas.setText(l.size()>1?"Después "+(l.size()==2?"queda otro aviso":"quedan otros "+(l.size()-1)+" avisos"):"");
int q=WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
if(Sonar.vivo)getWindow().addFlags(q);else getWindow().clearFlags(q);
h.removeCallbacksAndMessages(null);
if(visible)h.postDelayed(this::pinta,5000);
}
static void refresca(){Pantalla p=yo;if(p!=null)p.runOnUiThread(p::pinta);}
@Override protected void onNewIntent(Intent i){super.onNewIntent(i);pinta();}
@Override protected void onStart(){super.onStart();visible=true;pinta();}
@Override protected void onStop(){super.onStop();visible=false;h.removeCallbacksAndMessages(null);}
@Override protected void onDestroy(){if(yo==this)yo=null;super.onDestroy();}
@Override public void onBackPressed(){}
@Override public boolean onKeyDown(int c,KeyEvent e){
if(c==KeyEvent.KEYCODE_VOLUME_DOWN||c==KeyEvent.KEYCODE_VOLUME_UP){Sonar.silencio();return true;}
return super.onKeyDown(c,e);
}
}
