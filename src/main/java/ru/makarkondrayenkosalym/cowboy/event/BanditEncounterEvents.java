package ru.makarkondrayenkosalym.cowboy.event;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.entity.BanditEntity;
import ru.makarkondrayenkosalym.cowboy.registry.ModEntities;
import ru.makarkondrayenkosalym.cowboy.registry.ModItems;

@Mod.EventBusSubscriber(modid = WildWestMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BanditEncounterEvents {
    private static final long CHECK_INTERVAL = 1200L;
    private static final long COOLDOWN_TICKS = 12000L;
    private static final String COOLDOWN_KEY = "wildWestNextBanditEncounter";
    private static final int MIN_SPAWN_DISTANCE = 32;
    private static final int MAX_SPAWN_DISTANCE = 44;
    private static final String[] SHOUT_KEYS = {
            "message.cowboy.bandit_shout.0",
            "message.cowboy.bandit_shout.1",
            "message.cowboy.bandit_shout.2",
            "message.cowboy.bandit_shout.3"
    };

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)
                || player.isSpectator()
                || player.tickCount % CHECK_INTERVAL != 0) {
            return;
        }

        ServerLevel level = player.serverLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                || !isWarmBiome(level, player.blockPosition())) {
            return;
        }

        long now = level.getGameTime();
        if (player.getPersistentData().getLong(COOLDOWN_KEY) > now
                || player.getRandom().nextInt(8) != 0) {
            return;
        }

        // Prevent two nearby players from independently spawning overlapping gangs.
        if (!level.getEntitiesOfClass(BanditEntity.class, player.getBoundingBox().inflate(96.0D)).isEmpty()) {
            return;
        }

        int spawned = spawnGang(level, player);
        if (spawned > 0) {
            player.getPersistentData().putLong(COOLDOWN_KEY, now + COOLDOWN_TICKS);
            String key = SHOUT_KEYS[player.getRandom().nextInt(SHOUT_KEYS.length)];
            player.sendSystemMessage(Component.translatable(key)
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        }
    }

    private static int spawnGang(ServerLevel level, ServerPlayer player) {
        RandomSource random = player.getRandom();
        BlockPos anchor = findSpawnPosition(level, player, random);
        if (anchor == null) {
            return 0;
        }

        int targetCount = 3 + random.nextInt(3);
        int spawned = 0;
        int attempts = targetCount * 4;

        for (int attempt = 0; attempt < attempts && spawned < targetCount; attempt++) {
            int x = anchor.getX() + random.nextInt(11) - 5;
            int z = anchor.getZ() + random.nextInt(11) - 5;
            BlockPos pos = findSurfacePosition(level, x, z);
            if (pos == null || !isWarmBiome(level, pos)) {
                continue;
            }

            Horse horse = EntityType.HORSE.create(level);
            BanditEntity bandit = ModEntities.BANDIT.get().create(level);
            if (horse == null || bandit == null) {
                continue;
            }

            float yaw = random.nextFloat() * 360.0F;
            horse.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
            horse.setPersistenceRequired();
            horse.setVariant(Variant.values()[random.nextInt(Variant.values().length)]);

            bandit.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
            bandit.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
            bandit.setPersistenceRequired();
            bandit.getPersistentData().putLong(
                    BanditEntity.DESPAWN_AT_KEY, level.getGameTime() + BanditEntity.MAX_LIFETIME_TICKS);
            bandit.setTarget(player);
            bandit.setAggressive(true);
            bandit.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
            bandit.setItemSlot(EquipmentSlot.HEAD, hatFor(random));

            if (!level.addFreshEntity(horse)) {
                continue;
            }
            if (!level.addFreshEntity(bandit)) {
                horse.discard();
                continue;
            }
            if (!bandit.startRiding(horse, true)) {
                bandit.discard();
                horse.discard();
                continue;
            }
            spawned++;
        }

        return spawned;
    }

    private static ItemStack hatFor(RandomSource random) {
        return switch (random.nextInt(3)) {
            case 0 -> new ItemStack(ModItems.PROSPECTOR_HAT.get());
            case 1 -> new ItemStack(ModItems.MORGAN_HAT.get());
            default -> new ItemStack(ModItems.SHERIFF_HAT.get());
        };
    }

    private static BlockPos findSpawnPosition(ServerLevel level, ServerPlayer player, RandomSource random) {
        double angle = random.nextDouble() * Math.PI * 2.0D;
        int distance = MIN_SPAWN_DISTANCE + random.nextInt(MAX_SPAWN_DISTANCE - MIN_SPAWN_DISTANCE + 1);
        int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * distance);
        int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * distance);
        return findSurfacePosition(level, x, z);
    }

    private static BlockPos findSurfacePosition(ServerLevel level, int x, int z) {
        BlockPos chunkProbe = new BlockPos(x, level.getMinBuildHeight(), z);
        if (!level.hasChunkAt(chunkProbe) || !level.getWorldBorder().isWithinBounds(chunkProbe)) {
            return null;
        }

        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = new BlockPos(x, y, z);
        return isSafeSpawn(level, pos) ? pos : null;
    }

    private static boolean isSafeSpawn(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
            return false;
        }

        BlockPos below = pos.below();
        return level.getBlockState(pos).isAir()
                && level.getBlockState(pos.above()).isAir()
                && level.getFluidState(pos).isEmpty()
                && level.getFluidState(pos.above()).isEmpty()
                && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    private static boolean isWarmBiome(ServerLevel level, BlockPos pos) {
        var key = level.registryAccess().registryOrThrow(Registries.BIOME).getKey(level.getBiome(pos).value());
        if (key == null) {
            return false;
        }
        String path = key.getPath();
        return path.contains("desert") || path.contains("savanna") || path.contains("badlands");
    }

    private BanditEncounterEvents() {
    }
}
