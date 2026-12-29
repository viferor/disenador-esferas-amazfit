package io.github.viferor.avisos;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
public class Alarma extends BroadcastReceiver{
@Override public void onReceive(Context c,Intent i){
PendingResult r=goAsync();
new Thread(()->{
try{
if(Agenda.vence(c)){
if(!Sonar.vivo)c.getSystemService(NotificationManager.class).cancel(Sonar.ID);
c.startForegroundService(new Intent(c,Sonar.class));
}
}catch(Exception e){Log.e("Avisos","alarma",e);}
finally{try{Agenda.programa(c);}finally{r.finish();}}
}).start();
}
}
