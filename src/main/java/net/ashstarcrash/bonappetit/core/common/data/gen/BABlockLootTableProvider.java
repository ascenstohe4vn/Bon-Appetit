package net.ashstarcrash.bonappetit.core.common.data.gen;

import net.ashstarcrash.bonappetit.core.common.template.BAFlavorCandleCakeBlock;
import net.ashstarcrash.bonappetit.core.common.util.MinMaxRange;
import net.ashstarcrash.bonappetit.core.registry.BAItems;
import net.ashstarcrash.bonappetit.core.registry.FlavoredItems;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Map;
import java.util.Set;

import static net.ashstarcrash.bonappetit.core.registry.BABlocks.*;

public class BABlockLootTableProvider extends BlockLootSubProvider {
    private final Set<Block> knownBlocks = new java.util.HashSet<>();
    protected BABlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        Holder<Enchantment> fortune = this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);

        addBerryBushLoot(BLACKBERRY_BUSH.get(), BAItems.BLACKBERRIES, new MinMaxRange(1F, 3F), new MinMaxRange(2F, 4F), fortune);

        dropSelf(COPPER_TANK.get());
        dropSelf(BLOOD_ORANGE_MARMALADE_BLOCK.get());
        dropSelf(COCHINEAL_SPONGECAKE.get());
        dropCake(Blocks.CAKE, BAItems.CAKE_SLICE.get());
        for (FlavoredItems.Flavor flavor : FlavoredItems.Flavor.values()) {
            if (!FlavoredItems.isAvailable(flavor, FlavoredItems.ItemType.CAKE)) continue;

            FlavoredItems.RegisteredFood cake = FlavoredItems.REGISTRY.get(flavor.id + FlavoredItems.ItemType.CAKE.suffix);
            FlavoredItems.RegisteredFood slice = FlavoredItems.REGISTRY.get(flavor.id + FlavoredItems.ItemType.CAKE.slice.suffix());
            if (cake == null || slice == null) continue;

            dropCake((Block) cake.asItemLike(), slice.asItemLike());
        }
    }

    protected void addBerryBushLoot(Block block, ItemLike item, MinMaxRange age2, MinMaxRange age3, Holder<Enchantment> fortune) {
        this.add(block, LootTable.lootTable()
                .withPool(berryPool(block, item, 3, age3.min(), age3.max(), fortune))
                .withPool(berryPool(block, item, 2, age2.min(), age2.max(), fortune))
                .apply(ApplyExplosionDecay.explosionDecay()));
    }

    private static LootPool.Builder berryPool(Block block, ItemLike item, int age, float min, float max, Holder<Enchantment> fortune) {
        StatePropertiesPredicate.Builder agePredicate = StatePropertiesPredicate.Builder.properties().hasProperty(SweetBerryBushBlock.AGE, age);
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .setBonusRolls(ConstantValue.exactly(0.0F))
                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(agePredicate))
                .add(LootItem.lootTableItem(item))
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))
                .apply(ApplyBonusCount.addUniformBonusCount(fortune, 1));
    }

    protected void dropCake(Block cakeBlock, ItemLike sliceItem) {
        for (BAFlavorCandleCakeBlock candleCake : BAFlavorCandleCakeBlock.getCandleCakes()) {
            if (candleCake.getCake() == cakeBlock) {
                this.addCandleCakeLoot(candleCake, candleCake.getCandle(), cakeBlock, sliceItem);
            }
        }
        if (cakeBlock == Blocks.CAKE) {
            getVanillaCandleCakes().forEach((candle, candleCake) ->
                    this.addCandleCakeLoot(candleCake, candle, cakeBlock, sliceItem)
            );
        }
        this.add(cakeBlock, LootTable.lootTable().withPool(
                LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(cakeBlock)
                                .when(this.hasSilkTouch())
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(cakeBlock).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CakeBlock.BITES, 0)))
                                .otherwise(
                                        LootItem.lootTableItem(sliceItem)
                                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(7)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(cakeBlock).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CakeBlock.BITES, 0))))
                                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(6)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(cakeBlock).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CakeBlock.BITES, 1))))
                                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(5)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(cakeBlock).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CakeBlock.BITES, 2))))
                                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(cakeBlock).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CakeBlock.BITES, 3))))
                                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(3)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(cakeBlock).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CakeBlock.BITES, 4))))
                                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(cakeBlock).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CakeBlock.BITES, 5))))
                                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(cakeBlock).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CakeBlock.BITES, 6))))
                                )
                        )
        ));
    }
    protected void addCandleCakeLoot(Block candleCakeBlock, ItemLike candleItem, Block baseCake, ItemLike sliceItem) {
        this.add(candleCakeBlock, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(candleItem)))

                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity()))
                        .add(LootItem.lootTableItem(baseCake).when(this.hasSilkTouch())))

                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity()))
                        .when(this.hasSilkTouch().invert())
                        .add(LootItem.lootTableItem(sliceItem)
                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(7.0F)))))
        );
    }
    private static Map<Block, Block> getVanillaCandleCakes() {
        return Map.ofEntries(
                Map.entry(Blocks.CANDLE, Blocks.CANDLE_CAKE),
                Map.entry(Blocks.WHITE_CANDLE, Blocks.WHITE_CANDLE_CAKE),
                Map.entry(Blocks.ORANGE_CANDLE, Blocks.ORANGE_CANDLE_CAKE),
                Map.entry(Blocks.MAGENTA_CANDLE, Blocks.MAGENTA_CANDLE_CAKE),
                Map.entry(Blocks.LIGHT_BLUE_CANDLE, Blocks.LIGHT_BLUE_CANDLE_CAKE),
                Map.entry(Blocks.YELLOW_CANDLE, Blocks.YELLOW_CANDLE_CAKE),
                Map.entry(Blocks.LIME_CANDLE, Blocks.LIME_CANDLE_CAKE),
                Map.entry(Blocks.PINK_CANDLE, Blocks.PINK_CANDLE_CAKE),
                Map.entry(Blocks.GRAY_CANDLE, Blocks.GRAY_CANDLE_CAKE),
                Map.entry(Blocks.LIGHT_GRAY_CANDLE, Blocks.LIGHT_GRAY_CANDLE_CAKE),
                Map.entry(Blocks.CYAN_CANDLE, Blocks.CYAN_CANDLE_CAKE),
                Map.entry(Blocks.PURPLE_CANDLE, Blocks.PURPLE_CANDLE_CAKE),
                Map.entry(Blocks.BLUE_CANDLE, Blocks.BLUE_CANDLE_CAKE),
                Map.entry(Blocks.BROWN_CANDLE, Blocks.BROWN_CANDLE_CAKE),
                Map.entry(Blocks.GREEN_CANDLE, Blocks.GREEN_CANDLE_CAKE),
                Map.entry(Blocks.RED_CANDLE, Blocks.RED_CANDLE_CAKE),
                Map.entry(Blocks.BLACK_CANDLE, Blocks.BLACK_CANDLE_CAKE)
        );
    }

    @Override
    protected void dropSelf(Block block) {
        this.knownBlocks.add(block);
        super.dropSelf(block);
    }

    @Override
    protected void add(Block block, LootTable.Builder builder) {
        this.knownBlocks.add(block);
        super.add(block, builder);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return this.knownBlocks;
    }
}