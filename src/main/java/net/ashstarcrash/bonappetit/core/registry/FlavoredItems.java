package net.ashstarcrash.bonappetit.core.registry;

import net.ashstarcrash.bonappetit.compat.ModUtil;
import net.ashstarcrash.bonappetit.core.common.template.BAFlavorCakeBlock;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import static net.ashstarcrash.bonappetit.core.registry.BAEffects.*;
import static net.ashstarcrash.bonappetit.core.registry.BAItems.*;
import static net.ashstarcrash.bonappetit.core.registry.BATags.Items.*;
import static net.minecraft.world.effect.MobEffects.*;

/**
 * Registers every monotonous flavored food (gummies, cookies, popsicles, pies, cakes and their slices).
 * <p>
 * A {@link Flavor} is ONE effect plus an ingredient.
 * Each {@link ItemType} (pie, cake, ...) knows its own nutrition, saturation and default strength/duration.
 * A flavor only lists which item types it gets (its {@link Offer}s).
 * Slices are derived automatically from the base item type, so they are never listed by hand.
 * <p>
 * Registry ids are built as {@code flavor.id + type.suffix} (for example {@code apple_pie} and {@code apple_pie_slice}).
 */
public class FlavoredItems {
    // ------------------------------------------------------------------------------------------
    // Offers
    // ------------------------------------------------------------------------------------------

    /**
     * One item type a flavor is made into.
     *
     * @param type which item type
     * @param hasEffect whether the item carries the flavor's effect
     * @param amplifier effect level
     * @param duration effect duration
     */
    public record Offer(ItemType type, boolean hasEffect, int amplifier, int duration) {}

    /** A cookie with the flavor's effect at the default strength. */
    private static Offer cookie() { return new Offer(ItemType.COOKIE, true, ItemType.COOKIE.amplifier, ItemType.COOKIE.duration); }

    /** A popsicle with the flavor's effect at the default strength. */
    private static Offer popsicle() { return new Offer(ItemType.POPSICLE, true, ItemType.POPSICLE.amplifier, ItemType.POPSICLE.duration); }

    /** A pie (and its slices) with the flavor's effect at the default strength. */
    private static Offer pie() { return new Offer(ItemType.PIE, true, ItemType.PIE.amplifier, ItemType.PIE.duration); }

    /** A cake (and its slices) with the flavor's effect at the default strength. */
    private static Offer cake() { return new Offer(ItemType.CAKE, true, ItemType.CAKE.amplifier, ItemType.CAKE.duration); }

    /**
     * A gummy.
     * Gummies are the one type whose strength differs a lot per flavor because of how each effect works, so they always say it explicitly.
     *
     * @param amplifier effect level (0 = level I)
     * @param duration effect duration in ticks
     */
    private static Offer gummy(int amplifier, int duration) { return new Offer(ItemType.GUMMY, true, amplifier, duration); }

    /**
     * An item of this type that has no effect.
     *
     * @param type which item type to register without an effect
     */
    private static Offer plain(ItemType type) { return new Offer(type, false, 0, 0); }

    // ------------------------------------------------------------------------------------------
    // Flavors
    // ------------------------------------------------------------------------------------------

    /**
     * Every flavor.
     * A flavor is one effect, one ingredient and a list of item types it is made into.
     */
    public enum Flavor {
        // fruits
        APPLE("apple", FlavorIngredient.of(TagOrItem.tag(FOODS_APPLE), TagOrItem.item(() -> APPLE_SLICE)),
                () -> ABSORPTION,
                pie(), cake(), gummy(4, 100)),
        GREEN_APPLE("green_apple", FlavorIngredient.of(TagOrItem.item(() -> BAItems.GREEN_APPLE)),
                () -> ABSORPTION,
                popsicle()),

        BANANA("banana", FlavorIngredient.of(TagOrItem.tag(FOODS_BANANA)),
                () -> AGILITY,
                popsicle(), cake(), gummy(0, 100)),

        CHERRY("cherry", FlavorIngredient.of(TagOrItem.tag(FOODS_CHERRY)),
                () -> TWIN_STRIKE,
                cookie(), pie(), cake(), gummy(3, 200)),

        CHORUS_FRUIT("chorus_fruit", FlavorIngredient.of(TagOrItem.item(() -> Items.CHORUS_FRUIT)),
                () -> REFLECTION, // TODO placeholder effect
                cookie(), popsicle(), pie(), gummy(2, 150)),

        COCONUT("coconut", FlavorIngredient.of(TagOrItem.tag(FOODS_COCONUT), TagOrItem.item(() -> COCONUT_SLICE)),
                () -> RAMPART,
                cookie(), popsicle(), gummy(2, 200)),

        DRAGON_FRUIT("dragon_fruit", FlavorIngredient.of(TagOrItem.tag(FOODS_DRAGON_FRUIT), TagOrItem.item(() -> DRAGON_FRUIT_SLICE)),
                () -> FLAK,
                popsicle(), pie(), gummy(4, 150)),

        GRAPEFRUIT("grapefruit", FlavorIngredient.of(TagOrItem.tag(FOODS_GRAPEFRUIT), TagOrItem.item(() -> GRAPEFRUIT_SLICE)),
                () -> REFLECTION,
                popsicle(), pie(), cake(), gummy(2, 200)),

        GRAPE("grape", FlavorIngredient.of(TagOrItem.tag(FOODS_GRAPE)),
                () -> DISCHARGE, // TODO temp effect
                popsicle(), gummy(2, 200)),

        LEMON("lemon", FlavorIngredient.of(TagOrItem.tag(FOODS_LEMON), TagOrItem.item(() -> LEMON_SLICE)),
                () -> RESONANCE,
                cookie(), popsicle(), pie(), cake(), gummy(9, 20)),

        LIME("lime", FlavorIngredient.of(TagOrItem.tag(FOODS_LIME), TagOrItem.item(() -> LIME_SLICE)),
                () -> DISSONANCE,
                cookie(), popsicle(), pie(), cake(), gummy(9, 20)),

        // TODO: give mango an effect.
        MANGO("mango", FlavorIngredient.of(TagOrItem.tag(FOODS_MANGO)),
                null,
                plain(ItemType.POPSICLE), plain(ItemType.PIE), plain(ItemType.GUMMY)),

        MELON("melon", FlavorIngredient.of(TagOrItem.item(() -> Items.MELON_SLICE)),
                () -> HEAL,
                popsicle(), pie(), gummy(0, 1)),

        ORANGE("orange", FlavorIngredient.of(TagOrItem.tag(FOODS_ORANGE), TagOrItem.item(() -> ORANGE_SLICE)),
                () -> ZEST,
                popsicle(), pie(), cake(), gummy(0, 100)),

        BLOOD_ORANGE("blood_orange", FlavorIngredient.of(TagOrItem.tag(FOODS_BLOOD_ORANGE)),
                () -> NUZLOCKE,
                popsicle(), pie(), cake(), gummy(4, 6000)),

        PASSION_FRUIT("passion_fruit", FlavorIngredient.of(TagOrItem.tag(ModUtil.COMMON.tag(Registries.ITEM, "foods/passion_fruit"))),
                () -> ModUtil.AT.getEffect("spitting", null),
                ModRequirement.of(ModUtil.AT),
                popsicle(), gummy(4, 75)),

        PEACH("peach", FlavorIngredient.of(TagOrItem.tag(FOODS_PEACH)),
                () -> VITALITY,
                popsicle(), gummy(4, 200)),

        PINEAPPLE("pineapple", FlavorIngredient.of(TagOrItem.tag(FOODS_PINEAPPLE)),
                () -> AGILITY, // TODO placeholder effect
                plain(ItemType.CAKE), gummy(0, 100)),

        POMEGRANATE("pomegranate", FlavorIngredient.of(TagOrItem.tag(FOODS_POMEGRANATE), TagOrItem.item(() -> POMEGRANATE_SLICE)),
                () -> PROLIFERATE,
                popsicle(), pie(), gummy(4, 100)),

        // forages
        VANILLA("vanilla", FlavorIngredient.of(TagOrItem.tag(FOODS_VANILLA)),
                () -> null,
                plain(ItemType.POPSICLE), plain(ItemType.GUMMY)),

        COFFEE_CHERRY("coffee_cherry", FlavorIngredient.of(TagOrItem.tag(CROPS_COFFEE)),
                () -> CAFFEINATED,
                gummy(2, 100));

        /** Used as the start of every registry id. */
        public final String id;
        /** What the flavor is made from, used by recipes. */
        public final FlavorIngredient ingredient;
        /** The flavor's single effect, or null if it has none yet. */
        @Nullable public final Supplier<Holder<MobEffect>> effect;
        /** Which item types this flavor is made into. */
        public final Map<ItemType, Offer> offers = new EnumMap<>(ItemType.class);
        @Nullable public final ModRequirement requirement;

        /**
         * @param id start of the registry ids
         * @param ingredient what the flavor is made from
         * @param effect the flavor's one effect, or null for none
         * @param offers the item types this flavor is made into
         */
        Flavor(String id, FlavorIngredient ingredient, @Nullable Supplier<Holder<MobEffect>> effect, Offer... offers) {
            this(id, ingredient, effect, null, offers);
        }

        /**
         * Same as above, but the flavor is only registered while the required mod(s) are loaded.
         *
         * @param requirement which mod(s) must be loaded
         */
        Flavor(String id, FlavorIngredient ingredient, @Nullable Supplier<Holder<MobEffect>> effect, @Nullable ModRequirement requirement, Offer... offers) {
            this.id = id;
            this.ingredient = ingredient;
            this.effect = effect;
            this.requirement = requirement;
            for (Offer offer : offers) this.offers.put(offer.type(), offer);
        }

        /** @return true if the mod this flavor needs (if any) is loaded */
        public boolean isAvailable() {
            return requirement == null || requirement.isMet();
        }
    }

    // ------------------------------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------------------------------

    /**
     * A yes/no check for whether some mod(s) are loaded.
     * Used to hide flavors that depend on another mod.
     */
    @FunctionalInterface
    public interface ModRequirement {
        boolean isMet();

        static ModRequirement of(ModUtil mod) {
            return mod::isLoaded;
        }

        static ModRequirement anyOf(ModUtil... mods) {
            return () -> {
                for (ModUtil mod : mods) if (mod.isLoaded()) return true;
                return false;
            };
        }

        static ModRequirement allOf(ModUtil... mods) {
            return () -> {
                for (ModUtil mod : mods) if (!mod.isLoaded()) return false;
                return true;
            };
        }

        default ModRequirement and(ModRequirement other) {
            return () -> this.isMet() && other.isMet();
        }

        default ModRequirement or(ModRequirement other) {
            return () -> this.isMet() || other.isMet();
        }

        default ModRequirement not() {
            return () -> !this.isMet();
        }
    }

    /**
     * Something that was registered, whether it is a plain item or a block.
     * Lets the rest of the mod treat both the same way.
     */
    public sealed interface RegisteredFood {
        ItemLike asItemLike();
        ResourceLocation getId();

        record ItemBacked(DeferredItem<Item> item) implements RegisteredFood {
            @Override public ItemLike asItemLike() { return item.get(); }
            @Override public ResourceLocation getId() { return item.getId(); }
        }

        record BlockBacked(DeferredBlock<? extends net.minecraft.world.level.block.Block> block) implements RegisteredFood {
            @Override public ItemLike asItemLike() { return block.get(); }
            @Override public ResourceLocation getId() { return block.getId(); }
        }
    }

    /**
     * Either a tag or a single item, used as a recipe ingredient.
     */
    public sealed interface TagOrItem {
        Ingredient toIngredient();

        record Tag(TagKey<Item> tag) implements TagOrItem {
            @Override public Ingredient toIngredient() { return Ingredient.of(tag); }
        }

        record Single(Supplier<ItemLike> item) implements TagOrItem {
            @Override public Ingredient toIngredient() { return Ingredient.of(item.get()); }
        }

        static TagOrItem tag(TagKey<Item> tag) { return new Tag(tag); }
        static TagOrItem item(Supplier<ItemLike> item) { return new Single(item); }
    }

    /**
     * The ingredient a flavor is made from: the whole fruit, or a slice form.
     *
     * @param full the whole fruit
     * @param slice the slice form, or null if the fruit has none
     */
    public record FlavorIngredient(TagOrItem full, @Nullable TagOrItem slice) {
        public static FlavorIngredient of(TagOrItem full) {
            return new FlavorIngredient(full, null);
        }

        public static FlavorIngredient of(TagOrItem full, TagOrItem slice) {
            return new FlavorIngredient(full, slice);
        }

        /** @return the slice if the fruit has one, otherwise the whole fruit */
        public TagOrItem preferSlice() {
            return slice != null ? slice : full;
        }
    }

    // ------------------------------------------------------------------------------------------
    // Item types: the default numbers for each kind of food
    // ------------------------------------------------------------------------------------------

    /**
     * How a slice of a bigger food behaves (for example a pie slice).
     *
     * @param suffix added to the flavor id
     * @param nutrition health restored
     * @param saturation regeneration value
     * @param fast whether the slice is eaten quickly
     * @param amplifier effect level of the slice
     * @param duration effect duration of the slice
     */
    public record SliceForm(String suffix, int nutrition, float saturation, boolean fast, int amplifier, int duration) {}

    /**
     * The kinds of flavored food.
     * This is where the default numbers are, so a meal type sets its own base duration.
     */
    public enum ItemType {
        GUMMY(2, 0.2F, true, "_gummy", 0, 100, null),
        COOKIE(2, 0.125F, true, "_cookie", 0, 100, null),
        POPSICLE(3, 0.3F, false, "_popsicle", 0, 300, null),
        PIE(8, 0.5F, false, "_pie", 1, 900,
                new SliceForm("_pie_slice", 2, 0.5F, true, 1, 200)),
        CAKE(2, 0.1F, false, "_cake", 0, 200,
                new SliceForm("_cake_slice", 2, 0.1F, true, 0, 200));

        public final int nutrition;
        public final float saturation;
        public final boolean fast;
        public final String suffix;
        /** Default effect level for this type. */
        public final int amplifier;
        /** Default effect duration for this type. */
        public final int duration;
        @Nullable public final SliceForm slice;

        ItemType(int nutrition, float saturation, boolean fast, String suffix, int amplifier, int duration, @Nullable SliceForm slice) {
            this.nutrition = nutrition;
            this.saturation = saturation;
            this.fast = fast;
            this.suffix = suffix;
            this.amplifier = amplifier;
            this.duration = duration;
            this.slice = slice;
        }

        public boolean hasSlice() {
            return slice != null;
        }
    }

    // ------------------------------------------------------------------------------------------
    // Registration
    // ------------------------------------------------------------------------------------------

    /** Everything registered here, keyed by registry id, in registration order. */
    public static final Map<String, RegisteredFood> REGISTRY = new LinkedHashMap<>();
    /** Whether each registered id is a slice or a whole food. */
    public static final Map<String, Boolean> IS_SLICE = new LinkedHashMap<>();

    static {
        for (Flavor flavor : Flavor.values()) {
            if (!flavor.isAvailable()) continue;
            for (Offer offer : flavor.offers.values()) {
                registerOffer(flavor, offer);
            }
        }
    }

    public static void touch() {}

    /**
     * Registers one item type of one flavor, plus its slice if the type has one.
     *
     * @param flavor the flavor being registered
     * @param offer which item type, and how strong its effect is
     */
    private static void registerOffer(Flavor flavor, Offer offer) {
        ItemType type = offer.type();
        Supplier<Holder<MobEffect>> effect = offer.hasEffect() ? flavor.effect : null;
        String id = flavor.id + type.suffix;

        if (type == ItemType.CAKE) {
            registerCake(id, type.nutrition, type.saturation, effect, offer.amplifier(), offer.duration());
        } else {
            registerItem(id, type.nutrition, type.saturation, type.fast, effect, offer.amplifier(), offer.duration(), false);
        }

        // slices are derived from the base type and carry the same effect (or none)
        SliceForm slice = type.slice;
        if (slice != null) {
            registerItem(flavor.id + slice.suffix(), slice.nutrition(), slice.saturation(), slice.fast(),
                    effect, slice.amplifier(), slice.duration(), true);
        }
    }

    /**
     * Builds the food stats for one item.
     *
     * @param nutrition  health restored
     * @param saturation regeneration value
     * @param fast whether the food is eaten quickly
     * @param effect the effect to apply, or null for none
     * @param amplifier effect level
     * @param duration effect duration in ticks
     * @return the finished food properties
     */
    private static FoodProperties buildFood(int nutrition, float saturation, boolean fast, @Nullable Supplier<Holder<MobEffect>> effect, int amplifier, int duration) {
        FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
        if (fast) food.fast();
        if (effect != null) {
            // the effect is looked up when the food is eaten, because effects may not exist yet at registration time
            food.effect(() -> {
                Holder<MobEffect> holder = effect.get();
                return holder == null ? null : new MobEffectInstance(holder, duration, amplifier);
            }, 1F);
        }
        return food.build();
    }

    /**
     * Registers a normal food item.
     *
     * @param id full registry id, for example "apple_pie"
     * @param nutrition health restored
     * @param saturation regeneration value
     * @param fast whether the food is eaten quickly
     * @param effect the effect to apply, or null for none
     * @param amplifier effect level
     * @param duration effect duration in ticks
     * @param isSlice whether this is a slice of a bigger food
     */
    private static void registerItem(String id, int nutrition, float saturation, boolean fast, @Nullable Supplier<Holder<MobEffect>> effect, int amplifier, int duration, boolean isSlice) {
        DeferredItem<Item> item = ITEMS.registerItem(id, props -> new Item(props.food(buildFood(nutrition, saturation, fast, effect, amplifier, duration))));

        REGISTRY.put(id, new RegisteredFood.ItemBacked(item));
        IS_SLICE.put(id, isSlice);
    }

    /**
     * Registers a cake block.
     *
     * @param id full registry id, for example "apple_cake"
     * @param nutrition health restored
     * @param saturation regeneration value
     * @param effect the effect to apply, or null for none
     * @param amplifier effect level
     * @param duration effect duration in ticks
     */
    private static void registerCake(String id, int nutrition, float saturation, @Nullable Supplier<Holder<MobEffect>> effect, int amplifier, int duration) {
        DeferredBlock<BAFlavorCakeBlock> block = BABlocks.registerFlavorCakes(id, buildFood(nutrition, saturation, false, effect, amplifier, duration));

        REGISTRY.put(id, new RegisteredFood.BlockBacked(block));
        IS_SLICE.put(id, false);
    }

    // ------------------------------------------------------------------------------------------
    // Lookups
    // ------------------------------------------------------------------------------------------

    /**
     * @param flavor the flavor
     * @param type the item type
     * @return true if this flavor is made into this type and its mod (if any) is loaded
     */
    public static boolean isAvailable(Flavor flavor, ItemType type) {
        return flavor.offers.containsKey(type) && flavor.isAvailable();
    }

    /**
     * Runs code for every registered food of one type, with separate code for whole foods and slices.
     *
     * @param type which item type to loop over
     * @param baseConsumer called for each whole food
     * @param sliceConsumer called for each slice
     */
    public static void forEachRegistered(ItemType type, BiConsumer<Flavor, RegisteredFood> baseConsumer, BiConsumer<Flavor, RegisteredFood> sliceConsumer) {
        for (Flavor flavor : Flavor.values()) {
            if (!isAvailable(flavor, type)) continue;

            RegisteredFood base = REGISTRY.get(flavor.id + type.suffix);
            if (base != null) baseConsumer.accept(flavor, base);

            if (type.slice != null) {
                RegisteredFood slice = REGISTRY.get(flavor.id + type.slice.suffix());
                if (slice != null) sliceConsumer.accept(flavor, slice);
            }
        }
    }

    /**
     * Runs the same code for every registered food of one type.
     *
     * @param type which item type to loop over
     * @param consumer called for each food
     */
    public static void forEachRegistered(ItemType type, BiConsumer<Flavor, RegisteredFood> consumer) {
        forEachRegistered(type, consumer, consumer);
    }

    /**
     * Adds every registered food of one type to the creative tab.
     *
     * @param output the creative tab output
     * @param type which item type to add
     */
    public static void addAllOfType(CreativeModeTab.Output output, ItemType type) {
        forEachRegistered(type, (flavor, food) -> output.accept(food.asItemLike()));
    }

    public static void addGummies(CreativeModeTab.Output output) { addAllOfType(output, ItemType.GUMMY); }
    public static void addCookies(CreativeModeTab.Output output) { addAllOfType(output, ItemType.COOKIE); }
    public static void addPopsicles(CreativeModeTab.Output output) { addAllOfType(output, ItemType.POPSICLE); }
    public static void addPies(CreativeModeTab.Output output) { addAllOfType(output, ItemType.PIE); }
    public static void addCakes(CreativeModeTab.Output output) { addAllOfType(output, ItemType.CAKE); }
}