package dev.travelboy.handson_tfc_fishing.forge;

import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;

import dev.travelboy.handson_tfc_fishing.Config;
import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.angler.AnglerCommand;
import dev.travelboy.handson_tfc_fishing.angler.AnglerNetwork;
import dev.travelboy.handson_tfc_fishing.angler.FirstSteps;
import dev.travelboy.handson_tfc_fishing.angler.FishGuide;
import dev.travelboy.handson_tfc_fishing.angler.FishTraits;
import dev.travelboy.handson_tfc_fishing.angler.Hints;
import dev.travelboy.handson_tfc_fishing.angler.Release;
import dev.travelboy.handson_tfc_fishing.client.FishingClient;
import dev.travelboy.handson_tfc_fishing.life.Feed;
import dev.travelboy.handson_tfc_fishing.life.FishLife;
import dev.travelboy.handson_tfc_fishing.life.LifeCommand;
import dev.travelboy.handson_tfc_fishing.loot.RetiredRodsLoot;
import dev.travelboy.handson_tfc_fishing.registry.FishingComponents;
import dev.travelboy.handson_tfc_fishing.registry.FishingEntities;
import dev.travelboy.handson_tfc_fishing.registry.FishingItems;
import dev.travelboy.handson_tfc_fishing.registry.FishingParticles;
import dev.travelboy.handson_tfc_fishing.registry.FishingRecipes;
import dev.travelboy.handson_tfc_fishing.registry.FishingSounds;
import dev.travelboy.handson_tfc_fishing.rod.RetiredRods;
import dev.travelboy.handson_tfc_fishing.rod.RodItem;
import dev.travelboy.handson_tfc_fishing.station.JournalStation;
import dev.travelboy.handson_tfc_fishing.station.RodStation;
import dev.travelboy.handson_tfc_fishing.tackle.AnglerLink;
import dev.travelboy.handson_tfc_fishing.tackle.FishByHand;
import dev.travelboy.handson_tfc_fishing.tackle.LeavingFish;
import dev.travelboy.handson_tfc_fishing.tackle.LiveFish;
import dev.travelboy.handson_tfc_fishing.tackle.TackleNetwork;

/** NeoForge entry point. */
@Mod(HandsOnFishing.MOD_ID)
public final class HandsOnFishingForge {
    public HandsOnFishingForge(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        HandsOnFishing.init(ModList.get()::isLoaded, FMLPaths.CONFIGDIR.get());
        FishingEntities.ENTITY_TYPES.register(modBus);
        FishingComponents.register(modBus);
        dev.travelboy.handson_tfc_fishing.basket.TackleBaskets.register(modBus);
        FishingItems.register(modBus);
        dev.travelboy.handson_tfc_fishing.basket.TackleBasketMenu.register(modBus);
        FishingSounds.register(modBus);
        FishingParticles.register(modBus);
        FishingRecipes.register(modBus);
        Config.register(container);
        NeoForge.EVENT_BUS.addListener(LiveFish::onJoin);
        NeoForge.EVENT_BUS.addListener(LiveFish::onDespawn);
        RetiredRodsLoot.register(modBus);
        modBus.addListener(RetiredRods::hideFromTabs);
        NeoForge.EVENT_BUS.addListener(RetiredRods::onPlayerTick);
        modBus.addListener(dev.travelboy.handson_tfc_fishing.gametest.ServerTests::register);
        RodStation.register();
        JournalStation.register();
        AnglerNetwork.register(modBus);
        TackleNetwork.register(modBus);
        NeoForge.EVENT_BUS.addListener(AnglerNetwork::onLogin);
        NeoForge.EVENT_BUS.addListener(AnglerNetwork::onRespawn);
        NeoForge.EVENT_BUS.addListener(AnglerNetwork::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(FishTraits::onAddReloadListener);
        NeoForge.EVENT_BUS.addListener(dev.travelboy.handson_tfc_fishing.tfc.CatchTable::onAddReloadListener);
        NeoForge.EVENT_BUS.addListener(FishGuide::onTagsUpdated);
        NeoForge.EVENT_BUS.addListener(AnglerCommand::onRegister);
        NeoForge.EVENT_BUS.addListener(Release::onUse);
        NeoForge.EVENT_BUS.addListener(RodItem::onUse);
        NeoForge.EVENT_BUS.addListener(Hints::onTick);
        NeoForge.EVENT_BUS.addListener(FirstSteps::onAdvancement);
        NeoForge.EVENT_BUS.addListener(FishByHand::onAttack);
        NeoForge.EVENT_BUS.addListener(FishByHand::onDrops);
        NeoForge.EVENT_BUS.addListener(FishByHand::onJoin);
        NeoForge.EVENT_BUS.addListener(LeavingFish::onTick);
        // Nothing of a stopped server or an unloaded level is kept: a world left in singleplayer would stay in memory.
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            AnglerLink.clearServer();
            LeavingFish.clear();
        });
        NeoForge.EVENT_BUS.addListener((LevelEvent.Unload event) -> {
            if (event.getLevel() instanceof Level level) {
                AnglerLink.forgetLevel(level);
            }
        });
        NeoForge.EVENT_BUS.addListener(FishLife::onJoin);
        NeoForge.EVENT_BUS.addListener(Feed::onJoin);
        NeoForge.EVENT_BUS.addListener(FishLife::onLeave);
        NeoForge.EVENT_BUS.addListener(FishLife::onLevelTick);
        NeoForge.EVENT_BUS.addListener(LifeCommand::onRegister);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            FishingClient.init(modBus);
        }
    }
}
