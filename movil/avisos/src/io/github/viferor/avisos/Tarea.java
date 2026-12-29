package io.github.viferor.avisos;
import android.app.job.JobParameters;
import android.app.job.JobService;
public class Tarea extends JobService{
@Override public boolean onStartJob(JobParameters p){
new Thread(()->{
try{Agenda.programa(this);}finally{
jobFinished(p,false);
if(p.getJobId()==2&&Agenda.permiso(this))Agenda.vigila(this);
}
}).start();
return true;
}
@Override public boolean onStopJob(JobParameters p){return true;}
}
