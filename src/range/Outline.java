package range;
import java.util.*;

/** Sweep each axis. A boundary exists only where coverage changes between zero and positive. */
public final class Outline {
    public record Rect(double x0,double z0,double x1,double z1) {}
    public record Edge(double x0,double z0,double x1,double z1) {}
    public static List<Edge> union(Collection<Rect> rectangles) {
        List<Edge> edges = new ArrayList<>();
        for(boolean swap : new boolean[]{false,true}) {
            var events = new TreeMap<Double,Map<Double,Integer>>();
            for(Rect r : rectangles) {
                double lo=swap?r.z0:r.x0, hi=swap?r.z1:r.x1;
                double a=swap?r.x0:r.z0, b=swap?r.x1:r.z1;
                for(double x : new double[]{lo,hi}) {
                    var changes=events.computeIfAbsent(x,k->new HashMap<>());
                    changes.merge(a,x==lo?1:-1,Integer::sum);
                    changes.merge(b,x==lo?-1:1,Integer::sum);
                }
            }
            var active=new TreeMap<Double,Integer>();
            events.forEach((x,changes)->{
                changes.forEach((k,v)->active.putIfAbsent(k,0));
                int before=0,after=0;
                Double start=null;
                for(var entry:active.entrySet()) {
                    double y=entry.getKey();
                    before+=entry.getValue();
                    entry.setValue(entry.getValue()+changes.getOrDefault(y,0));
                    after+=entry.getValue();
                    if ((before==0)!=(after==0)) {
                        if(start==null) start=y;
                    } else if(start!=null) {
                        edges.add(swap?new Edge(start,x,y,x):new Edge(x,start,x,y));
                        start=null;
                    }
                }
                active.values().removeIf(n->n==0);
            });
        }
        return edges;
    }
}
