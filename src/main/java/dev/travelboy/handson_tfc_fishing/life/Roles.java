package dev.travelboy.handson_tfc_fishing.life;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.WaterAnimal;

/**
 * What a living fish is: its kind and its roles (schooling, hunting, feeding at the bottom), read once from the tags as it comes to
 * life. A fish's entity type gives them through the entity tags.
 */
final class Roles {
    private Roles() {
    }

    /** Fills in the kind and roles of {@code fish}. */
    static void read(WaterAnimal fish, FishMind mind) {
        EntityType<?> type = fish.getType();
        mind.kind = type;
        mind.schools = type.is(FishMind.SCHOOLS);
        mind.predator = type.is(FishMind.PREDATORS);
        mind.bottomFeeder = type.is(FishMind.BOTTOM_FEEDERS);
        mind.size = fish.getBbWidth();
    }
}
