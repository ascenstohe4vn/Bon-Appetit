package net.ashstarcrash.bonappetit.core.common.event;

import net.ashstarcrash.bonappetit.BAConfig;
import net.ashstarcrash.bonappetit.BonAppetit;
import net.ashstarcrash.bonappetit.compat.ModUtil;
import net.ashstarcrash.bonappetit.core.common.util.FoodRegenData;
import net.ashstarcrash.bonappetit.core.content.entity.goal.BeeMoveToFruitBushGoal;
import net.ashstarcrash.bonappetit.core.content.entity.goal.BeePollinateFruitGoal;
import net.ashstarcrash.bonappetit.core.registry.BAAttachments;
import net.ashstarcrash.bonappetit.core.registry.BAEffects;
import net.ashstarcrash.bonappetit.core.registry.BAFoodProperties;
import net.ashstarcrash.bonappetit.core.registry.BAItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

@EventBusSubscriber(modid = BonAppetit.ID)
public class GameEvents {
    private record MobEffectConfigRule(Supplier<Holder<MobEffect>> effect, ModConfigSpec.BooleanValue enabled, ModConfigSpec.ConfigValue<List<? extends String>> spawnables) {}
    private static final MobEffectConfigRule[] RULES = new MobEffectConfigRule[] {
            new MobEffectConfigRule(() -> BAEffects.TWIN_STRIKE, BAConfig.TWIN_STRIKE_MOB_SPAWNING, BAConfig.SPAWNABLE_TWIN_STRIKE_MOBS),
            new MobEffectConfigRule(() -> BAEffects.FLAK, BAConfig.FLAK_MOB_SPAWNING, BAConfig.SPAWNABLE_FLAK_MOBS),
            new MobEffectConfigRule(() -> BAEffects.REFLECTION, BAConfig.REFLECTION_MOB_SPAWNING, BAConfig.SPAWNABLE_REFLECTION_MOBS),
            new MobEffectConfigRule(() -> BAEffects.ZEST, BAConfig.ZEST_MOB_SPAWNING, BAConfig.SPAWNABLE_ZEST_MOBS),
            new MobEffectConfigRule(() -> BAEffects.PROLIFERATE, BAConfig.PROLIFERATE_MOB_SPAWNING, BAConfig.SPAWNABLE_PROLIFERATE_MOBS)
    };

    @SubscribeEvent
    public static void addWanderingTrades(WandererTradesEvent event) {
        if (BAConfig.ADDITIONAL_WANDERING_TRADER_TRADES.get()) {
            List<VillagerTrades.ItemListing> common = event.getGenericTrades();
            List<VillagerTrades.ItemListing> rare = event.getRareTrades();

            common.add((entity, randomSource) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 1),
                    new ItemStack(BAItems.CORN_KERNELS.get(), 1), 12, 1, 0.05f));
            common.add((entity, randomSource) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 1),
                    new ItemStack(BAItems.RICE.get(), 1), 12, 1, 0.05f));
            common.add((entity, randomSource) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 1),
                    new ItemStack(Items.MELON, 1), 4, 1, 0.05f));
            common.add((entity, randomSource) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 1),
                    new ItemStack(BAItems.BLACKBERRIES.get(), 2), 12, 1, 0.05f));
            common.add((entity, randomSource) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 1),
                    new ItemStack(Items.SWEET_BERRIES, 2), 12, 1, 0.05f));
            common.add((entity, randomSource) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 1),
                    new ItemStack(Items.CRIMSON_FUNGUS, 1), 9, 1, 0.05f));
            common.add((entity, randomSource) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 1),
                    new ItemStack(Items.WARPED_FUNGUS, 1), 9, 1, 0.05f));

            rare.add((entity, randomSource) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 2),
                    new ItemStack(Items.COCOA_BEANS, 1), 12, 1, 0.05f));
            rare.add((entity, randomSource) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 2),
                    new ItemStack(BAItems.POMEGRANATE_SEEDS.get(), 1), 12, 1, 0.05f));

            if (ModUtil.AT.isLoaded()) {
                common.add((entity, randomSource) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 1),
                        new ItemStack(ModUtil.AT.getItem("passion_fruit"), 1), 4, 1, 0.05f));
                common.add((entity, randomSource) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 1),
                        new ItemStack(ModUtil.AT.getItem("currant"), 2), 12, 1, 0.05f));

                rare.add((entity, randomSource) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 3),
                        new ItemStack(ModUtil.AT.getItem("blood_orange"), 1), 2, 1, 0.05f));
            }
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.getLevel().getDifficulty() != Difficulty.HARD) return;
        if (!(event.getEntity() instanceof LivingEntity living) || !(living instanceof Enemy)) return;

        EntityType<?> type = living.getType();

        for (MobEffectConfigRule rule : RULES) {
            Holder<MobEffect> effectHolder = rule.effect().get();
            if (living.hasEffect(effectHolder)) continue;

            if (event.getLevel().getRandom().nextFloat() < 0.10f) {
                if (BAConfig.isValidEntity(type, rule.enabled(), rule.spawnables())) {
                    living.addEffect(new MobEffectInstance(effectHolder, MobEffectInstance.INFINITE_DURATION, 0));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!event.getItem().getComponents().has(DataComponents.FOOD)) return;

        String id = BuiltInRegistries.ITEM.getKey(event.getItem().getItem()).toString();
        player.getData(BAAttachments.FOOD_DISCOVERY.get()).markEaten(id);
    }

    private static final Map<UUID, Integer> LAST_ONION_TEAR_TICK = new HashMap<>();
    @SubscribeEvent
    public static void onOnionSliceCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!event.getCrafting().is(BAItems.ONION_SLICE.get())) return;

        Player player = event.getEntity();
        Level level = player.level();
        if (level.isClientSide) return;

        int currentTick = level.getServer().getTickCount();
        int lastTick = LAST_ONION_TEAR_TICK.getOrDefault(player.getUUID(), -1);
        if (currentTick == lastTick) return;
        LAST_ONION_TEAR_TICK.put(player.getUUID(), currentTick);

        int radius = BAConfig.ONION_TEAR_RADIUS.get();
        if (radius <= 0) return;

        int ghastRadius = radius * 4;
        AABB area = player.getBoundingBox().inflate(radius);

        AABB ghastArea = player.getBoundingBox().inflate(ghastRadius);
        for (Ghast ghast : level.getEntitiesOfClass(Ghast.class, ghastArea)) {
            if (level.random.nextFloat() < 0.5F) {
                ghast.spawnAtLocation(Items.GHAST_TEAR);
                level.playSound(null, ghast.blockPosition(), SoundEvents.GHAST_AMBIENT, SoundSource.NEUTRAL, 1.0F, 1.2F);
            }
        }

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            entity.hurt(level.damageSources().starve(), 1.0F);
        }

        BlockPos center = player.blockPosition();
        BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))
                .forEach(pos -> {
                    if (level.getBlockState(pos).is(Blocks.OBSIDIAN) && level.random.nextFloat() < 0.2F) {
                        level.setBlockAndUpdate(pos, Blocks.CRYING_OBSIDIAN.defaultBlockState());
                    }
                });
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        FoodRegenData data = player.getData(BAAttachments.FOOD_REGEN.get());
        if (!data.isActive()) return;

        int ticksRemaining = data.getTicksRemaining() - 1;
        int pulseTimer = data.getPulseTimer() + 1;

        int pulseInterval = BAConfig.REGEN_PULSE_INTERVAL.get();
        if (pulseTimer >= pulseInterval) {
            pulseTimer = 0;
            float healAmount = BAConfig.REGEN_PULSE_HEAL_AMOUNT.get().floatValue();
            if (player.getHealth() < player.getMaxHealth() && healAmount > 0.0F) {
                player.heal(healAmount);
            }
        }

        data.setTicksRemaining(Math.max(0, ticksRemaining));
        data.setPulseTimer(pulseTimer);
    }

    @SubscribeEvent
    public static void onSkeletonDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Skeleton skeleton && !skeleton.level().isClientSide()) {
            DamageSource source = event.getSource();

            if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getOwner() == skeleton) {
                // TODO: skeleton.spawnAtLocation(BAItems.MUSIC_DISC_PLACEHOLDER.get());
            }
        }
    }

    @SubscribeEvent
    public static void onCakeInteract(PlayerInteractEvent.RightClickBlock event) {
        if (!BAConfig.CAKE_REPAIRING.get()) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = event.getItemStack();
        if (state.is(Blocks.CAKE)) {
            int bites = state.getValue(CakeBlock.BITES);
            if (stack.is(BAItems.CAKE_SLICE.get()) && bites > 0) {
                if (!level.isClientSide) {
                    level.setBlock(pos, state.setValue(CakeBlock.BITES, bites - 1), 3);
                    level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

                    if (!event.getEntity().getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }
    }

    @SubscribeEvent
    public static void onCakeDamage(LivingIncomingDamageEvent event) {
        if (!BAConfig.CAKE_FALL_CUSHIONING.get()) return;
        if (!event.getSource().is(DamageTypes.FALL)) return;
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        BlockPos landPos = BlockPos.containing(entity.getX(), entity.getY() - 0.1D, entity.getZ());
        BlockState state = level.getBlockState(landPos);

        if (state.is(Blocks.CAKE) || state.getBlock() instanceof CakeBlock || state.is(BlockTags.CANDLE_CAKES)) {
            float newAmount = event.getAmount() * 0.2F;
            event.setAmount(newAmount);
            if (!level.isClientSide && entity.fallDistance > 3.0F) {
                if (level.random.nextFloat() < 0.20F) {
                    level.levelEvent(2001, landPos, Block.getId(state));
                    level.playSound(null, landPos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.5F, 1.0F);
                    level.removeBlock(landPos, false);
                    level.gameEvent(GameEvent.BLOCK_DESTROY, landPos, GameEvent.Context.of(entity, state));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onVanillaCakeEat(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        Player player = event.getEntity();

        if (BAConfig.VANILLA_CAKE_EFFECT.get() && state.is(Blocks.CAKE)) {
            if (player.canEat(false)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);

                if (!level.isClientSide()) {
                    int durationToAdd = 200;
                    MobEffectInstance vigorInstance = player.getEffect(BAEffects.VIGOR);

                    int finalDuration = durationToAdd;
                    if (vigorInstance != null) {
                        finalDuration = Math.min(vigorInstance.getDuration() + durationToAdd, 12000);
                    }

                    player.addEffect(new MobEffectInstance(BAEffects.VIGOR, finalDuration, 0));
                    player.getFoodData().eat(2, 0.1F);
                    player.awardStat(Stats.EAT_CAKE_SLICE);

                    int bites = state.getValue(CakeBlock.BITES);
                    level.gameEvent(player, GameEvent.EAT, pos);

                    if (bites < 6) {
                        level.setBlock(pos, state.setValue(CakeBlock.BITES, bites + 1), 3);
                    } else {
                        level.removeBlock(pos, false);
                        level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onBrewingRecipeRegister(RegisterBrewingRecipesEvent event) {
        PotionBrewing.Builder builder = event.getBuilder();

        builder.addMix(Potions.AWKWARD, BAItems.GOLDEN_STRAWBERRIES.get(), Potions.REGENERATION);
    }

    @SubscribeEvent
    public static void vanillaFoodEffects(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        Item food = event.getItem().getItem();
        FoodProperties vanillaFoodChanges = BAFoodProperties.Compat.VANILLA_EFFECTS.get(food);
        if (vanillaFoodChanges != null) {
            for (FoodProperties.PossibleEffect effect : vanillaFoodChanges.effects()) {
                entity.addEffect(effect.effect());
            }
        }
    }

    @SubscribeEvent
    public static void addTooltipToVanillaFoods(ItemTooltipEvent event) {
        Item food = event.getItemStack().getItem();
        FoodProperties vanillaFoodChanges = BAFoodProperties.Compat.VANILLA_EFFECTS.get(food);
        if (vanillaFoodChanges != null) {
            List<Component> tooltip = event.getToolTip();
            for (FoodProperties.PossibleEffect effect : vanillaFoodChanges.effects()) {
                MobEffectInstance effectInstance = effect.effect();
                MutableComponent effectText = Component.translatable(effectInstance.getDescriptionId());
                Player player = event.getEntity();
                if (effectInstance.getDuration() > 20) {
                    effectText = Component.translatable("potion.withDuration", effectText, MobEffectUtil.formatDuration(effectInstance, 1, player == null ? 20 : player.level().tickRateManager().tickrate()));
                }
                tooltip.add(effectText.withStyle(effectInstance.getEffect().value().getCategory().getTooltipFormatting()));
            }
        }
    }

    @SubscribeEvent
    public static void addFoodTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        FoodProperties food = stack.getFoodProperties(event.getEntity());
        if (food == null) return;

        List<Component> tooltip = event.getToolTip();
        if (!(food.nutrition() <= 0) && !BAConfig.FOOD_STATISTICS_TOOLTIP_DISPLAY.get().equals(BAConfig.FoodStatisticsTooltipDisplay.NONE)) {
            tooltip.add(1, Component.empty());
            tooltip.add(2, Component.empty());
        }
    }

    public static float getBoatFriction(Boat boat, float v) {
        for (var passenger : boat.getPassengers()) {
            if (passenger instanceof LivingEntity entity && entity.hasEffect(BAEffects.AGILITY)) {
                return Math.max(0.98f, v);
            }
        }
        return v;
    }

    @SubscribeEvent
    public static void onBeeJoin(EntityJoinLevelEvent join) {
        if (join.getEntity() instanceof Bee bee) {
            bee.getGoalSelector().addGoal(3, new BeePollinateFruitGoal(bee));
            bee.getGoalSelector().addGoal(4, new BeeMoveToFruitBushGoal(bee));
        }
    }

    @SubscribeEvent
    public static void registerItemColorHandlers(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 1) {
                return stack.get(DataComponents.DYED_COLOR) != null ? (0xFF000000 | stack.get(DataComponents.DYED_COLOR).rgb()) : 0xFFFFFFFF;
            }
            return -1;
        }, BAItems.SUGAR_COOKIE.get());

        event.register((stack, tintIndex) -> {
            return tintIndex == 0 ? DyedItemColor.getOrDefault(stack, -1) : -1;
        }, BAItems.MACARON.get());
    }
}