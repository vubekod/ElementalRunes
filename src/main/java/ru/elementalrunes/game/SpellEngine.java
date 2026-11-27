package ru.elementalrunes.game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import ru.elementalrunes.item.GrimoireItem;
import ru.elementalrunes.registry.ModItems;

public final class SpellEngine {
    private static final String COOLDOWN_TAG = "ElementalRunesLastCast";
    private static final String FLIGHT_TAG = "ElementalRunesFlightUntil";

    public static void cast(ServerPlayer player, String element, String spellId) {
        if (!hasSelectedGrimoire(player, element)) return;
        SpellCatalog.SpellInfo spell = SpellCatalog.forElement(element).stream()
                .filter(s -> s.id().equals(spellId)).findFirst().orElse(null);
        if (spell == null) return;

        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong(COOLDOWN_TAG);
        if (now - last < 12) return;
        player.getPersistentData().putLong(COOLDOWN_TAG, now);

        switch (spellId) {
            case "stone_wall" -> stoneWall(player);
            case "stone_strike" -> strike(player, 7.0F, false, 1.1);
            case "granite_skin" -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 9, 1));
            case "fireball" -> fireball(player);
            case "fire_ring" -> fireRing(player);
            case "flame_wave" -> flameWave(player);
            case "water_jet" -> waterJet(player);
            case "tidal_guard" -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 7, 0));
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 20 * 20, 0));
                player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20 * 10, 0));
            }
            case "geyser" -> geyser(player);
            case "wind_flight" -> startFlight(player);
            case "gust" -> gust(player);
            case "wind_dash" -> dash(player);
            case "lightning_strike" -> lightning(player);
            case "blink" -> blink(player);
            case "chain_spark" -> chainSpark(player);
            default -> { return; }
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.PLAYERS, 0.85F, 0.8F + player.getRandom().nextFloat() * 0.4F);
    }

    private static boolean hasSelectedGrimoire(Player player, String element) {
        for (ItemStackView view : getGrimoires(player)) {
            if (element.equals(view.element)) return true;
        }
        return false;
    }

    private record ItemStackView(String element) {}

    private static List<ItemStackView> getGrimoires(Player player) {
        List<ItemStackView> found = new ArrayList<>();
        player.getInventory().items.forEach(stack -> {
            if (stack.is(ModItems.ELEMENTAL_GRIMOIRE.get())) found.add(new ItemStackView(GrimoireItem.getSelectedElement(stack)));
        });
        player.getInventory().offhand.forEach(stack -> {
            if (stack.is(ModItems.ELEMENTAL_GRIMOIRE.get())) found.add(new ItemStackView(GrimoireItem.getSelectedElement(stack)));
        });
        return found;
    }

    private static HitResult look(Player player, double range) { return player.pick(range, 0.0F, false); }
    private static Vec3 lookPoint(Player player, double range) {
        HitResult hit = look(player, range);
        return hit.getType() == HitResult.Type.MISS ? player.getEyePosition().add(player.getLookAngle().scale(range)) : hit.getLocation();
    }

    private static List<LivingEntity> targetsAlongLook(Player player, double range, double radius) {
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        AABB area = player.getBoundingBox().expandTowards(direction.scale(range)).inflate(radius);
        return player.level().getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive() && e.distanceToSqr(player) <= range * range + 16)
                .stream().filter(e -> {
                    Vec3 to = e.getBoundingBox().getCenter().subtract(start);
                    double along = to.dot(direction);
                    if (along < 0 || along > range) return false;
                    return to.subtract(direction.scale(along)).lengthSqr() <= radius * radius;
                }).sorted(Comparator.comparingDouble(e -> e.distanceToSqr(player))).toList();
    }

    private static void strike(Player player, float damage, boolean setFire, double push) {
        List<LivingEntity> targets = targetsAlongLook(player, 18, 1.4);
        if (!targets.isEmpty()) {
            LivingEntity target = targets.get(0);
            target.hurt(player.damageSources().magic(), damage);
            if (setFire) target.setSecondsOnFire(4);
            target.push(player.getLookAngle().x * push, 0.25, player.getLookAngle().z * push);
        }
        Vec3 point = lookPoint(player, 18);
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 18, 0.45, 0.45, 0.45, 0.12);
        }
    }

    private static void stoneWall(ServerPlayer player) {
        if (!player.mayBuild()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("В этом режиме нельзя создавать блоки."), true);
            return;
        }
        Vec3 forward = player.getLookAngle().multiply(1, 0, 1);
        if (forward.lengthSqr() < 0.01) forward = new Vec3(0, 0, 1);
        forward = forward.normalize();
        BlockPos center = BlockPos.containing(player.position().add(forward.scale(3.2)));
        boolean alongX = Math.abs(forward.x) < Math.abs(forward.z);
        int placed = 0;
        for (int i = -2; i <= 2; i++) {
            for (int y = 0; y < 3; y++) {
                BlockPos pos = center.offset(alongX ? i : 0, y, alongX ? 0 : i);
                if (!player.level().hasChunkAt(pos)) continue;
                BlockState state = player.level().getBlockState(pos);
                if (state.canBeReplaced() && player.level().getBlockState(pos.below()).isSolid()) {
                    player.level().setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 3);
                    placed++;
                }
            }
        }
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.POOF, center.getX() + 0.5, center.getY() + 1, center.getZ() + 0.5, 28, 1.2, 0.6, 1.2, 0.04);
        }
        if (placed == 0) player.displayClientMessage(net.minecraft.network.chat.Component.literal("Здесь нельзя возвести каменную стену."), true);
    }

    private static void fireball(Player player) {
        Vec3 point = lookPoint(player, 18);
        Level level = player.level();
        level.explode(player, point.x, point.y, point.z, 2.0F, Level.ExplosionInteraction.NONE);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                new AABB(point, point).inflate(3.2), e -> e != player)) target.setSecondsOnFire(5);
        if (level instanceof ServerLevel serverLevel) {
            BlockPos center = BlockPos.containing(point);
            if (player.mayBuild()) {
                int placed = 0;
                for (int dx=-2; dx<=2 && placed<7; dx++) for (int dz=-2; dz<=2 && placed<7; dz++) {
                    BlockPos base = center.offset(dx,0,dz);
                    BlockPos fire = base.above();
                    if (serverLevel.hasChunkAt(fire) && serverLevel.getBlockState(base).isSolid()
                            && serverLevel.getBlockState(fire).isAir()) {
                        serverLevel.setBlock(fire, Blocks.FIRE.defaultBlockState(), 3);
                        placed++;
                    }
                }
            }
            serverLevel.sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z, 35, 1, 1, 1, 0.08);
        }
    }

    private static void fireRing(Player player) {
        Level level = player.level();
        AABB area = player.getBoundingBox().inflate(4.5, 2.0, 4.5);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player)) {
            target.hurt(player.damageSources().magic(), 5.0F);
            target.setSecondsOnFire(5);
        }
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.2, player.getZ(), 50, 3.2, 0.25, 3.2, 0.04);
        }
    }

    private static void flameWave(Player player) { strike(player, 5.0F, true, 0.8); }

    private static void waterJet(Player player) {
        List<LivingEntity> targets = targetsAlongLook(player, 20, 1.6);
        if (!targets.isEmpty()) {
            LivingEntity target = targets.get(0);
            target.hurt(player.damageSources().magic(), 6.0F);
            target.push(player.getLookAngle().x * 0.9, 0.25, player.getLookAngle().z * 0.9);
        }
        Vec3 point = lookPoint(player, 20);
        if (player.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.SPLASH, point.x, point.y, point.z, 32, 0.5, 0.5, 0.5, 0.25);
    }

    private static void geyser(Player player) {
        Vec3 point = lookPoint(player, 12);
        AABB area = new AABB(point, point).inflate(2.5, 1.5, 2.5);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player)) {
            target.push(0, 1.35, 0);
        }
        if (player.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.SPLASH, point.x, point.y, point.z, 45, 0.8, 0.5, 0.8, 0.2);
    }

    private static void startFlight(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) return;
        player.getPersistentData().putLong(FLIGHT_TAG, player.level().getGameTime() + 20L * 6);
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;
        player.getAbilities().setFlyingSpeed(0.09F);
        player.connection.send(new ClientboundPlayerAbilitiesPacket(player.getAbilities()));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 7, 0));
        if (player.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 24, 0.7, 0.5, 0.7, 0.03);
    }

    public static void tickFlight(Player player) {
        if (player.level().isClientSide || player.isCreative() || player.isSpectator()) return;
        long until = player.getPersistentData().getLong(FLIGHT_TAG);
        if (until == 0 || player.level().getGameTime() < until) return;
        player.getPersistentData().remove(FLIGHT_TAG);
        player.getAbilities().flying = false;
        player.getAbilities().mayfly = false;
        player.getAbilities().setFlyingSpeed(0.05F);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundPlayerAbilitiesPacket(serverPlayer.getAbilities()));
        }
    }

    private static void gust(Player player) {
        Vec3 direction = player.getLookAngle().normalize();
        AABB area = player.getBoundingBox().expandTowards(direction.scale(9)).inflate(2.0);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player)) {
            Vec3 away = target.position().subtract(player.position()).normalize();
            target.push(away.x * 1.6, 0.35, away.z * 1.6);
        }
        if (player.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.CLOUD,
                player.getX() + direction.x * 3, player.getY() + 1, player.getZ() + direction.z * 3, 35, 1.0, 0.7, 1.0, 0.08);
    }

    private static void dash(ServerPlayer player) {
        Vec3 direction = player.getLookAngle().normalize();
        player.setDeltaMovement(direction.scale(1.85).add(0, 0.22, 0));
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
        if (player.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.CLOUD,
                player.getX(), player.getY(), player.getZ(), 22, 0.45, 0.35, 0.45, 0.08);
    }

    private static void lightning(ServerPlayer player) {
        Vec3 point = lookPoint(player, 24);
        BlockPos pos = BlockPos.containing(point);
        if (!player.level().hasChunkAt(pos)) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(player.level());
        if (bolt != null) {
            bolt.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            player.level().addFreshEntity(bolt);
        }
    }

    private static void blink(ServerPlayer player) {
        HitResult hit = look(player, 24);
        if (hit.getType() != HitResult.Type.BLOCK) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Нужно навести взгляд на поверхность не дальше 24 блоков."), true);
            return;
        }
        BlockPos landing = ((BlockHitResult) hit).getBlockPos().above();
        Vec3 destination = new Vec3(landing.getX() + 0.5, landing.getY(), landing.getZ() + 0.5);
        AABB movedBox = player.getBoundingBox().move(destination.subtract(player.position()));
        if (!player.level().hasChunkAt(landing) || !player.level().noCollision(player, movedBox)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Там недостаточно места для телепортации."), true);
            return;
        }
        Vec3 old = player.position();
        player.teleportTo(destination.x, destination.y, destination.z);
        player.fallDistance = 0;
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.PORTAL, old.x, old.y + 1, old.z, 28, 0.5, 0.8, 0.5, 0.2);
            level.sendParticles(ParticleTypes.PORTAL, destination.x, destination.y + 1, destination.z, 28, 0.5, 0.8, 0.5, 0.2);
        }
    }

    private static void chainSpark(Player player) {
        List<LivingEntity> targets = targetsAlongLook(player, 20, 2.0);
        int hits = 0;
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().magic(), 4.5F);
            if (player.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 14, 0.3, 0.4, 0.3, 0.12);
            if (++hits >= 3) break;
        }
    }

    private SpellEngine() {}
}
