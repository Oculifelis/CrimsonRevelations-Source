# Sanguine Revelations for 1.21.1

This folder builds the 1.21.1 NeoForge version of the mod against Thaumaturge 1.1.0 for 1.21.1. It is a copy of the
26.1.2 source with the 1.21.1 API changes made by hand. The 26.1.2 project in the repo root is the main line; changes
land there first and are carried here.

## Build

- Put `thaumaturge-1.21.1-NeoForge-1.1.0.jar` in `libs/` (see `libs/README.md`).
- NeoForge 21.1.259, Java 21. Curios 9.5.1 and lithostitched come from their mavens; JEI 19 is optional.

## What differs from 26.1.2

- Villager trades: 1.21.1 has no trade set registry. `village/CRTrades.java` reads the same
  `data/<ns>/villager_trade/thaumaturge/<level>/*.json` files with a reload listener and adds them on
  `VillagerTradesEvent`. Packs still add, change or remove trades by adding or overriding those files.
- Recipes: ingredients use the 1.21.1 object form (`{"item": ...}`, `{"tag": ...}`, `"type": "neoforge:components"`).
  The two Verdant Band and Verdant Charm swaps are shapeless recipes, since `crafting_transmute` does not exist on 1.21.1.
- Registry code: armour materials are a registry, tools use `SimpleTier`, spawn eggs use `DeferredSpawnEggItem`,
  entity types use `EntityType.Builder`.
- Armour textures live at `textures/models/armor/<material>_layer_1.png` and `_layer_2.png`.
- Caster's Gauntlet compat is not part of this version.
