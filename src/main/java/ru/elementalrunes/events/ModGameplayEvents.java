package ru.elementalrunes.events;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.elementalrunes.ElementalRunes;
import ru.elementalrunes.game.SpellEngine;
import ru.elementalrunes.registry.ModItems;

@Mod.EventBusSubscriber(modid = ElementalRunes.MOD_ID)
public final class ModGameplayEvents {
    @SubscribeEvent
    public static void onBeaconUse(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().getBlockState(event.getPos()).is(Blocks.BEACON)) return;
        ItemStack input = event.getItemStack();
        if (!input.is(Items.WRITABLE_BOOK)) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof BeaconBlockEntity beacon)
                || !isWorkingBeacon(event.getLevel(), event.getPos(), beacon)) return;

        Player player = event.getEntity();
        input.shrink(1);
        ItemStack grimoire = new ItemStack(ModItems.ELEMENTAL_GRIMOIRE.get());
        if (!player.getInventory().add(grimoire)) player.drop(grimoire, false);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                event.getPos().getX() + 0.5, event.getPos().getY() + 1.2, event.getPos().getZ() + 0.5,
                45, 0.7, 0.6, 0.7, 0.08);
        event.getLevel().playSound(null, event.getPos(), net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,
                net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.15F);
    }

    private static boolean isWorkingBeacon(net.minecraft.world.level.Level level,
                                           net.minecraft.core.BlockPos pos,
                                           BeaconBlockEntity beacon) {
        if (beacon.getBeamSections().isEmpty()) return false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                net.minecraft.world.level.block.state.BlockState base = level.getBlockState(pos.below().offset(dx, 0, dz));
                if (!base.is(Blocks.IRON_BLOCK) && !base.is(Blocks.GOLD_BLOCK)
                        && !base.is(Blocks.EMERALD_BLOCK) && !base.is(Blocks.DIAMOND_BLOCK)
                        && !base.is(Blocks.NETHERITE_BLOCK)) return false;
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide) {
            SpellEngine.tickFlight(event.player);
        }
    }

    private ModGameplayEvents() {}
}
