package ru.makarkondrayenkosalym.cowboy.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.level.Level;

public class BanditEntity extends Pillager {
    public static final String DESPAWN_AT_KEY = "wildWestDespawnAt";
    public static final long MAX_LIFETIME_TICKS = 24000L;

    public BanditEntity(EntityType<? extends BanditEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide) {
            return;
        }

        long despawnAt = getPersistentData().getLong(DESPAWN_AT_KEY);
        if (despawnAt > 0L && level().getGameTime() >= despawnAt) {
            // Leave the horse behind as a possible reward, but prevent abandoned outlaw groups
            // from remaining in the world forever.
            discard();
            return;
        }

        LivingEntity target = getTarget();
        if (tickCount % 20 == 0
                && getVehicle() instanceof AbstractHorse horse
                && target != null
                && target.isAlive()) {
            horse.getNavigation().moveTo(target, 1.12D);
            horse.getLookControl().setLookAt(target, 35.0F, 35.0F);
        }
    }
}
