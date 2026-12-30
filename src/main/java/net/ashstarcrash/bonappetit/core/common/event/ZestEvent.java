package net.ashstarcrash.bonappetit.core.common.event;

import net.ashstarcrash.bonappetit.BAConfig;
import net.ashstarcrash.bonappetit.BonAppetit;
import net.ashstarcrash.bonappetit.core.content.entity.OrangePeelEntity;
import net.ashstarcrash.bonappetit.core.registry.BAEffects;
import net.ashstarcrash.bonappetit.core.registry.BAItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = BonAppetit.ID)
public class ZestEvent {
    public static void zestProjectileAttack(LivingEntity entity) {
        Level level = entity.level();
        if (level.isClientSide()) return;

        MobEffectInstance effect = entity.getEffect(BAEffects.ZEST);
        if (effect == null) return;

        int amplifier = effect.getAmplifier();
        OrangePeelEntity peel = new OrangePeelEntity(level, entity, new ItemStack(BAItems.ORANGE_PEEL.get()));
        Vec3 ray = entity.getLookAngle();
        double x = ray.x();
        double y = ray.y();
        double z = ray.z();

        peel.setPos(
                entity.getX(),
                entity.getEyeY() - 0.3,
                entity.getZ()
        );
        peel.shoot(x, y, z, BAConfig.ZEST_INITIAL_VELOCITY.get().floatValue() + (BAConfig.ZEST_ADDITIVE_VELOCITY.get().floatValue() * amplifier), 0.1F);
        peel.setNoGravity(true);
        peel.pickup = Arrow.Pickup.CREATIVE_ONLY;
        peel.setAmplifier(amplifier);
        peel.setStartPos();
        level.addFreshEntity(peel);
    }

    @SubscribeEvent
    public static void onEntityDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        Entity sourceEntity = source.getDirectEntity(); // peels are excluded; a direct return statement isn't needed
        if (sourceEntity == null) return;
        if (!(sourceEntity instanceof LivingEntity attacker)) return;
        if (!attacker.hasEffect(BAEffects.ZEST)) return;

        LivingEntity victim = event.getEntity();
        if (victim == attacker) return;
        if (attacker instanceof Player playerAttacker) {
            if (playerAttacker.getAttackStrengthScale(0.5F) < 1F) {
                return;
            }
        }

        zestProjectileAttack(attacker);
    }

    @SubscribeEvent
    public static void onBowShot(LivingEntityUseItemEvent.Stop event) {
        ItemStack stack = event.getItem();
        Item item = stack.getItem();
        LivingEntity entity = event.getEntity();
        if (!entity.hasEffect(BAEffects.ZEST)) return;

        if (item instanceof ProjectileWeaponItem bow) {
            if (bow instanceof CrossbowItem) return;

            int ticksDrawn = bow.getUseDuration(stack, entity) - event.getDuration();
            if (!(BowItem.getPowerForTime(ticksDrawn) >= 0.95F)) return;
            if (!(entity instanceof Player player && player.getAbilities().instabuild) && entity.getProjectile(stack).isEmpty()) return;

            zestProjectileAttack(entity);
        }

        if (item instanceof TridentItem trident) {
            int ticksDrawn = trident.getUseDuration(stack, entity) - event.getDuration();
            if (!(ticksDrawn >= 10)) return;
            if (stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage() - 1) return;
            if (EnchantmentHelper.getTridentSpinAttackStrength(stack, entity) > 0.0F && !entity.isInWaterOrRain()) return;

            zestProjectileAttack(entity);
        }
    }

    @SubscribeEvent
    public static void onCrossbowShot(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();
        LivingEntity entity = event.getEntity();
        if (!entity.hasEffect(BAEffects.ZEST)) return;

        if (item instanceof CrossbowItem) {
            if (!CrossbowItem.isCharged(stack)) return;

            zestProjectileAttack(entity);
        }
    }
}