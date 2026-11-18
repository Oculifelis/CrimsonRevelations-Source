package com.crimsonrevelations;

import com.crimsonrevelations.enchant.CREnchantments;
import com.crimsonrevelations.enchant.Chameleon;
import com.crimsonrevelations.entity.CultistArcher;
import com.crimsonrevelations.entity.OvergrownTaintacle;
import com.leclowndu93150.thaumaturge.content.entity.AbstractTaintacle;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import com.crimsonrevelations.golem.CRGolems;
import com.crimsonrevelations.item.VerdantBand;
import com.crimsonrevelations.spell.CRSpells;
import com.crimsonrevelations.village.CRVillagers;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.slf4j.Logger;

/**
 * Crimson Revelations for Thaumaturge (NeoForge 26.1.2): a port of New Crimson Revelations (Thaumcraft 6; IcarussOne
 * and the Thaumic Modding Team, after MobiusFlip's Crimson Revelations), CC BY-NC-SA 4.0.
 */
@Mod(CrimsonRevelations.MODID)
public final class CrimsonRevelations {
    public static final String MODID = "crimsonrevelations";
    public static final Logger LOG = LogUtils.getLogger();

    public CrimsonRevelations(IEventBus modBus) {
        CRRegistry.register(modBus);
        CRSpells.register(modBus);
        CRGolems.register(modBus);
        CRVillagers.register(modBus);
        modBus.addListener(CrimsonRevelations::attributes);
        modBus.addListener(CrimsonRevelations::spawnPlacements);
        modBus.addListener(CREnchantments::registerDataMaps);
        modBus.addListener(Chameleon::registerPayloads);
        modBus.addListener(VerdantBand::capabilities);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent e) ->
                e.sendRecipes(CRRegistry.INFUSION_ENCHANTING.get()));
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(CRRegistry.CULTIST_ARCHER.get(), CultistArcher.createAttributes().build());
        event.put(CRRegistry.OVERGROWN_TAINTACLE.get(), OvergrownTaintacle.createAttributes().build());
    }

    /** The Overgrown Taintacle spawns as Thaumaturge's taintacles do (biome spawn: Thaumic Augmentation's Tainted Lands). */
    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(CRRegistry.OVERGROWN_TAINTACLE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                AbstractTaintacle::checkTaintacleSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
