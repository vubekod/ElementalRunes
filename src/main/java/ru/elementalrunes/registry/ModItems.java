package ru.elementalrunes.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.elementalrunes.ElementalRunes;
import ru.elementalrunes.item.GrimoireItem;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ElementalRunes.MOD_ID);
    public static final RegistryObject<Item> ELEMENTAL_GRIMOIRE = ITEMS.register("elemental_grimoire",
            () -> new GrimoireItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    private ModItems() {}
}
