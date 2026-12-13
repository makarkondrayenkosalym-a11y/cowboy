package ru.makarkondrayenkosalym.cowboy.event;

import net.minecraft.world.entity.monster.Pillager;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.registry.ModEntities;

@Mod.EventBusSubscriber(modid = WildWestMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModBusEvents {
    @SubscribeEvent
    public static void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.BANDIT.get(), Pillager.createAttributes().build());
    }

    private ModBusEvents() {
    }
}
