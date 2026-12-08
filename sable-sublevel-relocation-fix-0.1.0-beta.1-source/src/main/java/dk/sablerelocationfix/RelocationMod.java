package dk.sablerelocationfix;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModList;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
@Mod("sable_relocation_fix")
public final class RelocationMod {
    public RelocationMod(IEventBus bus) { bus.addListener(this::setup); }
    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(()->{
            RelocationCore.log("0.1.0-test1 active; Sable context and Display Link hooks enabled");
            if(ModList.get().isLoaded("sable_schematic_api")) {
                if(ModList.get().isLoaded("dk_photomancyfix")) RelocationCore.log("existing Photomancy patch detected; optional mapper not registered");
                else {
                    try { PhotomancyCompat.register(); }
                    catch(RuntimeException|LinkageError e){RelocationCore.log("optional Photomancy mapper disabled: "+e);}
                }
            }
        });
    }
}
