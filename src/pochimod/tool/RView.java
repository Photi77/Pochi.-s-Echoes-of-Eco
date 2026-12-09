package pochimod.tool;
import pochimod.geo.world.*;import pochimod.geo.config.*;import pochimod.geo.landform.*;import java.util.*;
/** A close view of the petrified logs of a Rainbow Forest site: centre on the 64x64 square with most logs. args: seed pick out */
public class RView{public static void main(String[] a)throws Exception{long seed=Long.parseLong(a[0]);int pick=Integer.parseInt(a[1]);GeoWorld w=GeoWorld.of(seed,GeoConfig.defaults());
 var ss=w.landforms().sites("rainbow_forest",-40000,-40000,40000,40000);ss.sort(Comparator.comparingDouble(q->Math.hypot(q.x(),q.z())));Site s=ss.get(pick);RainbowForest rf=(RainbowForest)w.landforms().module("rainbow_forest");
 int best=-1,bx=0,bz=0;for(int dz=-(int)s.radius();dz<s.radius();dz+=16)for(int dx=-(int)s.radius();dx<s.radius();dx+=16){int n=0;for(int k=0;k<256;k++){double x=s.x()+dx+(k%16)*4-32,z=s.z()+dz+(k/16)*4-32;if(s.distance(x,z)<s.radius()&&rf.log(s,x,z)[1]>0)n++;}if(n>best){best=n;bx=(int)s.x()+dx;bz=(int)s.z()+dz;}}
 int n=200;LandformViewer v=new LandformViewer(w,bx-n/2,bz-n/2,n,false);double m=n/2.0,ey=v.top((int)m,(int)m);
 v.view(a[2],"logs.png",1400,900,m+40,ey+16,m+40,m-10,ey,m-10,65);v.view(a[2],"logs_low.png",1400,900,m+14,ey+4,m+14,m-20,ey+1,m-20,70);System.out.println("logs around "+bx+","+bz);}}
