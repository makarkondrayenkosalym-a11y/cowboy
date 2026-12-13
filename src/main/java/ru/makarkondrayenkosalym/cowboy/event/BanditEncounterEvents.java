package ru.makarkondrayenkosalym.cowboy.event;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.entity.BanditEntity;
import ru.makarkondrayenkosalym.cowboy.registry.ModEntities;
import ru.makarkondrayenkosalym.cowboy.registry.ModItems;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Mod.EventBusSubscriber(modid = WildWestMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BanditEncounterEvents {
    private static final long CHECK_INTERVAL = 1200L;
    private static final long COOLDOWN_TICKS = 12000L;
    private static final ConcurrentMap<UUID, Long> NEXT_ENCOUNTER = new ConcurrentHashMap<>();
    private static final String[] SHOUTS = {
            "Damn it! Hands where I can see them!",
            "This road belongs to us!",
            "Drop your valuables, stranger!",
            "Hey! You picked the wrong trail!"
    };

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % CHECK_INTERVAL != 0) {
            return;
        }

        ServerLevel level = player.serverLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL || !isWarmBiome(level, player.blockPosition())) {
            return;
        }

        long now = level.getGameTime();
        if (NEXT_ENCOUNTER.getOrDefault(player.getUUID(), 0L) > now || player.getRandom().nextInt(8) != 0) {
            return;
        }

        int spawned = spawnGang(level, player);
        if (spawned > 0) {
            NEXT_ENCOUNTER.put(player.getUUID(), now + COOLDOWN_TICKS);
            String line = SHOUTS[player.getRandom().nextInt(SHOUTS.length)];
            player.sendSystemMessage(Component.literal("» " + line)
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        }
    }

    private static int spawnGang(ServerLevel level, ServerPlayer player) {
        RandomSource random = player.getRandom();
        BlockPos anchor = findSpawnPosition(level, player, random);
        if (anchor == null) {
            return 0;
        }

        int count = 3 + random.nextInt(2);
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            BlockPos pos = anchor.offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
            if (!isSafeSpawn(level, pos) || !isWarmBiome(level, pos)) {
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

            bandit.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
            bandit.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
            bandit.setPersistenceRequired();
            bandit.setTarget(player);
            bandit.setAggressive(true);
            bandit.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
            bandit.setItemSlot(EquipmentSlot.HEAD, hatFor(random));
            bandit.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
            bandit.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));

            if (!level.addFreshEntity(horse)) {
                continue;
            }
            if (!level.addFreshEntity(bandit)) {
                horse.discard();
                continue;
            }
            bandit.startRiding(horse, true);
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
        int distance = 32 + random.nextInt(13);
        int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * distance);
        int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * distance);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos candidate = new BlockPos(x, y, z);
        return isSafeSpawn(level, candidate) && isWarmBiome(level, candidate) ? candidate : null;
    }

    private static boolean isSafeSpawn(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
            return false;
        }
        return level.getBlockState(pos).isAir()
                && level.getBlockState(pos.above()).isAir()
                && level.getFluidState(pos).isEmpty()
                && level.getFluidState(pos.above()).isEmpty()
                && level.getBlockState(pos.below()).isSolidRender(level, pos.below());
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
