package net.ashstarcrash.bonappetit.core.content.entity;

import net.ashstarcrash.bonappetit.BAConfig;
import net.ashstarcrash.bonappetit.BonAppetit;
import net.ashstarcrash.bonappetit.core.registry.BAEntities;
import net.ashstarcrash.bonappetit.core.registry.BAItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class OrangePeelEntity extends AbstractArrow implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(OrangePeelEntity.class, EntityDataSerializers.ITEM_STACK);
    public Vec3 startPos = Vec3.ZERO;
    private int amplifier = 0;

    public OrangePeelEntity(EntityType<? extends OrangePeelEntity> type, Level level) {
        super(type, level);
    }

    public OrangePeelEntity(Level level, LivingEntity shooter, ItemStack pickupStack) {
        super(BAEntities.ORANGE_PEEL.get(), shooter, level, pickupStack, null);
        this.setItem(pickupStack);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ITEM_STACK, new ItemStack(Items.AMETHYST_SHARD));
    }

    public void setStartPos() {
        this.startPos = this.position();
    }

    public void setAmplifier(int amplifier) {
        this.amplifier = Math.max(0, amplifier);
    }

    public void setShardItem(ItemStack stack) {
        this.setItem(stack);
        this.setPickupItemStack(stack);
    }

    public void setItem(ItemStack stack) {
        this.getEntityData().set(DATA_ITEM_STACK, stack);
    }

    @Override
    public @NotNull ItemStack getItem() {
        return this.getEntityData().get(DATA_ITEM_STACK);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Item", this.getItem().save(this.registryAccess()));
        tag.putInt("ZestAmplifier", this.amplifier);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Item", 10)) {
            ItemStack savedItem = ItemStack.parse(this.registryAccess(), tag.getCompound("Item")).orElse(new ItemStack(BAItems.ORANGE_PEEL.get()));
            this.setShardItem(savedItem);
        }
        this.amplifier = tag.getInt("ZestAmplifier");
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isInWater()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(1.0D / 0.99D));
        }

        if (this.level().isClientSide()) return;
        if (this.position().distanceTo(startPos) >= BAConfig.ZEST_DESPAWN_RANGE.get()) this.discard();

        if (BAConfig.ENABLE_DEV_LOGGING.get()) {
            BonAppetit.LOGGER.info("Zest peel startPos: {}", startPos);
            BonAppetit.LOGGER.info("Zest peel currentPos: {}", this.position());
            BonAppetit.LOGGER.info("Zest peel displacement: {}", this.position().distanceTo(startPos));
        }
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult result) {
        super.onHitBlock(result);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.MOSS_BREAK, SoundSource.AMBIENT, 0.5f, 1.2f);
        this.destroy();
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        if (BAConfig.ZEST_IGNORES_IFRAMES.get()) {
            result.getEntity().invulnerableTime = 0;
        }
        double initialDamage = BAConfig.ZEST_INITIAL_DAMAGE.get();
        double maxMultiplier = initialDamage > 0.0D ? BAConfig.ZEST_MAX_DAMAGE.get() / initialDamage : 1.0D;
        double exponent = BAConfig.ZEST_INITIAL_DAMAGE_SCALING.get() + (BAConfig.ZEST_ADDITIVE_DAMAGE_SCALING.get() * this.amplifier);

        this.setBaseDamage(initialDamage * Mth.clamp(Math.pow(this.position().distanceTo(this.startPos), exponent), 1.0D, maxMultiplier));
        super.onHitEntity(result);
    }

    private void destroy() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY(), this.getZ(), 3, 0.1, 0.1, 0.1, 0.05);
        }
        this.discard();
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(BAItems.ORANGE_PEEL.get());
    }
}