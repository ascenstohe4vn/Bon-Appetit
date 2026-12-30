package net.ashstarcrash.bonappetit;

import net.ashstarcrash.bonappetit.client.render.DryingRackRenderer;
import net.ashstarcrash.bonappetit.client.render.NuzlockeEffectClientExtensions;
import net.ashstarcrash.bonappetit.core.common.data.recipe.RecipeCategories;
import net.ashstarcrash.bonappetit.core.content.blockentity.CookingPotScreen;
import net.ashstarcrash.bonappetit.core.content.entity.*;
import net.ashstarcrash.bonappetit.core.registry.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = BonAppetit.ID, dist = Dist.CLIENT) @EventBusSubscriber(modid = BonAppetit.ID, value = Dist.CLIENT)
public class BonAppetitClient {
    public BonAppetitClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerMobEffect(new NuzlockeEffectClientExtensions(), BAEffects.NUZLOCKE.get());
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BABlockEntities.DRYING_RACK.get(), DryingRackRenderer::new);
        event.registerEntityRenderer(BAEntities.PITCHFORK.get(), ThrownPitchforkRenderer::new);
        event.registerEntityRenderer(BAEntities.ORANGE_PEEL.get(), OrangePeelRenderer::new);
        event.registerEntityRenderer(BAEntities.DRAGON_SHARD.get(), DragonShardRenderer::new);
        event.registerEntityRenderer(BAEntities.POMEGRANATE_SEED.get(), PomegranateSeedRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BAModelLayers.PITCHFORK, PitchforkModel::createLayer);
        event.registerLayerDefinition(BAModelLayers.ORANGE_PEEL, OrangePeelModel::createBodyLayer);
        event.registerLayerDefinition(BAModelLayers.DRAGON_SHARD, DragonShardModel::createBodyLayer);
        event.registerLayerDefinition(BAModelLayers.POMEGRANATE_SEED, PomegranateSeedModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(BAMenuTypes.COOKING_POT.get(), CookingPotScreen::new);
    }

    @SubscribeEvent
    public static void registerRecipeBookCategories(RegisterRecipeBookCategoriesEvent event) {
        RecipeCategories.init(event);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        BonAppetit.LOGGER.info("Bon Appetit successfully ran clientside");
    }
}