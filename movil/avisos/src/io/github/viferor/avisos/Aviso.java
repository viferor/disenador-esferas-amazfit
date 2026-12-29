package io.github.viferor.avisos;
import org.json.JSONObject;
class Aviso{
String t,l,d="";long c,a,n;boolean z;int v;
Aviso(String t,String l,long c,long a){this.t=t;this.l=l;this.c=c;this.a=a;}
String k(){return a+"|"+t;}
JSONObject json()throws Exception{return new JSONObject().put("t",t).put("l",l).put("c",c).put("a",a).put("n",n).put("z",z).put("v",v).put("d",d);}
static Aviso de(JSONObject o){
Aviso x=new Aviso(o.optString("t"),o.optString("l"),o.optLong("c"),o.optLong("a"));
x.n=o.optLong("n");x.z=o.optBoolean("z");x.v=o.optInt("v");x.d=o.optString("d");return x;
}
}
