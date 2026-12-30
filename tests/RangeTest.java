import range.Radius;
import range.Outline;
import range.Outline.Rect;
import range.Powers;
import java.util.*;
import range.SessionToggle;

public class RangeTest {
    public static void main(String[] args) {
        Rect square=new Rect(0,0,10,10);
        assert Outline.union(List.of(square,square,new Rect(2,2,7,7))).size()==4;
        assert Outline.union(List.of(square,new Rect(10,0,20,10))).size()==4;
        assert Outline.union(List.of(square,new Rect(3,3,13,13))).size()==8;
        assert Outline.union(List.of(square,new Rect(12,0,20,10))).size()==8;
        var ring=Outline.union(List.of(new Rect(0,0,4,1),new Rect(0,3,4,4),
            new Rect(0,1,1,3),new Rect(3,1,4,3)));
        assert ring.size()==8;
        assert ring.stream().mapToDouble(e->Math.abs(e.x0()-e.x1())+Math.abs(e.z0()-e.z1())).sum()==24;
        var effects=new HashMap<String,Integer>();
        Powers.add(effects,4,"Tempo","Tempo");
        Powers.add(effects,4,"Tempo","Regeneration");
        Powers.add(effects,3,"Eile","Eile");
        Powers.add(effects,4,null,"Regeneration");
        assert effects.equals(Map.of("Tempo",2,"Regeneration",1,"Eile",1));
        int[] ranges = {50,85,120,185,250};
        String[] names = {"Eisen","Gold","Smaragd","Diamant","Netherit"};
        for (int i=0; i<ranges.length; i++) {
            var actual = Radius.resolve(4, ranges[i], null, 33d);
            assert actual.blocks()==ranges[i] && actual.source().equals("Paper");
            assert Radius.material(actual.blocks()).equals(names[i]);
        }
        assert Radius.material(85.1).isEmpty();
        var display = new SessionToggle<Object>();
        Object first = new Object(), rejoined = new Object();
        assert !display.enabled(null);
        assert !display.enabled(first);
        assert display.toggle(first);
        assert display.enabled(first);
        assert !display.enabled(rejoined);
        assert display.toggle(rejoined);
        assert !display.toggle(rejoined);
        assert !display.enabled(rejoined);
        for (int i = 1; i <= 4; i++)
            assert Radius.resolve(i, -1, null, null).blocks() == (i+1)*10;
        assert Radius.resolve(4, 76.5, null, 90d).blocks() == 76.5;
        assert Radius.resolve(4, 76.5, 33d, 90d).blocks() == 33;
        assert Radius.resolve(4, Double.NaN, null, 90d).blocks() == 90;
        assert Radius.resolve(4, 0, null, null).blocks() == 0;
        assert !Radius.valid(Double.POSITIVE_INFINITY);
        System.out.println("Range tests passed");
    }
}
