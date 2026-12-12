package dev.travelboy.handson_tfc_fishing.client.station;

import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * The rod scene's inventory strip keeps a free slot to put a part down in, but its slots are a faint dark square that vanishes
 * against dark ground. A light rim marks every free slot the strip shows, so a part taken off the rod has a place to go.
 */
public final class EmptySlotRim {
    private static final int RIM = 0xB0E9DDB8;
    private static final int FILL = 0x30E9DDB8;
    /** Off-screen marker {@link FocusScreen#slotCenter} gives for a slot the strip does not show. */
    private static final int HIDDEN = -10000;

    private EmptySlotRim() {
    }

    public static void onRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof FocusScreen) || event.getScreen() != RodBehavior.screen()) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Inventory inventory = player.getInventory();
        GuiGraphics graphics = event.getGuiGraphics();
        for (int slot = 0; slot < 36; slot++) {
            if (!inventory.getItem(slot).isEmpty()) {
                continue;
            }
            int[] center;
            try {
                center = FocusScreen.slotCenter(slot);
            } catch (RuntimeException | LinkageError e) {
                return;
            }
            if (center == null || center[0] == HIDDEN) {
                continue;
            }
            int x0 = center[0] - 9;
            int y0 = center[1] - 9;
            int x1 = center[0] + 9;
            int y1 = center[1] + 9;
            graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, FILL);
            graphics.fill(x0 + 1, y0, x1 - 1, y0 + 1, RIM);
            graphics.fill(x0 + 1, y1 - 1, x1 - 1, y1, RIM);
            graphics.fill(x0, y0 + 1, x0 + 1, y1 - 1, RIM);
            graphics.fill(x1 - 1, y0 + 1, x1, y1 - 1, RIM);
        }
    }
}
