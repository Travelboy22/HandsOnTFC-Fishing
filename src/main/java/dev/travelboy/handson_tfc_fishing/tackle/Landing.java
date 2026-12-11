package dev.travelboy.handson_tfc_fishing.tackle;

import dev.travelboy.handson_tfc_fishing.Config;
import dev.travelboy.handson_tfc_fishing.api.HandsOnTfcFishingEvents;
import dev.travelboy.handson_tfc_fishing.tfc.TfcCatch;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

import dev.travelboy.handson_tfc_fishing.registry.FishingSounds;
import dev.travelboy.handson_tfc_fishing.rod.CastGuard;
import dev.travelboy.handson_tfc_fishing.rod.HookKind;
import dev.travelboy.handson_tfc_fishing.rod.RodData;
import dev.travelboy.handson_tfc_fishing.rod.RodItem;
import dev.travelboy.handson_tfc_fishing.rod.RodTackle;
import dev.travelboy.handson_tfc_fishing.station.RodSlots;

import java.util.ArrayList;
import java.util.List;

/**
 * The catch, off the hook, into the angler's hands: what a fishing rod's retrieve gives, done here because our tackle is no hook.
 * The items go straight into the inventory (no thrown item flies across): TFC raw fish, fresh, as many as the fish's weight gives
 * ({@code pounds_per_item}), after {@code FishLandedEvent} listeners have had their say; the experience, the
 * fish-caught statistic and the fishing advancements as vanilla gives them (the trigger is fired with a stand-in hook, so
 * datapacks' advancements on fishing work too); a double hook rolls a second catch; the bait is used up; the angler's journal
 * and progress take the fish; a trophy chimes. No fished event is sent: other mods' fishing never sees ours.
 */
public final class Landing {
    private Landing() {
    }

    static void land(TackleEntity tackle, Player angler) {
        Level level = tackle.level();
        RandomSource random = tackle.randomSource();
        CastGuard.block(angler);
        level.broadcastEntityEvent(tackle, TackleEntity.GUARD_EVENT);
        ItemStack rod = AnglerLink.rodInHand(angler);
        if (rod.isEmpty()) {
            // Put away while the catch hung: it is theirs all the same.
            rod = tackle.onLine.landedWith;
        }
        List<ItemStack> caught = new ArrayList<>(tackle.onLine.hooked == null ? List.of() : tackle.onLine.hooked);
        if (!caught.isEmpty()) {
            ItemStack first = caught.get(0);
            if (tackle.onLine.weighed) {
                CatchWeights.landed(angler, first, new CatchWeights.Weighed(tackle.onLine.weight, tackle.onLine.share,
                        tackle.onLine.share > 1.0D, power(tackle), tackle.onLine.again));
            }
            // TFC food: one raw fish per pounds_per_item of the fish's weight, fresh from today.
            double weight = tackle.onLine.weighed ? tackle.onLine.weight : 0.0D;
            caught.set(0, first.copyWithCount(itemsFor(weight)));
            HookKind hook = CatchRoll.hook(rod);
            if (hook.doubleCatch() > 0.0D && random.nextDouble() <= hook.doubleCatch()) {
                // A double hook: a second catch comes up with the first.
                List<ItemStack> second = CatchRoll.rollSecond(tackle);
                if (!second.isEmpty()) {
                    caught.addAll(second);
                    level.playSound(null, angler.getX(), angler.getY(), angler.getZ(), SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.NEUTRAL,
                            0.25F, 1.0F + (random.nextFloat() - random.nextFloat()) * 0.4F);
                }
            }
            TfcCatch.freshen(caught);
            caught = HandsOnTfcFishingEvents.landed(angler, caught, weight);
            if (angler instanceof ServerPlayer player) {
                CriteriaTriggers.FISHING_ROD_HOOKED.trigger(player, rod, CatchRoll.probe(tackle), caught);
            }
            give(angler, caught, random);
            useBait(angler, rod, random);
        }
        int power = power(tackle);
        if (power > 0) {
            // The fight's own experience, on top of the catch's.
            level.addFreshEntity(new ExperienceOrb(level, angler.getX(), angler.getY() + 0.5D, angler.getZ() + 0.5D, power));
        }
        if (tackle.onLine.weighed && tackle.onLine.share >= Catch.TROPHY_SHARE) {
            level.playSound(null, angler.getX(), angler.getEyeY(), angler.getZ(), FishingSounds.TROPHY.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        if (!tackle.isRemoved()) {
            tackle.discard();
        }
    }

    /** How many raw fish a fish of this weight gives: one per {@code pounds_per_item}, at least one, at most the config's cap. */
    public static int itemsFor(double weight) {
        if (weight <= 0.0D) {
            return 1;
        }
        return Math.clamp((int) Math.floor(weight / Config.poundsPerItem()), 1, Config.maxItemsPerFish());
    }

    private static int power(TackleEntity tackle) {
        if (tackle.onLine.fight != null) {
            return tackle.onLine.fight.power();
        }
        List<ItemStack> hooked = tackle.onLine.hooked;
        return hooked == null || hooked.isEmpty() ? 0 : CatchRoll.power(hooked.get(0).getItem(), tackle.onLine.weight);
    }

    /** Into the inventory (at the feet when it is full), each with vanilla's experience and the fish-caught statistic. */
    private static void give(Player angler, List<ItemStack> caught, RandomSource random) {
        Level level = angler.level();
        for (ItemStack stack : caught) {
            ItemStack item = stack.copy();
            if (item.is(dev.travelboy.handson_tfc_fishing.tfc.WaterType.FISHES)) {
                angler.awardStat(Stats.FISH_CAUGHT, 1);
            }
            if (!angler.getInventory().add(item)) {
                angler.drop(item, false);
            }
            level.addFreshEntity(new ExperienceOrb(level, angler.getX(), angler.getY() + 0.5D, angler.getZ() + 0.5D, random.nextInt(6) + 1));
        }
        level.playSound(null, angler.getX(), angler.getY(), angler.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                (random.nextFloat() - random.nextFloat()) * 1.4F + 2.0F);
    }

    /**
     * A bait is spent on a catch (or taken by a fish that got away): a bait that wears takes a point of wear, the rest one of the
     * stack.
     */
    static void useBait(Player angler, ItemStack rod, RandomSource random) {
        if (angler.getAbilities().instabuild || !(rod.getItem() instanceof RodItem) || RodData.hasLure(rod)) {
            // A spoon takes the fish, not the bait: the bait waits unused on its hook.
            return;
        }
        ItemStackHandler slots = RodTackle.slots(rod);
        ItemStack bait = slots.getStackInSlot(RodSlots.BAIT);
        if (bait.isEmpty()) {
            return;
        }
        if (bait.isDamageableItem()) {
            bait.setDamageValue(bait.getDamageValue() + 1);
            if (bait.getDamageValue() >= bait.getMaxDamage()) {
                bait.setDamageValue(0);
                bait.shrink(1);
            }
        } else {
            bait.shrink(1);
        }
        slots.setStackInSlot(RodSlots.BAIT, bait);
    }
}
