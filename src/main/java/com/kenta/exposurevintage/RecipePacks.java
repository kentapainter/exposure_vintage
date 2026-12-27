package com.kenta.exposurevintage;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.slf4j.Logger;

import java.util.List;

/**
 * Registers the optional recipe groups (resourcepacks/&lt;dir&gt; inside this jar) as forced-on, top-priority data packs
 * when the config enables them. Each pack overrides the original mod's recipe with the same id, so a disabled group
 * leaves the original recipe untouched. Group names must match GROUPS in spec/recipes.py (generate.py checks).
 */
public class RecipePacks {

        private static boolean isModOrFeatureLoaded(String mod) {
        if (ModList.get().isLoaded(mod)) {
            return true;
        }
        // Compatibility with fork of StarWine (that merges exposure_polaroid into exposure)
        if ("exposure_polaroid".equals(mod)) {
            return net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(
                    ResourceLocation.fromNamespaceAndPath("exposure_polaroid", "instant_camera"));
        }
        return false;
    }

    private static final Logger LOGGER = LogUtils.getLogger();

    /** dir = folder under resourcepacks/, requiredMods = mods that must ALL be loaded. */
    //isModOrFeatureLoaded() is used instead of ModList.isLoaded() to allow for the StarWine fork that merges exposure_polaroid into exposure.
    private record Group(String dir, String title, List<String> requiredMods, ModConfigSpec.BooleanValue option) {
        boolean enabled() {
            for (String mod : requiredMods) {
                if (!isModOrFeatureLoaded(mod)) {
                    return false;
                }
            }
            if (!Config.SPEC.isLoaded()) {
                LOGGER.warn("Config not loaded yet while registering recipe pack '{}'; using its default", dir);
                return option.getDefault();
            }
            return Config.CONVERT_ALL.get() || option.get();
        }
    }

    private static final List<Group> GROUPS = List.of(
            new Group("exposure_extras", "Exposure Vintage Recipes (extras)", List.of(), Config.EXPOSURE_EXTRAS),
            new Group("expanded_films", "Exposure Vintage Recipes (Expanded films)", List.of("exposure_expanded"), Config.EXPANDED_FILMS),
            new Group("expanded_lenses", "Exposure Vintage Recipes (Expanded lenses)", List.of("exposure_expanded"), Config.EXPANDED_LENSES),
            new Group("expanded_slides", "Exposure Vintage Recipes (Expanded slides)", List.of("exposure_expanded", "exposure_polaroid"), Config.EXPANDED_SLIDES),
            new Group("polaroid_camera", "Exposure Vintage Recipes (Polaroid camera)", List.of("exposure_polaroid"), Config.POLAROID_CAMERA),
            new Group("polaroid_slides", "Exposure Vintage Recipes (Polaroid slides)", List.of("exposure_polaroid"), Config.POLAROID_SLIDES)
    );

    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        for (Group group : GROUPS) {
            // 1. Solo verificamos que los mods/ítems requeridos existan, NO la config
            boolean modsLoaded = group.requiredMods().stream().allMatch(RecipePacks::isModOrFeatureLoaded);
            if (!modsLoaded) {
                continue;
            }
            // 2. Registramos con alwaysActive = false para poder activarlo/desactivarlo luego
            event.addPackFinders(
                    ResourceLocation.fromNamespaceAndPath(Exposurevintage.MODID, "resourcepacks/" + group.dir()),
                    PackType.SERVER_DATA,
                    Component.literal(group.title()),
                    PackSource.BUILT_IN,
                    false,
                    Pack.Position.TOP);
        }
    }

    public static void syncPacksWithConfig(net.minecraft.server.MinecraftServer server, boolean reload) {
        var repo = server.getPackRepository();
        java.util.List<String> selected = new java.util.ArrayList<>(repo.getSelectedIds());
        boolean changed = false;

        for (Group group : GROUPS) {
            String packId = "mod/" + Exposurevintage.MODID + ":resourcepacks/" + group.dir();
            if (repo.getPack(packId) == null) {
                continue;
            }

            boolean shouldEnable = group.enabled();
            if (shouldEnable && !selected.contains(packId)) {
                selected.add(packId);
                changed = true;
                LOGGER.info("Enabling Create recipe group '{}'", group.dir());
            } else if (!shouldEnable && selected.contains(packId)) {
                selected.remove(packId);
                changed = true;
                LOGGER.info("Disabling Create recipe group '{}'", group.dir());
            }
        }

        if (changed) {
            repo.setSelected(selected);
            if (reload){
            server.reloadResources(selected);}
        }
    }
}
