package ru.elementalrunes.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.DistExecutor;
import ru.elementalrunes.client.ClientHooks;

public class GrimoireItem extends Item {
    public static final String SELECTED_ELEMENT_TAG = "ElementalRunesSelectedElement";

    public GrimoireItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> ClientHooks.openGrimoire(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static String getSelectedElement(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? "" : tag.getString(SELECTED_ELEMENT_TAG);
    }

    public static void setSelectedElement(ItemStack stack, String element) {
        stack.getOrCreateTag().putString(SELECTED_ELEMENT_TAG, element);
    }
}
