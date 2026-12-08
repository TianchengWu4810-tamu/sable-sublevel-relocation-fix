package dk.sablerelocationfix;
import java.util.Arrays;
import dev.rew1nd.sableschematicapi.api.blueprint.*;
import dev.rew1nd.sableschematicapi.compat.BlueprintRefTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
/** Optional adapter preserving the old tested blueprint marker format. */
public final class PhotomancyCompat implements SableBlueprintBlockMapper {
    private static final String KEY="dk_photomancyfix:display_target_v1";
    public static void register(){
        ResourceLocation id=ResourceLocation.fromNamespaceAndPath("create","display_link");
        Block b=BuiltInRegistries.BLOCK.get(id);
        if(id.equals(BuiltInRegistries.BLOCK.getKey(b))) {
            SableBlueprintMapperRegistry.register(b,new PhotomancyCompat());
            RelocationCore.log("optional Photomancy display link mapper registered");
        }
    }
    @Override public CompoundTag save(BlueprintBlockSaveContext c,CompoundTag original){
        if(original==null||!"create:display_link".equals(original.getString("id")))return original;
        CompoundTag n=original.copy();n.remove(KEY);
        try {
            if(!n.contains("TargetOffset",11))return n;
            BlockPos target=RelocationCore.add(c.storagePos(),RelocationCore.pos(n.getIntArray("TargetOffset")));
            var ref=c.blockRef(target);if(ref.isEmpty()||c.level().getBlockEntity(target)==null)return n;
            CompoundTag comp=n.getCompound("components");
            if(comp.contains("create:click_to_link_data",10)){
                CompoundTag link=comp.getCompound("create:click_to_link_data");
                if(link.contains("selected_pos",11)&&!Arrays.equals(link.getIntArray("selected_pos"),RelocationCore.xyz(target)))return n;
                if(link.contains("selected_dim",8)&&!RelocationCore.dim(c.level()).equals(link.getString("selected_dim")))return n;
            }
            n.put(KEY,BlueprintRefTags.write(ref.get()));
        }catch(RuntimeException e){RelocationCore.log("Photomancy save skipped: "+e);}
        return n;
    }
    @Override public void beforeLoadBlockEntity(BlueprintBlockPlaceContext c,CompoundTag n){
        if(!"create:display_link".equals(n.getString("id"))||!n.contains(KEY,10))return;
        try {
            var ref=BlueprintRefTags.read(n,KEY);n.remove(KEY);if(ref.isEmpty())return;
            BlockPos p=c.mapBlock(ref.get());if(p==null)return;
            int[] off=RelocationCore.xyz(RelocationCore.sub(p,c.storagePos()));
            CompoundTag comp=n.getCompound("components");
            if(comp.contains("create:click_to_link_data",10)){
                CompoundTag link=comp.getCompound("create:click_to_link_data");link.putIntArray("selected_pos",RelocationCore.xyz(p));link.putString("selected_dim",RelocationCore.dim(c.level()));
            }
            n.putIntArray("TargetOffset",off);
            RelocationCore.log("Photomancy repaired "+c.storagePos()+" -> "+p);
        }catch(RuntimeException e){RelocationCore.log("Photomancy placement skipped: "+e);}
    }
}
