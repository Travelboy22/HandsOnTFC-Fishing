package dev.travelboy.handson_tfc_fishing.life;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FollowFlockLeaderGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.Config;
import dev.travelboy.handson_tfc_fishing.tackle.AnglerLink;
import dev.travelboy.handson_tfc_fishing.tackle.SwimmerPanicGoal;
import dev.travelboy.handson_tfc_fishing.tackle.TackleEntity;
import dev.travelboy.handson_tfc_fishing.tackle.TackleState;
import dev.travelboy.handson_tfc_fishing.tackle.WaterSurface;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * Fish seen living in the water: schools that move and burst as one, loners keeping low, air gulps, bottom feeding, leaps and
 * hunts, more of it at dawn, dusk and before rain, and a few fish for lakes the game leaves empty. The water fish of the
 * {@code lively} tag get their goals as they come into the world, by the roles of their kind ({@link Roles}); big swimmers in it
 * (no {@link AbstractFish}) only hunt. Other mods' fish are left as they are.
 */
public final class FishLife {
    /** Vanilla's fish flight from players: how far it sees them, how fast it swims off, walking and running. */
    private static final float SHY = 8.0F;
    private static final double SHY_WALK = 1.6D;
    private static final double SHY_RUN = 1.4D;
    /** How near a swimmer or a landing float frightens fish, blocks, and for how long. */
    private static final double SWIMMER = 5.0D;
    private static final double SPLASH = 3.0D;
    private static final int FRIGHT = 18;
    private static final int SWIMMER_EVERY = 4;

    /** The state each tackle was in last tick: a float landing is the tick it leaves its flight. */
    private static final Map<TackleEntity, TackleState> TACKLES = new WeakHashMap<>();

    private FishLife() {
    }

    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof WaterAnimal animal) || !FishMind.lively(animal)
                || !Config.fishLife() || FishMind.has(animal)) {
            return;
        }
        live(animal);
    }

    private static void live(WaterAnimal animal) {
        FishMind mind = FishMind.of(animal);
        Roles.read(animal, mind);
        if (!(animal instanceof AbstractFish fish)) {
            bigSwimmer(animal, mind);
            return;
        }
        boolean schools = mind.schools;
        if (fish instanceof AbstractSchoolingFish schooling) {
            // Our schools instead of vanilla's: larger, each fish in its own place, bursting and gathering.
            if (schooling.isFollower()) {
                schooling.stopFollowing();
            }
            remove(fish, goal -> goal instanceof FollowFlockLeaderGoal);
        }
        if (!schools) {
            remove(fish, goal -> goal instanceof RandomSwimmingGoal);
            fish.goalSelector.addGoal(4, new LonerSwimGoal(fish));
        }
        // Vanilla's flight from every player in sight, made to spare a still or sneaking one.
        remove(fish, goal -> goal instanceof AvoidEntityGoal<?>);
        fish.goalSelector.addGoal(2, new AvoidEntityGoal<>(fish, Player.class, SHY, SHY_WALK, SHY_RUN, Calm::scares));
        SwimControl.put(fish);
        fish.goalSelector.addGoal(0, new Startle(fish));
        fish.goalSelector.addGoal(1, new LeapGoal(fish));
        fish.goalSelector.addGoal(2, new GulpGoal(fish));
        fish.goalSelector.addGoal(2, new FeedGoal(fish));
        if (mind.bottomFeeder) {
            fish.goalSelector.addGoal(2, new BottomFeedGoal(fish));
        }
        if (mind.predator) {
            fish.goalSelector.addGoal(2, new HuntGoal(fish));
        }
        if (schools) {
            fish.goalSelector.addGoal(3, new SchoolGoal(fish));
        }
        GoalGate.put(fish);
    }

    /**
     * A big swimmer (a lively water animal that is no {@link AbstractFish}): on its own smooth swimming, so it neither gulps, leaps
     * nor feeds; a predator of them hunts schools. Its hunt goes before
     * its own wandering (1), which would otherwise hold its way nearly all the time.
     */
    private static void bigSwimmer(WaterAnimal animal, FishMind mind) {
        if (mind.predator) {
            animal.goalSelector.addGoal(0, new HuntGoal(animal));
        }
        GoalGate.put(animal);
    }

    /** A fish gone from the world (unloaded, dead, caught) is forgotten and leaves its school. */
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof WaterAnimal fish) {
            FishMind.forget(fish);
        }
    }

    private static void remove(AbstractFish fish, Predicate<Goal> which) {
        List<Goal> goals = fish.goalSelector.getAvailableGoals().stream().map(WrappedGoal::getGoal).filter(which).toList();
        goals.forEach(fish.goalSelector::removeGoal);
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !Config.fishLife()) {
            return;
        }
        long now = level.getGameTime();
        for (ServerPlayer player : level.players()) {
            if (now % SWIMMER_EVERY == player.getId() % SWIMMER_EVERY && SwimmerPanicGoal.swimming(level, player)) {
                Startle.at(level, player.position(), SWIMMER, FRIGHT, null);
            }
            landing(level, AnglerLink.of(player));
            Calm.tick(level, player, now, FRIGHT);
        }
        LakeFish.tick(level);
        FishMind.applyTilts(level);
    }

    /** A float splashing down among fish frightens them: they burst away and gather again before one comes to the bait. */
    private static void landing(ServerLevel level, @Nullable TackleEntity tackle) {
        if (tackle == null) {
            return;
        }
        TackleState state = tackle.state();
        TackleState was = TACKLES.put(tackle, state);
        if (was == TackleState.FLIGHT && state != TackleState.FLIGHT
                && WaterSurface.open(level, tackle.getX(), tackle.getY(), tackle.getZ())) {
            Startle.at(level, tackle.position(), SPLASH, FRIGHT, null);
        }
    }
}
