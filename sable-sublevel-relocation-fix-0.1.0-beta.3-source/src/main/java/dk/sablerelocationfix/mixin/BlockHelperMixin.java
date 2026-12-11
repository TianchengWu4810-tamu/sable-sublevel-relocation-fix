package dk.sablerelocationfix.mixin;
import dk.sablerelocationfix.RelocationCore;
import dk.sablerelocationfix.MarkerAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="com.simibubi.create.foundation.utility.BlockHelper",remap=false)
public abstract class BlockHelperMixin {
    @Inject(method="prepareBlockEntityData(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/nbt/CompoundTag;",at=@At("RETURN"),require=1,remap=false)
    private static void srf$prepare(Level l,BlockState state,BlockEntity be,CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag n=cir.getReturnValue(); if(n==null||be==null) return;
        if(RelocationCore.saving()) RelocationCore.capture(be,n,true);
        else if(RelocationCore.placing()&&be instanceof MarkerAccess a&&a.srf$getMarker()!=null) n.put(RelocationCore.LINK,a.srf$getMarker().copy());
    }
    @Inject(method="placeSchematicBlock(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/nbt/CompoundTag;)V",at=@At("RETURN"),require=1,remap=false)
    private static void srf$place(Level l,BlockState state,BlockPos p,ItemStack item,CompoundTag n,CallbackInfo ci) { RelocationCore.placedSchematic(l,p,n); }
}
