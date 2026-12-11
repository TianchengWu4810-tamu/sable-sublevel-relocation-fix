package dk.sablerelocationfix.mixin;
import dk.sablerelocationfix.RelocationCore;
import dev.ryanhcode.sable.api.schematic.SubLevelSchematicSerializationContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="dev.ryanhcode.sable.api.schematic.SubLevelSchematicSerializationContext",remap=false)
public abstract class ContextMixin {
    @Inject(method="setCurrentContext(Ldev/ryanhcode/sable/api/schematic/SubLevelSchematicSerializationContext;)V",at=@At("HEAD"),require=1,remap=false)
    private static void srf$context(SubLevelSchematicSerializationContext next,CallbackInfo ci) { RelocationCore.contextChanging(next); }
}
