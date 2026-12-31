package net.ashstarcrash.bonappetit.core.registry;

import net.ashstarcrash.bonappetit.BAConfig;
import net.ashstarcrash.bonappetit.BonAppetit;
import net.ashstarcrash.bonappetit.compat.ModUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import static net.ashstarcrash.bonappetit.core.registry.BAItems.*;
import static net.minecraft.world.item.Items.*;

public class BACreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BonAppetit.ID);

    public static final Supplier<CreativeModeTab> BA_TAB = CREATIVE_MODE_TAB.register("bonappetit_tab", () -> CreativeModeTab.builder().withSearchBar().withTabsBefore(CreativeModeTabs.FOOD_AND_DRINKS)
            .icon(() -> new ItemStack(/*BAConfig.GENERALIZED_CREATIVE_TAB.get() ? */SMOKER/* : DRAGON_FRUIT.get()*/))
            .title(Component.translatable(/*BAConfig.GENERALIZED_CREATIVE_TAB.get() ? */"tab.cooking"/* : "tab.bonappetit"*/))
            .displayItems((itemDisplayParameters, output) -> {
                // TODO: woods
                addTools(output);
                addWorkstations(output);
                // TODO: cabinets
                addServingItems(output);

                addSeeds(output);
                addGrains(output);
                addFruits(output);
                addBerries(output);
                addVeggies(output);
                addForages(output);
                addProduce(output);

                addSpices(output);
                addBakingIngredients(output);

                addMeals(output);
                addConfectionery(output);
                addPastries(output);
                addDrinks(output);
            }).build());

    private static void addTools(CreativeModeTab.Output output) {
        output.accept(PITCHFORK);
    }

    private static void addWorkstations(CreativeModeTab.Output output) {
        altTabAccept(output, FURNACE);
        altTabAccept(output, SMOKER);
        altTabAccept(output, CAULDRON);
        output.accept(BABlocks.COOKING_POT);
        output.accept(BABlocks.DRYING_RACK);
        output.accept(BABlocks.COPPER_TANK);
    }

    private static void addServingItems(CreativeModeTab.Output output) {
        altTabAccept(output, BOWL);
        output.accept(PAPER_PLATE);
        altTabAccept(output, GLASS_BOTTLE);
        output.accept(GLASS_MUG);
        output.accept(GLASS_COCKTAIL);
    }

    private static void addSeeds(CreativeModeTab.Output output) {
        altTabAccept(output, BEETROOT_SEEDS);
        altTabAccept(output, COCOA_BEANS);
        output.accept(CORN_KERNELS);
        if (ModUtil.SUP.isLoaded()) output.accept(ModUtil.SUP.getItem("flax_seeds"));
        altTabAccept(output, MELON_SEEDS);
        altTabAccept(output, PITCHER_POD);
        output.accept(POMEGRANATE_SEEDS);
        altTabAccept(output, PUMPKIN_SEEDS);
        altTabAccept(output, TORCHFLOWER_SEEDS);
        altTabAccept(output, WHEAT_SEEDS);
    }

    private static void addGrains(CreativeModeTab.Output output) {
        output.accept(CORN);
        if (ModUtil.SUP.isLoaded()) output.accept(ModUtil.SUP.getItem("flax"));
        output.accept(RICE);
        altTabAccept(output, WHEAT);
    }

    private static void addFruits(CreativeModeTab.Output output) {
        altTabAccept(output, APPLE);
        output.accept(APPLE_SLICE);
        output.accept(GREEN_APPLE);
        altTabAccept(output, GOLDEN_APPLE);
        altTabAccept(output, ENCHANTED_GOLDEN_APPLE);
        output.accept(APRICOT);
        output.accept(BANANA);
        output.accept(CHERRIES);
        output.accept(GOLDEN_CHERRIES);
        altTabAccept(output, CHORUS_FRUIT);
        output.accept(COCONUT);
        output.accept(COCONUT_SLICE);
        output.accept(DRAGON_FRUIT);
        output.accept(DRAGON_FRUIT_SLICE);
        output.accept(GRAPEFRUIT);
        output.accept(GRAPEFRUIT_SLICE);
        output.accept(GRAPES);
        output.accept(KIWI);
        output.accept(LEMON);
        output.accept(LEMON_SLICE);
        output.accept(LIME);
        output.accept(LIME_SLICE);
        output.accept(MANGO);
        altTabAccept(output, MELON);
        altTabAccept(output, MELON_SLICE);
        altTabAccept(output, GLISTERING_MELON_SLICE);
        output.accept(ORANGE);
        output.accept(ORANGE_SLICE);
        if (ModUtil.AT.isLoaded()) output.accept(ModUtil.AT.getItem("blood_orange"));
        if (ModUtil.AT.isLoaded()) output.accept(ModUtil.AT.getItem("passion_fruit"));
        if (ModUtil.AT.isLoaded()) output.accept(ModUtil.AT.getItem("shimmering_passion_fruit"));
        output.accept(PEACH);
        output.accept(PEAR);
        output.accept(PINEAPPLE);
        output.accept(POMEGRANATE);
        output.accept(POMEGRANATE_SLICE);
        if (ModUtil.AT.isLoaded()) output.accept(ModUtil.AT.getItem("yucca_fruit"));
    }

    private static void addBerries(CreativeModeTab.Output output) {
        output.accept(BLACKBERRIES);
        output.accept(BLUEBERRIES);
        output.accept(CRANBERRIES);
        if (ModUtil.AT.isLoaded()) output.accept(ModUtil.AT.getItem("currant"));
        altTabAccept(output, GLOW_BERRIES);
        if (ModUtil.UA.isLoaded()) output.accept(ModUtil.UA.getItem("mulberries"));
        output.accept(RASPBERRIES);
        output.accept(STRAWBERRIES);
        output.accept(GOLDEN_STRAWBERRIES);
        output.accept(WINGED_STRAWBERRY);
        output.accept(WINGED_GOLDEN_STRAWBERRY);
        altTabAccept(output, SWEET_BERRIES);
    }

    private static void addVeggies(CreativeModeTab.Output output) {
        altTabAccept(output, BEETROOT);
        altTabAccept(output, CARROT);
        altTabAccept(output, GOLDEN_CARROT);
        output.accept(ONION);
        output.accept(ONION_SLICE);
        altTabAccept(output, PITCHER_PLANT);
        altTabAccept(output, POTATO);
        altTabAccept(output, PUMPKIN);
        output.accept(PUMPKIN_SLICE);
    }

    private static void addForages(CreativeModeTab.Output output) {
        // nuts
        output.accept(ACORN);
        output.accept(ALMOND);
        output.accept(CHESTNUT);
        output.accept(HAZELNUT);
        output.accept(PEANUT);
        output.accept(PECAN);
        output.accept(PISTACHIO);
        output.accept(WALNUT);

        output.accept(ROASTED_ACORN);
        output.accept(ROASTED_ALMOND);
        output.accept(ROASTED_CHESTNUT);
        output.accept(ROASTED_HAZELNUT);
        output.accept(ROASTED_PEANUT);
        output.accept(ROASTED_PECAN);
        output.accept(ROASTED_PISTACHIO);
        output.accept(ROASTED_WALNUT);

        // mushrooms and fungi
        altTabAccept(output, RED_MUSHROOM);
        altTabAccept(output, BROWN_MUSHROOM);
        altTabAccept(output, CRIMSON_FUNGUS);
        altTabAccept(output, WARPED_FUNGUS);

        // flowers
        altTabAccept(output, SUNFLOWER);
        altTabAccept(output, TORCHFLOWER);

        // herbs, tea and coffee
        if (ModUtil.AT.isLoaded()) output.accept(ModUtil.AT.getItem("aloe_leaves"));
        output.accept(GREEN_TEA_LEAVES);
        output.accept(YELLOW_TEA_LEAVES);
        output.accept(BLACK_TEA_LEAVES);
        output.accept(COFFEE_CHERRIES);
        output.accept(COFFEE_BEANS);
    }

    private static void addProduce(CreativeModeTab.Output output) {
        // eggs
        altTabAccept(output, EGG);
        altTabAccept(output, SNIFFER_EGG);

        // raw meat and fish
        altTabAccept(output, BEEF);
        altTabAccept(output, CHICKEN);
        altTabAccept(output, PORKCHOP);
        altTabAccept(output, MUTTON);
        altTabAccept(output, RABBIT);
        altTabAccept(output, COD);
        altTabAccept(output, SALMON);
        altTabAccept(output, TROPICAL_FISH);
        altTabAccept(output, PUFFERFISH);

        // cooked meat and fish
        altTabAccept(output, COOKED_BEEF);
        altTabAccept(output, COOKED_CHICKEN);
        altTabAccept(output, COOKED_PORKCHOP);
        altTabAccept(output, COOKED_MUTTON);
        altTabAccept(output, COOKED_RABBIT);
        altTabAccept(output, COOKED_COD);
        altTabAccept(output, COOKED_SALMON);
    }

    private static void addSpices(CreativeModeTab.Output output) {
        output.accept(CINNAMON_STICKS);
        output.accept(CINNAMON_DUST);
    }

    private static void addBakingIngredients(CreativeModeTab.Output output) {
        output.accept(DOUGH);
        output.accept(PIE_CRUST);

        altTabAccept(output, SUGAR_CANE);
        altTabAccept(output, SUGAR);
        output.accept(MOLASSES_BOTTLE);
        altTabAccept(output, HONEY_BLOCK);
        altTabAccept(output, HONEY_BOTTLE);
        if (ModUtil.AUT.isLoaded()) output.accept(ModUtil.AUT.getItem("maple_syrup"));
    }

    private static void addMeals(CreativeModeTab.Output output) {
        // basic meals
        output.accept(WAFER);
        output.accept(CORN_ON_A_COB);
        output.accept(POPCORN);
        output.accept(RAW_CORN_TORTILLA);
        output.accept(CORN_TORTILLA);
        output.accept(CORNBREAD);
        output.accept(ONION_RINGS);
        output.accept(BABlocks.BLOOD_ORANGE_MARMALADE_BLOCK);
        output.accept(BLOOD_ORANGE_MARMALADE_BOTTLE);
        output.accept(DRIED_BANANA);
        output.accept(BANANA_BREAD);
        output.accept(RAISINS);
        output.accept(DRIED_DRAGON_FRUIT);
        output.accept(JERKY);

        // intermediate meals
        output.accept(CHICKEN_QUESADILLA);
        output.accept(JOCKEY_SANDWICH);

        // feasts / good meals
        output.accept(AMBROSIA_SALAD);
        output.accept(JEWELED_RICE_BOWL);
        output.accept(PANETTONE);
        output.accept(PANETTONE_SLICE);
        output.accept(STOLLEN);
        output.accept(STOLLEN_SLICE);
    }

    private static void addConfectionery(CreativeModeTab.Output output) {
        // candy
        FlavoredItems.addGummies(output);
        output.accept(ORANGE_JAWBREAKER);
        output.accept(HONEY_APPLE);
        output.accept(CANDY_APPLE);
        output.accept(CARAMEL_APPLE);
        output.accept(CANDIED_ORANGE_PEELS);
        output.accept(CANDIED_LIME_SLICE);
        output.accept(BLOSSOM_DANGO);
        output.accept(GROVE_DANGO);
        output.accept(TWILIGHT_DANGO);
        output.accept(SUNRISE_DANGO);

        // chocolate + caramel
        output.accept(CARAMEL);
        output.accept(CHOCOLATE_BAR);
        output.accept(BROWNIE);

        // cookies
        output.accept(PLAIN_COOKIE);
        output.accept(SUGAR_COOKIE);
        FlavoredItems.addCookies(output);
        output.accept(SNICKERDOODLE);
        output.accept(ECLIPSE_COOKIE);
        output.accept(GOLDEN_COOKIE);
        output.accept(MACARON);

        // frozen + puddings
        FlavoredItems.addPopsicles(output);
        output.accept(ORANGE_SORBET);
        output.accept(ORANGE_SHERBET);
        output.accept(ORANGE_PUDDING);
    }

    private static void addPastries(CreativeModeTab.Output output) {
        FlavoredItems.addPies(output);
        output.accept(PUMPKIN_PIE_SLICE);

        altTabAccept(output, CAKE);
        output.accept(CAKE_SLICE);
        FlavoredItems.addCakes(output);

        output.accept(SPONGECAKE);
        if (ModUtil.AT.isLoaded()) output.accept(COCHINEAL_SPONGECAKE);
    }

    private static void addDrinks(CreativeModeTab.Output output) {
        // water
        output.accept(WATER_MUG);

        // coffee
        output.accept(COFFEE);
        output.accept(DRAGON_FRUIT_LATTE);

        // milks
        output.accept(MILK_BOTTLE);
        output.accept(BANANA_MILK_BOTTLE);
        output.accept(BLUEBERRY_MILK_BOTTLE);
        output.accept(CARROT_MILK_BOTTLE);
        output.accept(CHOCOLATE_MILK_BOTTLE);
        output.accept(COCONUT_MILK_BOTTLE);
        output.accept(COFFEE_MILK_BOTTLE);
        output.accept(PEACH_MILK_BOTTLE);
        output.accept(STRAWBERRY_MILK_BOTTLE);

        // juices
        output.accept(APPLE_JUICE);
        output.accept(LEMONADE);
        output.accept(LIMEADE);
        output.accept(ORANGE_JUICE);

        // teas
        generateTisanes(output, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);

        // mixed / processed drinks
        output.accept(HORCHATA);
        output.accept(APPLE_CIDER);
        output.accept(BANANA_SMOOTHIE);
        output.accept(STRAWBERRY_BANANA_SMOOTHIE);
        output.accept(PINK_LEMONADE);
        output.accept(PINK_LIMEADE);
        output.accept(BLUEBERRY_LIMEADE);
        output.accept(CHERRY_LIME_REFRESHER);
        output.accept(LIME_GREEN_TEA);
        if (ModUtil.AT.isLoaded()) output.accept(CURRANT_SQUASH);

        // alcohols
        output.accept(APPLEJACK);
        output.accept(PINK_LADY);
    }

    private static void altTabAccept(CreativeModeTab.Output output, ItemLike item) {
        if (BAConfig.GENERALIZED_CREATIVE_TAB.get()) output.accept(item);
    }

    private static void generateTisanes(CreativeModeTab.Output output, CreativeModeTab.TabVisibility tabVisibility) {
        List<SuspiciousEffectHolder> list = SuspiciousEffectHolder.getAllEffectHolders();
        Set<ItemStack> set = ItemStackLinkedSet.createTypeAndComponentsSet();

        for(SuspiciousEffectHolder suspiciouseffectholder : list) {
            ItemStack itemstack = new ItemStack(TISANE.get());
            itemstack.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, suspiciouseffectholder.getSuspiciousEffects());
            set.add(itemstack);
        }

        output.acceptAll(set, tabVisibility);
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}