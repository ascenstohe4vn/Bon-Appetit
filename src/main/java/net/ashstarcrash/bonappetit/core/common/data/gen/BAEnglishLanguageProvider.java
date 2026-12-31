package net.ashstarcrash.bonappetit.core.common.data.gen;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.ashstarcrash.bonappetit.BAConfig;
import net.ashstarcrash.bonappetit.BonAppetit;
import net.ashstarcrash.bonappetit.compat.ModUtil;
import net.ashstarcrash.bonappetit.core.registry.BABlocks;
import net.ashstarcrash.bonappetit.core.registry.BAEffects;
import net.ashstarcrash.bonappetit.core.registry.BAEntities;
import net.ashstarcrash.bonappetit.core.registry.BAItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class BAEnglishLanguageProvider extends LanguageProvider {
    String BA = BonAppetit.ID;
    String MC = ModUtil.MC.id();
    String C = ModUtil.COMMON.id();

    private static final Map<String, String> ITEM_OVERRIDES = Map.ofEntries(
            Map.entry("blackberries", "Blackberries"),
            Map.entry("corn_on_a_cob", "Corn on a Cob")
    );
    private static final Map<String, String> BLOCK_OVERRIDES = Map.ofEntries(

    );

    public BAEnglishLanguageProvider(PackOutput output) {
        super(output, BonAppetit.ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("tab." + BA, "Bon Appétit");
        add("tab.cooking", "Cooking");

        //recipe viewers
        add("jei." + BA + ".category.cooking_pot", "Pot Cooking");

        add("emi.info.macarons",
                "Macarons are able to be dyed like leather armor!");

        //items
        add("item." + MC + ".bread", "Wheat Bread");

        //effect desc
        add("effect." + BA + ".twin_strike.description",
                "Makes all attacks hit twice, with the second hit doing less damage; higher levels increase the second hit's damage.");
        add("effect." + BA + ".reflection.description",
                "Has a chance to reflect any projectiles that make contact with the user; higher levels increase the chance.");
        add("effect." + BA + ".zest.description",
                "Temporary description!");
        add("effect." + BA + ".agility.description",
                "Temporary description!");
        add("effect." + BA + ".resonance.description",
                "Spawns a potion cloud with all your positive effects; higher levels increase the cloud duration and size.");
        add("effect." + BA + ".dissonance.description",
                "Spawns a potion cloud with all your negative effects; higher levels increase the cloud duration and size.");
        add("effect." + BA + ".vitality.description",
                "Grants the user additional max health, but damages them for double that upon the effect's expiration; higher levels increase the max health given.");
        add("effect." + BA + ".flak.description",
                "Has a chance to shoot out shard shrapnel upon taking damage; higher levels increase the chance of it activating, the damage of the shards, and the amount of shards shot out.");
        add("effect." + BA + ".proliferate.description",
                "Makes all attacks inflict a stacking Seeded effect that ruptures after a certain number of hits; higher levels increase the damage dealt by the rupture.");
        add("effect." + BA + ".seeded.description",
                "Ruptures after a certain level, dealing magic damage dependent on the level of Proliferate on the attacker. Additionally obscures part of the health bar with a parasitic vine; higher levels obscure more.");
        add("effect." + BA + ".rooted.description",
                "Increases knockback resistance and armor for the user.");
        add("effect." + BA + ".caffeinated.description",
                "Increases attack speed and mining speed, and reduces the movement speed reduction from blocks like Soul Sand.");

        //advancements
        add("advancements.husbandry.wake_and_bake.title", "Wake And Bake");
        add("advancements.husbandry.wake_and_bake.description",
                "Bake a cookie");
        add("advancements.husbandry.lucky_day.title", "Lucky Day");
        add("advancements.husbandry.lucky_day.description",
                "Consume a golden cookie");
        add("advancements.husbandry.black_cats_paw.title", "Black Cat's Paw");
        add("advancements.husbandry.black_cats_paw.description",
                "Obtain 777 golden cookies and question your sanity");
        add("advancements.husbandry.not_a_lie.title", "Not a Lie");
        add("advancements.husbandry.not_a_lie.description",
                "You will bake every flavor of cake there is... and then there will be cake.");
        add("advancements.story.not_tomorrow_thank_you.title", "Not Tomorrow Either, Thank You");
        add("advancements.story.not_tomorrow_thank_you.description",
                "Reflect a projectile using the power of grapefruits");
        add("advancements.adventure.wearing_the_inside_out.title", "Wearing the Inside Out");
        add("advancements.adventure.wearing_the_inside_out.description",
                "Rend a mob apart from the inside out using the power of a pomegranate");
        add("advancements.adventure.nothing_to_fear_but.title", "Nothing To Fear But...");
        add("advancements.adventure.nothing_to_fear_but.description",
                "Rend apart a piglin from the inside out and teach it there's nothing to be afraid of!");

        //tags
        add("tag.item." + BA + ".serving_containers", "Serving Containers");
        add("tag.item." + C  + ".citrus_foods", "Citrus Foods");

        //configs
        add(BA + ".configuration.title", "Bon Appétit");
        add(BA + ".configuration.section.bonappetit.common.toml", "Bon Appétit Config");
        add(BA + ".configuration.section.bonappetit.common.toml.title", "Bon Appétit Config");

        add(BA + ".configuration.client", "Client");
        add(BA + ".configuration.hunger", "Hunger");
        add(BA + ".configuration.gameplay", "Gameplay");
        add(BA + ".configuration.cherry", "Cherry");
        add(BA + ".configuration.dragon_fruit", "Dragon Fruit");
        add(BA + ".configuration.grapefruit", "Grapefruit");
        add(BA + ".configuration.orange", "Orange");
        add(BA + ".configuration.pomegranate", "Pomegranate");
        add(BA + ".configuration.onion", "Onion");
        add(BA + ".configuration.tweaks", "Tweaks");
        add(BA + ".configuration.cakes", "Cakes");
        add(BA + ".configuration.tooltips", "Tooltips");
        add(BA + ".configuration.miscellaneous", "Miscellaneous");
        add(BA + ".configuration.food_statistics_tooltips", "Food Statistics Tooltips");
        add(BA + ".configuration.effect_tooltips", "Effect Tooltips");

        BAItems.ITEMS.getEntries().forEach(item -> {
            if (item.getId() == null) return;

            String path = item.getId().getPath();
            String name = ITEM_OVERRIDES.getOrDefault(path, toTitleCase(path));
            add("item." + BA + "." + path, name);
        });

        BABlocks.BLOCKS.getEntries().forEach(block -> {
            if (block.getId() == null) return;

            String path = block.getId().getPath();
            String name = BLOCK_OVERRIDES.getOrDefault(path, toTitleCase(path));
            add("block." + BA + "." + path, name);
        });

        BAEntities.ENTITIES.getEntries().forEach(entity -> {
            if (entity.getId() == null) return;

            String path = entity.getId().getPath();
            add("entity." + BA + "." + path, toTitleCase(path));
        });

        BAEffects.EFFECTS.getEntries().forEach(effect -> {
            if (effect.getId() == null) return;

            String path = effect.getId().getPath();
            add("effect." + BA + "." + path, toTitleCase(path));
        });

        addConfigLangEntries(BAConfig.SPEC.getValues());
    }

    private static String toTitleCase(String id) {
        return Arrays.stream(id.split("_"))
                .map(s -> s.substring(0, 1).toUpperCase() + s.substring(1))
                .collect(Collectors.joining(" "));
    }

    private void addConfigLangEntries(UnmodifiableConfig config) {
        config.valueMap().forEach((key, value) -> {
            if (value instanceof UnmodifiableConfig nested) {
                addConfigLangEntries(nested);
            } else {
                add(BA + ".configuration." + key, toTitleCase(key));
            }
        });
    }
}
