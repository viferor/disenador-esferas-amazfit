package io.github.viferor.avisos;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class Receptor extends BroadcastReceiver{
@Override public void onReceive(Context c,Intent i){
PendingResult r=goAsync();
new Thread(()->{try{Agenda.programa(c);}finally{r.finish();}}).start();
}
}
