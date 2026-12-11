package dk.sablerelocationfix;

import java.util.*;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.ClickToLinkBlockItem.ClickToLinkData;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.schematic.SubLevelSchematicSerializationContext;
import dev.ryanhcode.sable.api.schematic.SubLevelSchematicSerializationContext.Type;
import dev.ryanhcode.sable.api.schematic.SubLevelSchematicSerializationContext.SchematicMapping;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.plot.ServerLevelPlot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** All references are scoped to the active Sable serialization transaction. */
public final class RelocationCore {
    public static final String LINK = "srf:display_link_v1";
    public static final String ANCHOR = "srf:display_target_v1";
    private static final ThreadLocal<Session> SESSION = new ThreadLocal<>();
    private static final int MAX_REFS = 100_000;
    private RelocationCore() {}
    public static void log(String s) { System.out.println("[SableRelocationFix] " + s); }
    public static SubLevelSchematicSerializationContext context() { return SubLevelSchematicSerializationContext.getCurrentContext(); }
    private static boolean type(SubLevelSchematicSerializationContext c, Type t) { return c != null && c.getType() == t; }
    public static boolean saving() { return type(context(),Type.SAVE); }
    public static boolean placing() { return type(context(),Type.PLACE); }
    public static int[] xyz(BlockPos p) { return new int[]{p.getX(),p.getY(),p.getZ()}; }
    public static BlockPos pos(int[] a) { if(a.length!=3) throw new IllegalArgumentException("invalid position"); return new BlockPos(a[0],a[1],a[2]); }
    public static BlockPos add(BlockPos a, BlockPos b) { return new BlockPos(Math.addExact(a.getX(),b.getX()),Math.addExact(a.getY(),b.getY()),Math.addExact(a.getZ(),b.getZ())); }
    public static BlockPos sub(BlockPos a, BlockPos b) { return new BlockPos(Math.subtractExact(a.getX(),b.getX()),Math.subtractExact(a.getY(),b.getY()),Math.subtractExact(a.getZ(),b.getZ())); }
    public static String dim(Level l) { return l.dimension().location().toString(); }
    private static String blockId(Level l, BlockPos p) { return BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).toString(); }
    private static SubLevel containing(Level l,BlockPos p) { return Sable.HELPER.getContaining(l,(Vec3i)p); }
    private record Ref(UUID id, BlockPos local) {} // null ID = root of native schematic
    private static CompoundTag encode(Ref r) {
        CompoundTag n = new CompoundTag();
        if(r.id()!=null) n.putUUID("id",r.id()); else n.putBoolean("root",true);
        n.putIntArray("pos",xyz(r.local())); return n;
    }
    private static Ref decode(CompoundTag n) {
        if(!n.contains("pos",11)) throw new IllegalArgumentException("missing pos");
        UUID id=n.hasUUID("id") ? n.getUUID("id") : null;
        if(id==null && !n.getBoolean("root")) throw new IllegalArgumentException("missing reference id");
        return new Ref(id,pos(n.getIntArray("pos")));
    }
    private static Ref reference(SubLevelSchematicSerializationContext c, Level level, BlockPos p, boolean root) {
        SubLevel sl=containing(level,p);
        if(sl!=null) {
            SchematicMapping m=c.getMapping(sl.getUniqueId());
            if(m!=null && m.newUUID()!=null && m.transform()!=null) {
                BlockPos local=m.transform().get(p);
                return local==null?null:new Ref(m.newUUID(),local);
            }
        }
        if(root && c.getBoundingBox()!=null && c.getBoundingBox().contains(p.getX(),p.getY(),p.getZ()) && c.getPlaceTransform()!=null) {
            BlockPos local=c.getPlaceTransform().get(p);
            return local==null?null:new Ref(null,local);
        }
        return null;
    }
    /** Capture only validated links to copied blocks; never guess from a distance. */
    public static void capture(BlockEntity be, CompoundTag n, boolean allowRoot) {
        if(!(be instanceof DisplayLinkBlockEntity) || n==null || !saving()) return;
        n.remove(LINK);
        try {
            Level l=be.getLevel(); if(l==null || !n.contains("TargetOffset",11)) return;
            BlockPos from=be.getBlockPos(), to=add(from,pos(n.getIntArray("TargetOffset")));
            if(from.equals(to) || !l.isLoaded(to)) return;
            Ref source=reference(context(),l,from,allowRoot), target=reference(context(),l,to,allowRoot);
            if(source==null || target==null) return;
            if(DisplayTarget.get(l,to)==null || l.getBlockEntity(to)==null) return;
            ClickToLinkData selected=be.components().get(AllDataComponents.CLICK_TO_LINK_DATA);
            if(selected!=null && (!to.equals(selected.selectedPos()) || !dim(l).equals(selected.selectedDim().toString()))) {
                log("capture skipped: inconsistent selected position at "+from); return;
            }
            CompoundTag marker=new CompoundTag();
            marker.put("from",encode(source)); marker.put("to",encode(target));
            marker.putIntArray("old",xyz(to)); marker.putString("old_dim",dim(l));
            marker.putString("block",blockId(l,to));
            n.put(LINK,marker);
        } catch(RuntimeException e) { log("capture skipped: "+e); }
    }
    private interface TagVisitor { void visit(CompoundTag n, BlockPos p); }
    private static void visitPlot(CompoundTag plot,TagVisitor visitor) {
        CompoundTag chunks=plot.getCompound("chunks");
        for(String key:chunks.getAllKeys()) {
            ListTag list=chunks.getCompound(key).getList("block_entities",10);
            for(int i=0;i<list.size();i++) {
                CompoundTag n=list.getCompound(i);
                if(!n.contains("x",99)||!n.contains("y",99)||!n.contains("z",99)) continue;
                visitor.visit(n,new BlockPos(n.getInt("x"),n.getInt("y"),n.getInt("z")));
            }
        }
    }
    /** Plot path: record actual display target positions as well as source references.
     * This deliberately avoids trusting a third party's nominal Y transform. */
    public static void savePlot(ServerLevelPlot plot,CompoundTag data) {
        if(!saving()||data==null) return;
        try {
            Level l=plot.getSubLevel().getLevel(); int[] counts={0,0};
            visitPlot(data,(n,p)->{
                n.remove(ANCHOR);
                if("create:display_link".equals(n.getString("id"))) {
                    n.remove(LINK); BlockEntity be=l.getBlockEntity(p);
                    if(be!=null) capture(be,n,false);
                    if(n.contains(LINK,10)) counts[0]++;
                }
                if(!l.isLoaded(p)||DisplayTarget.get(l,p)==null||l.getBlockEntity(p)==null) return;
                Ref r=reference(context(),l,p,false); if(r==null) return;
                n.put(ANCHOR,encode(r)); counts[1]++;
            });
            if(counts[0]+counts[1]>0) log("plot save: links="+counts[0]+" targets="+counts[1]);
        } catch(RuntimeException e) { log("plot save incomplete: "+e); }
    }
    private record Pending(ServerLevel level,BlockPos source,BlockEntity instance,CompoundTag marker,boolean plot) {}
    private record Actual(ServerLevel level,BlockPos position,UUID plotId) {}
    private static final class Session {
        final SubLevelSchematicSerializationContext ctx;
        final Map<Ref,Actual> anchors=new HashMap<>();
        final Set<Ref> ambiguous=new HashSet<>();
        final List<Pending> links=new ArrayList<>();
        boolean overflow;
        Session(SubLevelSchematicSerializationContext c){ctx=c;}
    }
    private static Session session() {
        SubLevelSchematicSerializationContext c=context();
        if(!type(c,Type.PLACE)) return null;
        Session s=SESSION.get(); if(s==null||s.ctx!=c){s=new Session(c);SESSION.set(s);} return s;
    }
    private static void queue(Session s,ServerLevel l,BlockPos p,CompoundTag n,boolean plot) {
        if(!n.contains(LINK,10)) return;
        if(s.links.size()>=MAX_REFS){s.overflow=true;return;}
        BlockEntity be=l.getBlockEntity(p);
        if(be instanceof DisplayLinkBlockEntity) s.links.add(new Pending(l,p,be,n.getCompound(LINK).copy(),plot));
    }
    public static void loadPlot(ServerLevelPlot plot,CompoundTag data) {
        Session s=session(); if(s==null||data==null) return;
        try {
            ServerLevel l=plot.getSubLevel().getLevel(); UUID plotId=plot.getSubLevel().getUniqueId();
            visitPlot(data,(n,p)->{
                try {
                    if(n.contains(ANCHOR,10)) {
                        Ref ref=decode(n.getCompound(ANCHOR));
                        SchematicMapping mapping=ref.id()==null?null:s.ctx.getMapping(ref.id());
                        if(mapping!=null && plotId.equals(mapping.newUUID())) {
                            if(s.anchors.size()>=MAX_REFS) s.overflow=true;
                            else {
                                Actual next=new Actual(l,p,plotId),prev=s.anchors.putIfAbsent(ref,next);
                                if(prev!=null&&!prev.equals(next)) s.ambiguous.add(ref);
                            }
                        }
                    }
                    queue(s,l,p,n,true);
                } catch(RuntimeException e) { log("plot reference skipped: "+e); }
            });
        } catch(RuntimeException e) { log("plot load collection failed: "+e); }
    }
    public static void placedSchematic(Level level,BlockPos p,CompoundTag n) {
        if(!(level instanceof ServerLevel l)||n==null||!placing()||!n.contains(LINK,10)) return;
        try { Session s=session(); if(s!=null) queue(s,l,p,n,false); }
        catch(RuntimeException e){log("schematic reference skipped: "+e);}
    }
    private static BlockPos mapped(SubLevelSchematicSerializationContext c,Ref r) {
        if(r.id()!=null) {
            SchematicMapping m=c.getMapping(r.id()); return m==null||m.transform()==null?null:m.transform().get(r.local());
        }
        if(c.getPlaceTransform()==null||c.getSetupTransform()==null) return null;
        BlockPos setup=c.getSetupTransform().get(r.local());
        return setup==null?null:c.getPlaceTransform().get(setup);
    }
    private static boolean mappedPlot(SubLevelSchematicSerializationContext c,Ref r,Level l,BlockPos p) {
        if(r.id()==null) return true;
        SchematicMapping m=c.getMapping(r.id()); SubLevel sl=containing(l,p);
        return m!=null&&sl!=null&&sl.getUniqueId().equals(m.newUUID());
    }
    /** Runs only once, when Sable releases its PLACE context. No tick listener. */
    public static void contextChanging(SubLevelSchematicSerializationContext next) {
        Session s=SESSION.get(); if(s==null||s.ctx==next) return;
        SESSION.remove();
        if(next!=null) {log("nested/replaced placement context: discarded pending references");return;}
        if(s.overflow){log("placement reference limit exceeded; no changes");return;}
        int fixed=0,skipped=0;
        for(Pending p:s.links) {
            try {if(repair(s,p)) fixed++; else skipped++;}
            catch(RuntimeException e){skipped++;log("repair skipped at "+p.source()+": "+e);}
        }
        if(!s.links.isEmpty()||!s.anchors.isEmpty()) log("placement complete: fixed="+fixed+" skipped="+skipped+" targets="+s.anchors.size());
    }
    private static boolean repair(Session s,Pending p) {
        ServerLevel l=p.level(); BlockPos from=p.source(); CompoundTag m=p.marker();
        if(!l.isLoaded(from)||l.getBlockEntity(from)!=p.instance()||!(p.instance() instanceof DisplayLinkBlockEntity link)) return false;
        Ref source=decode(m.getCompound("from")), target=decode(m.getCompound("to"));
        if(!mappedPlot(s.ctx,source,l,from)) return false;
        BlockPos to;
        if(p.plot()) {
            if(source.id()==null||target.id()==null||s.ambiguous.contains(target)) return false;
            Actual a=s.anchors.get(target); if(a==null||a.level()!=l) return false;
            // Validate the nominal X/Z mapping; actual anchor supplies the true Y.
            BlockPos ns=mapped(s.ctx,source),nt=mapped(s.ctx,target);
            if(ns==null||nt==null||ns.getX()!=from.getX()||ns.getZ()!=from.getZ()||nt.getX()!=a.position().getX()||nt.getZ()!=a.position().getZ()) return false;
            to=a.position();
        } else {
            BlockPos expected=mapped(s.ctx,source); if(expected==null||!expected.equals(from)) return false;
            to=mapped(s.ctx,target);
        }
        if(to==null||from.equals(to)||!mappedPlot(s.ctx,target,l,to)||!l.isLoaded(to)||!m.getString("block").equals(blockId(l,to))||l.getBlockEntity(to)==null||DisplayTarget.get(l,to)==null) return false;
        ClickToLinkData selected=link.components().get(AllDataComponents.CLICK_TO_LINK_DATA);
        PatchedDataComponentMap updated=null;
        if(selected!=null) {
            BlockPos old=pos(m.getIntArray("old")); String oldDim=m.getString("old_dim");
            if(!(selected.selectedPos().equals(old)&&selected.selectedDim().toString().equals(oldDim))&&!(selected.selectedPos().equals(to)&&selected.selectedDim().toString().equals(dim(l)))) return false;
            updated=new PatchedDataComponentMap(link.components());
            updated.set(AllDataComponents.CLICK_TO_LINK_DATA,new ClickToLinkData(to,l.dimension().location()));
        }
        link.target(to);
        if(updated!=null) link.setComponents(updated);
        link.notifyUpdate();
        return true;
    }
}
