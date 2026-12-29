package io.github.viferor.avisos;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
class Mantener extends View{
private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
private final Path f=new Path();
private final String t;
private final Runnable r;
private float v;
private ValueAnimator a;
Mantener(Context c,String t,Runnable r){
super(c);
this.t=t;this.r=r;
setContentDescription("Quitar aviso");
setClickable(true);
setOnClickListener(x->{if(c.getSystemService(AccessibilityManager.class).isTouchExplorationEnabled())r.run();});
}
@Override public boolean onTouchEvent(MotionEvent e){
int k=e.getActionMasked();
if(k==MotionEvent.ACTION_DOWN){
a=ValueAnimator.ofFloat(0,1);
a.setDuration(800);
a.addUpdateListener(x->{v=(float)x.getAnimatedValue();invalidate();});
a.start();
postDelayed(fin,800);
}else if(k==MotionEvent.ACTION_UP||k==MotionEvent.ACTION_CANCEL)suelta();
return true;
}
private final Runnable fin=()->{performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);suelta();hecho();};
private void hecho(){r.run();}
private void suelta(){removeCallbacks(fin);if(a!=null)a.cancel();v=0;invalidate();}
@Override protected void onDraw(Canvas c){
float w=getWidth(),h=getHeight();
f.reset();
f.addRoundRect(0,0,w,h,h/2,h/2,Path.Direction.CW);
c.clipPath(f);
p.setColor(Ui.ACENTO);
c.drawRect(0,0,w,h,p);
p.setColor(0xFFFFFFFF);
c.drawRect(0,0,w*v,h,p);
p.setColor(Ui.FONDO);
p.setTextAlign(Paint.Align.CENTER);
p.setFakeBoldText(true);
p.setTextSize(Ui.sp(getContext(),20));
float m=p.measureText(t);
if(m>w*.9f)p.setTextSize(p.getTextSize()*w*.9f/m);
c.drawText(t,w/2,h/2-(p.ascent()+p.descent())/2,p);
}
}
