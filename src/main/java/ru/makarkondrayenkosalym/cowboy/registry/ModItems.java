package ru.makarkondrayenkosalym.cowboy.registry;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.item.CowboyHatItem;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, WildWestMod.MOD_ID);

    public static final RegistryObject<Item> PROSPECTOR_HAT =
            ITEMS.register("prospector_hat", () -> new CowboyHatItem(CowboyHatItem.Style.PROSPECTOR));
    public static final RegistryObject<Item> MORGAN_HAT =
            ITEMS.register("morgan_hat", () -> new CowboyHatItem(CowboyHatItem.Style.MORGAN));
    public static final RegistryObject<Item> SHERIFF_HAT =
            ITEMS.register("sheriff_hat", () -> new CowboyHatItem(CowboyHatItem.Style.SHERIFF));

    private ModItems() {
    }
}
