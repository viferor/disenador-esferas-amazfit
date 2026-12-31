package io.github.viferor.avisos;
import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract;
import android.text.Html;
import android.util.Log;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;
class Agenda{
static final String MARCA="Creado por Recordatorios del reloj";
static boolean fallo;
static final long MIN=60000,HORA=60*MIN,DIA=24*HORA,INSISTE=5*MIN,LUEGO=6*HORA;
static SharedPreferences p(Context c){return c.getSharedPreferences("avisos",0);}
static boolean permiso(Context c){return c.checkSelfPermission(Manifest.permission.READ_CALENDAR)==PackageManager.PERMISSION_GRANTED;}
static boolean todos(Context c){return p(c).getBoolean("todos",false);}
static synchronized void todos(Context c,boolean v){p(c).edit().putBoolean("todos",v).putLong("desde",System.currentTimeMillis()).commit();}
static synchronized void prueba(Context c){p(c).edit().putLong("prueba",System.currentTimeMillis()+10000).commit();programa(c);}
static synchronized List<Aviso> activos(Context c){
List<Aviso> l=new ArrayList<>();
try{JSONArray a=new JSONArray(p(c).getString("activos","[]"));for(int i=0;i<a.length();i++)l.add(Aviso.de(a.getJSONObject(i)));}catch(Exception e){Log.e("Avisos","activos",e);}
return l;
}
static List<Aviso> visibles(Context c){
List<Aviso> l=activos(c);
for(Iterator<Aviso> i=l.iterator();i.hasNext();)if(i.next().z)i.remove();
return l;
}
private static void guarda(Context c,List<Aviso> l){
JSONArray a=new JSONArray();
try{for(Aviso x:l)a.put(x.json());}catch(Exception e){Log.e("Avisos","guarda",e);}
p(c).edit().putString("activos",a.toString()).commit();
}
private static JSONObject hechos(Context c){try{return new JSONObject(p(c).getString("hechos","{}"));}catch(Exception e){return new JSONObject();}}
static synchronized void quita(Context c,String k){
List<Aviso> l=activos(c);
for(Iterator<Aviso> i=l.iterator();i.hasNext();)if(i.next().k().equals(k))i.remove();
JSONObject h=hechos(c),n=new JSONObject();
long corte=System.currentTimeMillis()-3*DIA;
try{
for(Iterator<String> i=h.keys();i.hasNext();){String q=i.next();if(h.getLong(q)>corte)n.put(q,h.getLong(q));}
n.put(k,System.currentTimeMillis());
}catch(Exception e){Log.e("Avisos","quita",e);}
p(c).edit().putString("hechos",n.toString()).commit();
guarda(c,l);
programa(c);
}
static synchronized void aplaza(Context c,String k,long m){
List<Aviso> l=activos(c);
for(Aviso x:l)if(x.k().equals(k)){x.z=true;x.v=0;x.n=System.currentTimeMillis()+m*MIN;}
guarda(c,l);
programa(c);
}
static synchronized List<Aviso> lee(Context c,long desde,long hasta){
fallo=false;
List<Aviso> l=new ArrayList<>();
Set<String> ya=new HashSet<>();
long pr=p(c).getLong("prueba",0);
if(pr>=desde&&pr<=hasta)mete(l,ya,new Aviso("Prueba de Avisos","",pr,pr));
if(!permiso(c))return l;
Uri.Builder u=CalendarContract.Instances.CONTENT_URI.buildUpon();
ContentUris.appendId(u,desde);
ContentUris.appendId(u,hasta+28*DIA);
String[] col={"event_id","begin","title","eventLocation","description","selfAttendeeStatus","eventStatus"};
String donde="allDay=0"+(todos(c)?"":" AND description LIKE '%"+MARCA+"%'");
Map<Long,List<Integer>> rec=new HashMap<>();
try(Cursor q=c.getContentResolver().query(u.build(),col,donde,null,"begin ASC")){
if(q==null)throw new IllegalStateException("sin calendario");
while(q.moveToNext()){
if(q.getInt(5)==CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED||q.getInt(6)==CalendarContract.Events.STATUS_CANCELED&&!q.isNull(6))continue;
long id=q.getLong(0),b=q.getLong(1);
if(!rec.containsKey(id))rec.put(id,recordatorios(c,id));
String t=q.getString(2),d=q.getString(4);
boolean reloj=d!=null&&d.contains(MARCA);
Set<Integer> m=new HashSet<>(rec.get(id));
if(reloj||m.isEmpty())m.add(0);
for(int x:m){
long a=b-x*MIN;
if(a<desde||a>hasta)continue;
Aviso n=new Aviso(t==null||t.trim().isEmpty()?"Aviso":t.trim(),q.isNull(3)?"":q.getString(3),b,a);
if(reloj)n.d=nota(d);
mete(l,ya,n);
}
}
}catch(Exception e){fallo=true;Log.e("Avisos","lee",e);}
l.sort((x,y)->Long.compare(x.a,y.a));
return l;
}
static String nota(String d){
if(d.matches("(?is).*<(br|a |p|html-blob|span|div)\\b.*"))d=Html.fromHtml(d,Html.FROM_HTML_MODE_COMPACT).toString();
int i=d.indexOf(MARCA);
if(i<0)return "";
d=d.substring(i+MARCA.length());
String f=". Se actualiza solo.";
return (d.startsWith(f)?d.substring(f.length()):d).trim();
}
static synchronized void espera(Context c){
List<Aviso> l=activos(c);
for(Aviso x:l)if(!x.z)x.n=System.currentTimeMillis()+INSISTE;
guarda(c,l);
programa(c);
}
private static void mete(List<Aviso> l,Set<String> ya,Aviso x){if(ya.add(x.k()))l.add(x);}
private static List<Integer> recordatorios(Context c,long id){
List<Integer> l=new ArrayList<>();
try(Cursor q=c.getContentResolver().query(CalendarContract.Reminders.CONTENT_URI,new String[]{"minutes","method"},"event_id=?",new String[]{""+id},null)){
while(q!=null&&q.moveToNext())if(q.getInt(1)<=1)l.add(Math.max(0,q.getInt(0)));
}
return l;
}
private static List<Aviso> pendientes(Context c,long ahora,long hasta){
SharedPreferences p=p(c);
long d=p.getLong("desde",0);
if(d==0&&permiso(c)){d=ahora;p.edit().putLong("desde",d).commit();}
if(d==0)d=ahora-MIN;
JSONObject h=hechos(c);
Set<String> act=new HashSet<>();
for(Aviso x:activos(c))act.add(x.k());
List<Aviso> l=new ArrayList<>();
for(Aviso x:lee(c,Math.max(d,ahora-12*HORA),hasta)){
if(h.has(x.k())||act.contains(x.k()))continue;
if(x.a<ahora-15*MIN&&x.a<x.c)continue;
l.add(x);
}
return l;
}
static synchronized List<Aviso> proximos(Context c){long t=System.currentTimeMillis();return pendientes(c,t,t+30*DIA);}
static synchronized boolean vence(Context c){
long t=System.currentTimeMillis();
List<Aviso> l=activos(c);
for(Aviso x:pendientes(c,t,t+2000)){x.n=0;l.add(x);}
boolean s=false;
for(Aviso x:l)if(x.n<=t+2000||x.n>t+LUEGO+MIN){x.n=t+INSISTE;x.z=false;x.v++;s=true;}
if(s)guarda(c,l);
return s;
}
static void programa(Context c){programa(c,Long.MAX_VALUE);}
static synchronized void programa(Context c,long tope){
long t=System.currentTimeMillis(),s=Long.MAX_VALUE;
for(Aviso x:activos(c))s=Math.min(s,x.n>t+LUEGO+MIN?t:x.n);
List<Aviso> l=pendientes(c,t,t+30*DIA);
if(!l.isEmpty())s=Math.min(s,l.get(0).a);
if(fallo){
long g=p(c).getLong("proximo",0);
if(g>t)s=Math.min(s,g);
s=Math.min(s,t+MIN);
}else p(c).edit().putLong("proximo",s==Long.MAX_VALUE?0:s).commit();
Log.i("Avisos","programa: "+l.size()+" pendientes, siguiente en "+(s==Long.MAX_VALUE?-1:(s-t)/1000)+" s"+(fallo?", lectura fallida":""));
s=Math.min(s,tope);
AlarmManager m=c.getSystemService(AlarmManager.class);
PendingIntent i=PendingIntent.getBroadcast(c,1,new Intent(c,Alarma.class).addFlags(Intent.FLAG_RECEIVER_FOREGROUND),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
if(s==Long.MAX_VALUE)m.cancel(i);
else{
s=Math.max(s,t+1000);
PendingIntent v=PendingIntent.getActivity(c,2,new Intent(c,Inicio.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
try{m.setAlarmClock(new AlarmManager.AlarmClockInfo(s,v),i);}
catch(SecurityException e){m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,s,i);}
}
trabajos(c);
}
static void trabajos(Context c){
JobScheduler j=c.getSystemService(JobScheduler.class);
ComponentName n=new ComponentName(c,Tarea.class);
if(j.getPendingJob(1)==null)j.schedule(new JobInfo.Builder(1,n).setPeriodic(30*MIN).setPersisted(true).build());
if(permiso(c)&&j.getPendingJob(2)==null)vigila(c);
}
static void vigila(Context c){
c.getSystemService(JobScheduler.class).schedule(new JobInfo.Builder(2,new ComponentName(c,Tarea.class)).addTriggerContentUri(new JobInfo.TriggerContentUri(CalendarContract.CONTENT_URI,JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS)).setTriggerContentUpdateDelay(1000).setTriggerContentMaxDelay(10000).build());
}
}
