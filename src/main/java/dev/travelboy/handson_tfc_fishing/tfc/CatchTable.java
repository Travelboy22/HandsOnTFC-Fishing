package dev.travelboy.handson_tfc_fishing.tfc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;

/**
 * Loads every {@code data/<any namespace>/tfc_catch/*.json} ({@link CatchEntry}) into one list. A data pack replaces or empties
 * a file like any data file; to take a default fish out, override its file with {@code {"weight": 0}}. Server side only: what
 * bites is always worked out on the server.
 */
public final class CatchTable extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    private static volatile List<Map.Entry<ResourceLocation, CatchEntry>> entries = List.of();

    private CatchTable() {
        super(GSON, "tfc_catch");
    }

    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new CatchTable());
    }

    /** Every loaded entry with a weight above 0, by file id. */
    public static List<Map.Entry<ResourceLocation, CatchEntry>> entries() {
        return entries;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        List<Map.Entry<ResourceLocation, CatchEntry>> loaded = new ArrayList<>();
        files.forEach((id, json) -> CatchEntry.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> HandsOnFishing.LOGGER.error("Bad catch entry {}: {}", id, error))
                .filter(entry -> entry.weight() > 0)
                .ifPresent(entry -> loaded.add(Map.entry(id, entry))));
        entries = List.copyOf(loaded);
        HandsOnFishing.LOGGER.info("Loaded {} TFC catch table entries", loaded.size());
    }
}
