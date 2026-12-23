package com.kenta.exposurevintage;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;


// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Exposurevintage.MODID)
public class Exposurevintage {
    public static final String MODID = "exposurevintage";
    public static final Logger LOGGER = LogUtils.getLogger();
    
    public Exposurevintage(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(RecipePacks::onAddPackFinders); // <-- FALTABA ESTA LÍNEA

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::addCreative);

        // Register the Deferred Register to the mod event bus so items get registered
        ModItems.ITEMS.register(modEventBus);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
    // Method to add items to exposure tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        //1.check if exposure mod is loaded
        if (!ModList.get().isLoaded("exposure")) {
            return;
        }

        //2.check if the tab is exposure tab
        ResourceLocation tabId = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(event.getTab());
        if (tabId != null && tabId.equals(ResourceLocation.fromNamespaceAndPath("exposure", "exposure"))) {
            //3.add items to exposure tab
            ModItems.ITEMS.getEntries().forEach(item -> event.accept(item.get()));
        }
    }
}
