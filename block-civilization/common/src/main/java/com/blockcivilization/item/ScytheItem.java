package com.blockcivilization.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import java.util.List;

public class ScytheItem extends Item {
    private static final float SWEEP_RANGE = 2.0F;
    private static final float SWEEP_WIDTH = 1.0F;
    private static final float SWEEP_DAMAGE_RATIO = 0.5F;

    public ScytheItem(ToolMaterial material, Properties properties) {
        super(material.applySwordProperties(properties, 2.0F, -2.8F));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.level().isClientSide() && attacker instanceof Player player) {
            applySweepAttack(player, target);
        }
        super.hurtEnemy(stack, target, attacker);
    }

    private void applySweepAttack(Player attacker, LivingEntity mainTarget) {
        Level level = attacker.level();
        Vec3 attackerPos = attacker.position();
        Vec3 targetPos = mainTarget.position();

        Vec3 direction = targetPos.subtract(attackerPos).normalize();
        Vec3 perpendicular = new Vec3(-direction.z, 0, direction.x);

        float baseDamage = (float) attacker.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        float sweepDamage = baseDamage * SWEEP_DAMAGE_RATIO;

        AABB searchBox = attacker.getBoundingBox().inflate(SWEEP_RANGE + 2);
        List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity != attacker && entity != mainTarget && entity.isAlive()
        );

        boolean hitAny = false;
        for (LivingEntity entity : nearbyEntities) {
            Vec3 toEntity = entity.position().subtract(attackerPos);

            double dotForward = toEntity.dot(direction);
            if (dotForward < 0 || dotForward > SWEEP_RANGE + 2) continue;

            double dotPerp = Math.abs(toEntity.dot(perpendicular));
            if (dotPerp > SWEEP_WIDTH) continue;

            entity.hurt(level.damageSources().playerAttack(attacker), sweepDamage);

            Vec3 knockbackDir = entity.position().subtract(attackerPos).normalize();
            entity.knockback(
                    0.4F,
                    -knockbackDir.x,
                    -knockbackDir.z
            );

            hitAny = true;
        }

        if (hitAny && level instanceof ServerLevel serverLevel) {
            Vec3 midPos = attackerPos.add(targetPos).scale(0.5);
            serverLevel.sendParticles(
                    ParticleTypes.SWEEP_ATTACK,
                    midPos.x, midPos.y + 1.0, midPos.z,
                    3, 0.5, 0.5, 0.5, 0.0
            );
            serverLevel.playSound(
                    null,
                    attacker.blockPosition(),
                    SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS,
                    1.0F, 1.0F
            );
        }
    }
}
