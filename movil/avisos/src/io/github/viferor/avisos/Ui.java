package io.github.viferor.avisos;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.format.DateFormat;
import android.text.format.DateUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
class Ui{
static final int FONDO=0xFF0B1220,CARTA=0xFF182236,ACENTO=0xFFFFB020,GRIS=0xFFA9B4C6,BLANCO=0xFFFFFFFF;
static final Locale ES=new Locale("es","ES");
static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
static float sp(Context c,int v){return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,v,c.getResources().getDisplayMetrics());}
static LinearLayout columna(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
static LinearLayout.LayoutParams ancho(Context c,int arriba){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(c,arriba);return p;}
static GradientDrawable forma(Context c,int color,int radio){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(c,radio));return g;}
static LinearLayout carta(Context c){LinearLayout l=columna(c);l.setBackground(forma(c,CARTA,16));int p=dp(c,16);l.setPadding(p,p,p,p);return l;}
static TextView texto(Context c,String s,int t,int color,boolean n){
TextView v=new TextView(c);
v.setText(s);v.setTextSize(t);v.setTextColor(color);
if(n)v.setTypeface(Typeface.DEFAULT_BOLD);
return v;
}
static Button boton(Context c,String s,boolean lleno){
Button b=new Button(c);
b.setText(s);b.setAllCaps(false);b.setTextSize(17);
b.setStateListAnimator(null);
b.setTextColor(lleno?FONDO:BLANCO);
b.setBackground(forma(c,lleno?ACENTO:0xFF2A3854,28));
b.setMinHeight(dp(c,56));
b.setGravity(Gravity.CENTER);
return b;
}
static String hora(Context c,long t){return new SimpleDateFormat(DateFormat.is24HourFormat(c)?"H:mm":"h:mm a",ES).format(new Date(t));}
static String cuando(Context c,long t){
String d=DateUtils.isToday(t)?"Hoy":DateUtils.isToday(t-Agenda.DIA)?"Mañana":DateUtils.isToday(t+Agenda.DIA)?"Ayer":new SimpleDateFormat("EEE d MMM",ES).format(new Date(t));
return d+", "+hora(c,t);
}
static String dura(long m){
if(m<60)return m+" min";
if(m<1440)return m/60+" h"+(m%60>0?" "+m%60+" min":"");
long d=(m+720)/1440;
return d+(d==1?" día":" días");
}
}
