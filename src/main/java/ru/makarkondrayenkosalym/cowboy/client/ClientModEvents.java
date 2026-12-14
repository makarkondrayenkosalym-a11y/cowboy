package ru.makarkondrayenkosalym.cowboy.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.client.model.CowboyHatModel;
import ru.makarkondrayenkosalym.cowboy.client.renderer.BanditRenderer;
import ru.makarkondrayenkosalym.cowboy.item.CowboyHatItem;
import ru.makarkondrayenkosalym.cowboy.registry.ModEntities;

@Mod.EventBusSubscriber(modid = WildWestMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (CowboyHatItem.Style style : CowboyHatItem.Style.values()) {
            event.registerLayerDefinition(
                    CowboyHatModel.layerLocation(style),
                    () -> CowboyHatModel.createBodyLayer(style));
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BANDIT.get(), BanditRenderer::new);
    }

    private ClientModEvents() {
    }
}
