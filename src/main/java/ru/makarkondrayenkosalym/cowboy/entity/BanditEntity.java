package ru.makarkondrayenkosalym.cowboy.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.level.Level;

public class BanditEntity extends Pillager {
    public BanditEntity(EntityType<? extends BanditEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount % 20 == 0
                && getVehicle() instanceof AbstractHorse horse
                && getTarget() instanceof LivingEntity target) {
            horse.getNavigation().moveTo(target, 1.12D);
            horse.getLookControl().setLookAt(target, 35.0F, 35.0F);
        }
    }
}
