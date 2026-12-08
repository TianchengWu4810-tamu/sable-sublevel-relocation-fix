import java.util.*;
import dk.sablerelocationfix.RelocationCore;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.ClickToLinkBlockItem.ClickToLinkData;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.schematic.SubLevelSchematicSerializationContext;
import dev.ryanhcode.sable.api.schematic.SubLevelSchematicSerializationContext.Type;
import dev.ryanhcode.sable.api.schematic.SubLevelSchematicSerializationContext.SchematicMapping;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.plot.ServerLevelPlot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

public class RelocationCoreTest {
 static final UUID A=UUID.randomUUID(), B=UUID.randomUUID(), BA=UUID.randomUUID(), BB=UUID.randomUUID();
 static final BlockPos oldFrom=new BlockPos(100000,80,200000),oldTo=new BlockPos(140000,90,250000);
 static final BlockPos localFrom=new BlockPos(2,3,4),localTo=new BlockPos(-5,6,7);
 static final ResourceLocation dim=new ResourceLocation("minecraft:overworld");
 static int passed=0;
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);passed++;System.out.println("PASS: "+s);}
 static void context(SubLevelSchematicSerializationContext n){RelocationCore.contextChanging(n);SubLevelSchematicSerializationContext.current=n;}
 static SubLevelSchematicSerializationContext ctx(Type t){var c=new SubLevelSchematicSerializationContext();c.type=t;return c;}
 static ServerLevelPlot plot(ServerLevel l,UUID id,BlockPos p,BlockEntity e,String type){
  ServerSubLevel sub=new ServerSubLevel();sub.id=id;sub.level=l;ServerLevelPlot plot=new ServerLevelPlot();plot.sub=sub;
  Sable.HELPER.plots.put(p,sub);e.position=p;e.level=l;l.entities.put(p,e);l.states.put(p,new BlockState(new Block(new ResourceLocation(type))));return plot;
 }
 static CompoundTag entityTag(BlockPos p,String id){CompoundTag n=new CompoundTag();n.putInt("x",p.getX());n.putInt("y",p.getY());n.putInt("z",p.getZ());n.putString("id",id);return n;}
 static void moveTag(CompoundTag n,BlockPos p){n.putInt("x",p.getX());n.putInt("y",p.getY());n.putInt("z",p.getZ());}
 static CompoundTag plotTag(CompoundTag...tags){CompoundTag root=new CompoundTag(),chunks=new CompoundTag(),chunk=new CompoundTag();ListTag list=new ListTag();for(var n:tags)list.add(n);chunk.put("block_entities",list);chunks.put("0",chunk);root.put("chunks",chunks);return root;}
 static void selected(DisplayLinkBlockEntity e,BlockPos p){var map=new PatchedDataComponentMap(e.components());map.set(AllDataComponents.CLICK_TO_LINK_DATA,new ClickToLinkData(p,dim));e.setComponents(map);}
 static CompoundTag[] saved(){
  ServerLevel l=new ServerLevel();DisplayLinkBlockEntity link=new DisplayLinkBlockEntity();BlockEntity target=new BlockEntity();
  var a=plot(l,A,oldFrom,link,"create:display_link");var b=plot(l,B,oldTo,target,"create:display_board");selected(link,oldTo);
  var c=ctx(Type.SAVE);c.mappings.put(A,new SchematicMapping(null,null,BA,x->RelocationCore.add(RelocationCore.sub((BlockPos)x,oldFrom),localFrom)));c.mappings.put(B,new SchematicMapping(null,null,BB,x->RelocationCore.add(RelocationCore.sub((BlockPos)x,oldTo),localTo)));context(c);
  var src=entityTag(oldFrom,"create:display_link");src.putIntArray("TargetOffset",RelocationCore.xyz(RelocationCore.sub(oldTo,oldFrom)));var dst=entityTag(oldTo,"create:display_board");
  RelocationCore.savePlot(a,plotTag(src));RelocationCore.savePlot(b,plotTag(dst));
  check(src.contains(RelocationCore.LINK,10),"capture cross-plot source marker");check(dst.contains(RelocationCore.ANCHOR,10),"capture target anchor");
  var external=src.copy();c.mappings.remove(B);RelocationCore.capture(link,external,false);check(!external.contains(RelocationCore.LINK,10),"external link not marked");
  c.mappings.put(B,new SchematicMapping(null,null,BB,x->localTo));selected(link,new BlockPos(0,0,0));var inconsistent=src.copy();RelocationCore.capture(link,inconsistent,false);check(!inconsistent.contains(RelocationCore.LINK,10),"inconsistent selected position skipped");
  context(null);return new CompoundTag[]{src,dst};
 }
 static void placement(CompoundTag[] originals,int index,boolean anchor,boolean typeCorrect,boolean componentCorrect){
  ServerLevel l=new ServerLevel();DisplayLinkBlockEntity link=new DisplayLinkBlockEntity();BlockEntity target=new BlockEntity();UUID a=UUID.randomUUID(),b=UUID.randomUUID();
  BlockPos from=new BlockPos(300000+index*1000,180,400000),to=new BlockPos(380000+index*1000,211,420000);var aPlot=plot(l,a,from,link,"create:display_link");var bPlot=plot(l,b,to,target,typeCorrect?"create:display_board":"minecraft:chest");selected(link,componentCorrect?oldTo:new BlockPos(1,1,1));
  var src=originals[0].copy();var dst=originals[1].copy();moveTag(src,from);moveTag(dst,to);if(!anchor)dst.remove(RelocationCore.ANCHOR);
  var c=ctx(Type.PLACE);c.mappings.put(BA,new SchematicMapping(null,null,a,x->new BlockPos(from.getX(),100,from.getZ())));c.mappings.put(BB,new SchematicMapping(null,null,b,x->new BlockPos(to.getX(),105,to.getZ())));context(c);
  RelocationCore.loadPlot(aPlot,plotTag(src));RelocationCore.loadPlot(bPlot,plotTag(dst));check(link.target==null,"not applied until all plots loaded #"+index);context(null);
  boolean expected=anchor&&typeCorrect&&componentCorrect;
  check(expected?to.equals(link.target):link.target==null,"placement #"+index+" expected result");
  if(expected){check(to.equals(link.components().get(AllDataComponents.CLICK_TO_LINK_DATA).selectedPos()),"component matches actual target #"+index);check(link.updates==1,"exactly one update #"+index);}
 }
 static void nativePlacement(CompoundTag[] original){
  ServerLevel l=new ServerLevel();DisplayLinkBlockEntity link=new DisplayLinkBlockEntity();BlockEntity target=new BlockEntity();UUID a=UUID.randomUUID(),b=UUID.randomUUID();BlockPos from=new BlockPos(500000,250,600000),to=new BlockPos(600000,270,700000);plot(l,a,from,link,"create:display_link");plot(l,b,to,target,"create:display_board");selected(link,oldTo);
  var c=ctx(Type.PLACE);c.mappings.put(BA,new SchematicMapping(null,null,a,x->from));c.mappings.put(BB,new SchematicMapping(null,null,b,x->to));context(c);RelocationCore.placedSchematic(l,from,original[0]);context(null);check(to.equals(link.target),"native schematic uses exact mapping");
 }
 public static void main(String[] args){var orig=saved();placement(orig,1,true,true,true);placement(orig,2,true,true,true);placement(orig,3,false,true,true);placement(orig,4,true,false,true);placement(orig,5,true,true,false);nativePlacement(orig);check(orig[0].contains(RelocationCore.LINK,10),"original blueprint not consumed");System.out.println("TOTAL: "+passed+" checks passed");}
}
