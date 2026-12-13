package ru.makarkondrayenkosalym.cowboy.event;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.registry.ModItems;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = WildWestMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HatPerkEvents {
    private static final UUID MORGAN_SPEED_ID = UUID.fromString("6b8bf5a6-6b16-4f3d-b4ee-85da7de5f101");
    private static final AttributeModifier MORGAN_SPEED = new AttributeModifier(
            MORGAN_SPEED_ID, "Wild West horse riding bonus", 0.15D, AttributeModifier.Operation.MULTIPLY_TOTAL);

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide || event.player.tickCount % 10 != 0) {
            return;
        }

        Player player = event.player;
        ItemStack hat = player.getItemBySlot(EquipmentSlot.HEAD);

        if (hat.is(ModItems.PROSPECTOR_HAT.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 25, 0, true, false, false));
        }

        if (hat.is(ModItems.SHERIFF_HAT.get()) && player.getHealth() <= player.getMaxHealth() * 0.5F) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 25, 0, true, false, false));
        }

        Entity vehicle = player.getVehicle();
        if (vehicle instanceof AbstractHorse horse) {
            AttributeInstance movement = horse.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movement != null) {
                if (hat.is(ModItems.MORGAN_HAT.get())) {
                    if (movement.getModifier(MORGAN_SPEED_ID) == null) {
                        movement.addTransientModifier(MORGAN_SPEED);
                    }
                } else {
                    movement.removeModifier(MORGAN_SPEED_ID);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onMount(EntityMountEvent event) {
        if (!(event.getEntityMounting() instanceof Player player)
                || !(event.getEntityBeingMounted() instanceof AbstractHorse horse)) {
            return;
        }

        AttributeInstance movement = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement == null) {
            return;
        }

        if (event.isMounting() && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.MORGAN_HAT.get())) {
            if (movement.getModifier(MORGAN_SPEED_ID) == null) {
                movement.addTransientModifier(MORGAN_SPEED);
            }
        } else if (!event.isMounting()) {
            movement.removeModifier(MORGAN_SPEED_ID);
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player player
                && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.MORGAN_HAT.get())) {
            event.setDamageMultiplier(event.getDamageMultiplier() * 0.65F);
        }
    }

    private HatPerkEvents() {
    }
}
