package com.sanguinerevelations;

import com.sanguinerevelations.enchant.CREnchantments;
import com.sanguinerevelations.enchant.Chameleon;
import com.sanguinerevelations.entity.CultistArcher;
import com.sanguinerevelations.entity.OvergrownTaintacle;
import com.leclowndu93150.thaumaturge.content.entity.AbstractTaintacle;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import com.sanguinerevelations.golem.CRGolems;
import com.sanguinerevelations.item.VerdantBand;
import com.sanguinerevelations.spell.CRSpells;
import com.sanguinerevelations.village.CRVillagers;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.slf4j.Logger;

/**
 * Sanguine Revelations for Thaumaturge (NeoForge 26.1.2): a port of New Crimson Revelations (Thaumcraft 6; IcarussOne
 * and the Thaumic Modding Team, after MobiusFlip's Crimson Revelations). LGPL-3.0-or-later, see CREDITS.md.
 */
@Mod(SanguineRevelations.MODID)
public final class SanguineRevelations {
    public static final String MODID = "sanguinerevelations";
    public static final Logger LOG = LogUtils.getLogger();

    public SanguineRevelations(IEventBus modBus) {
        CRRegistry.register(modBus);
        CRSpells.register(modBus);
        CRGolems.register(modBus);
        CRVillagers.register(modBus);
        modBus.addListener(SanguineRevelations::attributes);
        modBus.addListener(SanguineRevelations::spawnPlacements);
        modBus.addListener(CREnchantments::registerDataMaps);
        modBus.addListener(com.sanguinerevelations.compat.GauntletBonus::registerDataMaps);
        com.sanguinerevelations.compat.GauntletBonus.init();
        com.sanguinerevelations.compat.GauntletCaps.register(modBus);
        modBus.addListener(Chameleon::registerPayloads);
        modBus.addListener(VerdantBand::capabilities);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent e) ->
                e.sendRecipes(CRRegistry.INFUSION_ENCHANTING.get()));
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(CRRegistry.CULTIST_ARCHER.get(), CultistArcher.createAttributes().build());
        event.put(CRRegistry.OVERGROWN_TAINTACLE.get(), OvergrownTaintacle.createAttributes().build());
    }

    /** The Overgrown Taintacle spawns as Thaumaturge's taintacles do (biome spawn: Thaumaturge's Tainted Lands, by biome tag). */
    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(CRRegistry.OVERGROWN_TAINTACLE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                AbstractTaintacle::checkTaintacleSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // the extra Tainted Lands spawns also add Thaumaturge's taint seeds and swarms, which have no placement of their own
        for (String name : new String[] {"taint_seed", "taint_swarm"}) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("thaumaturge", name))
                    .ifPresent(type -> groundPlacement(event, type));
        }
    }

    @SuppressWarnings("unchecked")
    private static void groundPlacement(RegisterSpawnPlacementsEvent event, EntityType<?> type) {
        event.register((EntityType<Mob>) type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
