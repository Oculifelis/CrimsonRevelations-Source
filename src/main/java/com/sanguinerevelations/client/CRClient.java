package com.sanguinerevelations.client;

import com.sanguinerevelations.CRRegistry;
import com.sanguinerevelations.SanguineRevelations;
import com.sanguinerevelations.enchant.CREnchantments;
import com.sanguinerevelations.enchant.Chameleon;
import com.leclowndu93150.thaumaturge.client.entity.CultistRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Client-only registration. The Crimson Archer is drawn with Thaumaturge's own cultist renderer. */
@EventBusSubscriber(modid = SanguineRevelations.MODID, value = Dist.CLIENT)
public final class CRClient {
    /** Swaps the held Chameleon tool to its next set of enchantments (NCR's key, unbound there; G here). */
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(net.minecraft.resources.Identifier.fromNamespaceAndPath("sanguinerevelations", "main"));
    static final KeyMapping CHAMELEON_KEY = new KeyMapping("key.sanguinerevelations.chameleon", InputConstants.KEY_G, CATEGORY);

    private CRClient() {
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CRRegistry.CULTIST_ARCHER.get(), CultistRenderer::new);
        event.registerEntityRenderer(CRRegistry.OVERGROWN_TAINTACLE.get(), OvergrownTaintacleRenderer::new);
    }

    @SubscribeEvent
    static void keys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(CHAMELEON_KEY);
    }

    /** Game-bus client events: the Chameleon key and its tooltip line. */
    @EventBusSubscriber(modid = SanguineRevelations.MODID, value = Dist.CLIENT)
    static final class Game {
        private Game() {
        }

        @SubscribeEvent
        static void tick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            while (CHAMELEON_KEY.consumeClick()) {
                if (mc.player != null && CREnchantments.level(mc.player.level(), CREnchantments.CHAMELEON, mc.player.getMainHandItem()) > 0) {
                    ClientPacketDistributor.sendToServer(Chameleon.CyclePayload.INSTANCE);
                }
            }
        }

        @SubscribeEvent
        static void tooltip(ItemTooltipEvent event) {
            if (event.getEntity() == null) {
                return;
            }
            int level = CREnchantments.level(event.getEntity().level(), CREnchantments.CHAMELEON, event.getItemStack());
            if (level > 0) {
                Chameleon.Sets sets = event.getItemStack().getOrDefault(CRRegistry.CHAMELEON_SETS.get(), Chameleon.Sets.EMPTY);
                event.getToolTip().add(Component.translatable("tooltip.sanguinerevelations.chameleon",
                        Math.floorMod(sets.current(), level + 1) + 1, level + 1, CHAMELEON_KEY.getTranslatedKeyMessage())
                        .withStyle(ChatFormatting.DARK_PURPLE));
            }
        }
    }
}
