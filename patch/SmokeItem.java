package ru.romych.vapormotion;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class SmokeItem extends Item {
    private static final int MIN_USE_TICKS = 7;
    private static final int MAX_INHALE_PARTICLES = 4;
    private static final int MAX_EXHALE_PARTICLES = 8;
    private static final int MAX_RING_SEGMENTS = 18;

    private final int useDuration;
    private final int puffDensity;
    private final int ringCount;
    private final float ringRadius;
    private final int ringSegments;
    private final int smokeInterval;

    public SmokeItem(Properties properties, int useDuration, int puffDensity, int ringCount,
                     float ringRadius, int ringSegments, int smokeInterval) {
        super(properties);
        this.useDuration = useDuration;
        this.puffDensity = Math.max(1, Math.min(MAX_INHALE_PARTICLES, puffDensity));
        this.ringCount = Math.max(0, Math.min(2, ringCount));
        this.ringRadius = Math.max(0.08f, Math.min(0.15f, ringRadius));
        this.ringSegments = Math.max(10, Math.min(MAX_RING_SEGMENTS, ringSegments));
        this.smokeInterval = Math.max(8, smokeInterval);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            float pitch = 0.94f + player.getRandom().nextFloat() * 0.12f;
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.VAPOR_INHALE, SoundSource.PLAYERS, 0.42f, pitch);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        // Ванильная поза рога подносит предмет ко рту и работает также в F5.
        return ItemUseAnimation.TOOT_HORN;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return useDuration;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (!level.isClientSide() || remainingUseTicks % smokeInterval != 0) {
            return;
        }
        emitInhale(level, user);
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remainingUseTicks) {
        if (level.isClientSide() && useDuration - remainingUseTicks >= MIN_USE_TICKS) {
            emitExhale(level, user);
        }
        return false;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level.isClientSide()) {
            emitExhale(level, user);
        }
        return stack;
    }

    private void emitInhale(Level level, LivingEntity user) {
        Vec3 look = user.getLookAngle().normalize();
        Vec3 mouth = mouthPosition(user, look);
        for (int i = 0; i < puffDensity; i++) {
            double spread = 0.012 + user.getRandom().nextDouble() * 0.014;
            level.addParticle(ParticleTypes.SMOKE,
                    mouth.x + user.getRandom().nextGaussian() * spread,
                    mouth.y + user.getRandom().nextGaussian() * spread,
                    mouth.z + user.getRandom().nextGaussian() * spread,
                    -look.x * 0.012,
                    -0.004 + user.getRandom().nextDouble() * 0.012,
                    -look.z * 0.012);
        }
    }

    private void emitExhale(Level level, LivingEntity user) {
        Vec3 look = user.getLookAngle().normalize();
        Vec3 mouth = mouthPosition(user, look).add(look.scale(0.09));
        int particles = Math.min(MAX_EXHALE_PARTICLES, puffDensity * 2);

        for (int i = 0; i < particles; i++) {
            double spread = 0.018 + user.getRandom().nextDouble() * 0.035;
            double speed = 0.028 + user.getRandom().nextDouble() * 0.024;
            double vx = look.x * speed + user.getRandom().nextGaussian() * 0.004;
            double vy = look.y * speed + 0.008 + user.getRandom().nextDouble() * 0.012;
            double vz = look.z * speed + user.getRandom().nextGaussian() * 0.004;
            double x = mouth.x + user.getRandom().nextGaussian() * spread;
            double y = mouth.y + user.getRandom().nextGaussian() * spread;
            double z = mouth.z + user.getRandom().nextGaussian() * spread;

            level.addParticle(ParticleTypes.SMOKE, x, y, z, vx, vy, vz);
            if (i == 0 || (puffDensity >= 4 && i == 3)) {
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        x, y, z, vx * 0.7, vy * 0.7, vz * 0.7);
            }
        }

        emitRings(level, mouth, look);
    }

    private void emitRings(Level level, Vec3 origin, Vec3 look) {
        if (ringCount == 0) {
            return;
        }
        Vec3 referenceUp = Math.abs(look.y) > 0.92
                ? new Vec3(0.0, 0.0, 1.0)
                : new Vec3(0.0, 1.0, 0.0);
        Vec3 right = look.cross(referenceUp).normalize();
        Vec3 up = right.cross(look).normalize();

        for (int ring = 0; ring < ringCount; ring++) {
            double radius = ringRadius * (1.0 + ring * 0.72);
            int segments = Math.min(MAX_RING_SEGMENTS, ringSegments + ring * 2);
            Vec3 ringOrigin = origin.add(look.scale(ring * 0.075));

            for (int i = 0; i < segments; i++) {
                double angle = (Math.PI * 2.0 * i) / segments;
                Vec3 radial = right.scale(Math.cos(angle) * radius)
                        .add(up.scale(Math.sin(angle) * radius));
                Vec3 point = ringOrigin.add(radial);
                Vec3 velocity = look.scale(0.035 + ring * 0.008)
                        .add(radial.scale(0.012));
                level.addParticle(ParticleTypes.SMOKE,
                        point.x, point.y, point.z,
                        velocity.x, velocity.y, velocity.z);
            }
        }
    }

    private Vec3 mouthPosition(LivingEntity user, Vec3 look) {
        return user.getEyePosition().add(look.scale(0.31)).add(0.0, -0.15, 0.0);
    }
}
