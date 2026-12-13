package ru.makarkondrayenkosalym.cowboy.event;

import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.registry.ModEntities;
import ru.makarkondrayenkosalym.cowboy.registry.ModItems;

@Mod.EventBusSubscriber(modid = WildWestMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModBusEvents {
    @SubscribeEvent
    public static void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.BANDIT.get(), Pillager.createAttributes().build());
    }

    @SubscribeEvent
    public static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.PROSPECTOR_HAT.get());
            event.accept(ModItems.MORGAN_HAT.get());
            event.accept(ModItems.SHERIFF_HAT.get());
        }
    }

    private ModBusEvents() {
    }
}
