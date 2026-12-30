package range;

import java.util.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public final class Overlay {
    private static final Set<BeaconBlockEntity> beacons =
        Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<BlockPos, Double> overrides = new HashMap<>();
    private record Base(long tick, double radius, String label) {}
    private static final Map<BeaconBlockEntity, Base> bases = new WeakHashMap<>();

    private static String baseLabel(ClientLevel level, BeaconBlockEntity beacon, double radius) {
        long now = level.getGameTime();
        Base cached = bases.get(beacon);
        if (cached != null && cached.radius == radius && now >= cached.tick && now - cached.tick < 20)
            return cached.label;
        String label = Radius.material(radius);
        var expected = switch (label) {
            case "Eisen" -> Blocks.IRON_BLOCK;
            case "Gold" -> Blocks.GOLD_BLOCK;
            case "Smaragd" -> Blocks.EMERALD_BLOCK;
            case "Diamant" -> Blocks.DIAMOND_BLOCK;
            case "Netherit" -> Blocks.NETHERITE_BLOCK;
            default -> null;
        };
        BlockPos p = beacon.getBlockPos();
        if (expected != null) {
            outer: for (int i=1; i<=4; i++)
                for (BlockPos b : BlockPos.betweenClosed(p.offset(-i,-i,-i), p.offset(i,-i,i)))
                    if (level.getBlockState(b).getBlock() != expected) {
                        label = "";
                        break outer;
                    }
        }
        bases.put(beacon, new Base(now, radius, label));
        return label;
    }
    private static final String HELP = "/brange [fokus|alle|auto|Radius] [X Y Z] oder /brange zum Umschalten";
    private static Double fallback;
    private static final SessionToggle<ClientPacketListener> visibility = new SessionToggle<>();
    private static java.lang.ref.WeakReference<ClientLevel> world = new java.lang.ref.WeakReference<>(null);

    public static void track(BeaconBlockEntity beacon) {
        beacons.add(beacon);
    }

    private static void sync(ClientLevel level) {
        if (world.get() != level) {
            world = new java.lang.ref.WeakReference<>(level);
            overrides.clear();
            fallback = null; focus=false; title="";
        }
    }

    public static void command(String[] args) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        sync(mc.level);
        String result;
        try {
            if (args.length == 1) {
                result = visibility.toggle(mc.getConnection()) ? "Anzeige an" : "Anzeige aus";
            } else if (args.length==2 && (args[1].equalsIgnoreCase("fokus") || args[1].equalsIgnoreCase("alle"))) {
                focus=args[1].equalsIgnoreCase("fokus");
                if(!visibility.enabled(mc.getConnection())) visibility.toggle(mc.getConnection());
                result=focus?"Einzelansicht · /brange alle für Übersicht":"Gesamtübersicht";
            } else if (args.length == 2 || args.length == 5) {
                Double value = args[1].equalsIgnoreCase("auto") ? null :
                    Double.valueOf(args[1].replace(',', '.'));
                if (value != null && !Radius.valid(value)) throw new NumberFormatException();
                String target = "Standard";
                if (args.length == 5) {
                    BlockPos pos = new BlockPos(Integer.parseInt(args[2]), Integer.parseInt(args[3]),
                                                Integer.parseInt(args[4]));
                    if (value == null) overrides.remove(pos);
                    else overrides.put(pos, value);
                    target = pos.toShortString();
                } else {
                    fallback = value;
                }
                result = target + " → " + (value == null ? "Automatisch" : value + " Blöcke");
            } else result = HELP;
        } catch (NumberFormatException e) {
            result = HELP;
        }
        mc.player.sendSystemMessage(Component.literal("[Beacon Range] " + result));
    }

    private record Entry(BeaconBlockEntity beacon, Radius range, AABB area, boolean inside, double aim) {}
    private static boolean focus;
    private static String title="";
    private static List<String> powers=List.of();
    private static Set<Outline.Rect> previous=Set.of();
    private static List<Outline.Edge> lines=List.of();
    private static int tint;

    public static void hud(net.minecraft.client.gui.GuiGraphicsExtractor g) {
        Minecraft mc=Minecraft.getInstance();
        if (mc.level==null || world.get()!=mc.level || !visibility.enabled(mc.getConnection())
                || mc.gui.hud.isHidden() || title.isEmpty() || mc.gui.screen()!=null) return;
        var font=mc.font;
        List<String> rows=new ArrayList<>();
        rows.add(title);
        String line="";
        for(String power:powers) {
            String next=line.isEmpty()?power:line+"  ·  "+power;
            if(!line.isEmpty() && font.width(next)>Math.min(285,g.guiWidth()-24)) {
                rows.add(line);
                line=power;
            } else line=next;
        }
        if(!line.isEmpty()) rows.add(line);
        int x=g.guiWidth()/2, w=rows.stream().mapToInt(font::width).max().orElse(0)/2+7;
        g.fill(x-w,6,x+w,12+11*rows.size(),0xCA101923);
        g.fill(x-w,6,x-w+2,12+11*rows.size(),tint);
        for(int i=0;i<rows.size();i++) g.centeredText(font,rows.get(i),x,10+11*i,i==0?tint:0xFFF6F8FF);
    }

    public static void draw() {
        Minecraft mc=Minecraft.getInstance();
        title="";
        if(mc.level==null || mc.player==null || !visibility.enabled(mc.getConnection()) || mc.gui.hud.isHidden()) return;
        sync(mc.level);
        var camera=mc.gameRenderer.mainCamera();
        var eye=camera.position();
        var dir=camera.forwardVector();
        var look=new Vec3(dir.x(),dir.y(),dir.z());
        List<Entry> all=new ArrayList<>();
        for(BeaconBlockEntity beacon:beacons) {
            if(beacon.isRemoved() || beacon.getLevel()!=mc.level || beacon.getBeamSections().isEmpty()) continue;
            BlockPos pos=beacon.getBlockPos();
            BeaconData data=(BeaconData)beacon;
            if(data.beaconrange$tier()<1) continue;
            Radius r=Radius.resolve(data.beaconrange$tier(),data.beaconrange$radius(),overrides.get(pos),fallback);
            AABB area=new AABB(pos).inflate(r.blocks()).expandTowards(0,mc.level.getHeight(),0);
            Vec3 delta=Vec3.atCenterOf(pos).subtract(eye);
            double distance=delta.length();
            double alignment=delta.normalize().dot(look);
            double aim=alignment>0.96 ? 1-alignment : 1+distance;
            all.add(new Entry(beacon,r,area,area.intersects(mc.player.getBoundingBox()),aim));
        }
        tint=0xFF72E6FF;
        powers=List.of();
        if(all.isEmpty()) { title="Keine aktiven Beacons geladen"; return; }
        var effects=new TreeMap<String,Integer>();
        Set<Outline.Rect> areas=new HashSet<>();
        double y=mc.player.getY()+0.08;
        boolean inRange=focus;
        if(focus) {
            Entry e=Collections.min(all,Comparator.comparingDouble(Entry::aim));
            var pos=e.beacon.getBlockPos();
            var r=e.range;
            String material=r.source().equals("Paper")?baseLabel(mc.level,e.beacon,r.blocks()):"";
            tint=r.color();
            title=(material.isEmpty()?r.source():material)+"  ·  "+java.math.BigDecimal.valueOf(r.blocks()).stripTrailingZeros().toPlainString()
                +" Blöcke  ·  "+(e.inside?"innen":"außen");
            ((BeaconData)e.beacon).beaconrange$effects(effects);
            y=Math.clamp(y,e.area.minY,e.area.maxY);
            areas.add(rect(e.area));
            Gizmos.cuboid(new AABB(pos).inflate(0.04),GizmoStyle.stroke(tint,2f)).setAlwaysOnTop();
            Gizmos.billboardTextOverBlock(pos.toShortString(),pos,0,tint,0.28f).setAlwaysOnTop();
        } else {
            int inside=0;
            for(var e:all) {
                if(e.area.minY>=mc.player.getBoundingBox().maxY || e.area.maxY<=mc.player.getBoundingBox().minY) continue;
                areas.add(rect(e.area));
                if(e.inside) {
                    inside++;
                    ((BeaconData)e.beacon).beaconrange$effects(effects);
                }
            }
            title="In Reichweite  "+inside+" / "+all.size()+"  ·  /brange fokus";
            if(inside>0) { tint=0xFF79F2B1; inRange=true; }
        }
        if(!areas.equals(previous)) {
            previous=areas;
            lines=Outline.union(areas);
        }
        for(var edge:lines)
            Gizmos.line(new Vec3(edge.x0(),y,edge.z0()),new Vec3(edge.x1(),y,edge.z1()),tint,2f).setAlwaysOnTop();
        if(effects.isEmpty()) powers=List.of(inRange ? "Effekte unbekannt oder aus":"Außerhalb der Reichweite");
        else powers=effects.entrySet().stream().map(e->e.getKey()+(e.getValue()==2?" II":" I")).toList();
    }

    private static Outline.Rect rect(AABB a) { return new Outline.Rect(a.minX,a.minZ,a.maxX,a.maxZ); }
}
