package io.github.viferor.avisos;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class Receptor extends BroadcastReceiver{
@Override public void onReceive(Context c,Intent i){
PendingResult r=goAsync();
new Thread(()->{try{Agenda.programa(c,Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())?System.currentTimeMillis()+Agenda.MIN:Long.MAX_VALUE);}finally{r.finish();}}).start();
}
}
