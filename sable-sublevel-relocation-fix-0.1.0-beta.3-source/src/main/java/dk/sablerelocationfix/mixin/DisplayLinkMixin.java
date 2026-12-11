package dk.sablerelocationfix.mixin;
import dk.sablerelocationfix.MarkerAccess;
import dk.sablerelocationfix.RelocationCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity",remap=false)
public abstract class DisplayLinkMixin implements MarkerAccess {
    @Unique private CompoundTag srf$marker;
    @Override public CompoundTag srf$getMarker(){ return srf$marker; }
    @Inject(method="writeGatheredData(Lnet/minecraft/nbt/CompoundTag;)V",at=@At("RETURN"),require=1,remap=false)
    private void srf$capture(CompoundTag n,CallbackInfo ci) {
        if(RelocationCore.saving()) RelocationCore.capture((BlockEntity)(Object)this,n,true);
    }
    @Inject(method="read(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Z)V",at=@At("RETURN"),require=1,remap=false)
    private void srf$read(CompoundTag n,HolderLookup.Provider provider,boolean client,CallbackInfo ci) {
        if(!client) srf$marker=n.contains(RelocationCore.LINK,10)?n.getCompound(RelocationCore.LINK).copy():null;
    }
}
