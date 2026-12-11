package dk.sablerelocationfix.mixin;
import dk.sablerelocationfix.RelocationCore;
import dev.ryanhcode.sable.sublevel.plot.ServerLevelPlot;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="dev.ryanhcode.sable.sublevel.plot.ServerLevelPlot",remap=false)
public abstract class PlotMixin {
    @Inject(method="save()Lnet/minecraft/nbt/CompoundTag;",at=@At("RETURN"),require=1,remap=false)
    private void srf$save(CallbackInfoReturnable<CompoundTag> cir) { RelocationCore.savePlot((ServerLevelPlot)(Object)this,cir.getReturnValue()); }
    @Inject(method="load(Lnet/minecraft/nbt/CompoundTag;)V",at=@At("RETURN"),require=1,remap=false)
    private void srf$load(CompoundTag n,CallbackInfo ci) { RelocationCore.loadPlot((ServerLevelPlot)(Object)this,n); }
}
