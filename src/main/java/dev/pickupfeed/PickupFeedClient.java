package dev.pickupfeed;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public final class PickupFeedClient implements ClientModInitializer {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("pickupfeed", "feed");
    private static final int LINE_HEIGHT = 10;
    private static final long FADE_MS = 400;

    private static final class Entry {
        final Item item;
        int count;
        long time;
        String text;

        Entry(Item item) {
            this.item = item;
        }
    }

    private final ArrayList<Entry> entries = new ArrayList<>();
    private final Map<Item, String> names = new HashMap<>();
    private Map<Item, Integer> prev = new HashMap<>();
    private Map<Item, Integer> cur = new HashMap<>();
    private LocalPlayer lastPlayer;
    private int tick;

    @Override
    public void onInitializeClient() {
        FeedConfig.init();
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudElementRegistry.addLast(HUD_ID, this::render);
    }

    private void onTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            lastPlayer = null;
            entries.clear();
            prev.clear();
            return;
        }

        if ((++tick & 3) != 0) return;
        if ((tick & 63) == 0) FeedConfig.reloadIfChanged();

        cur.clear();
        Inventory inv = player.getInventory();
        int size = inv.getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty()) cur.merge(s.getItem(), s.getCount(), Integer::sum);
        }

        if (player != lastPlayer) {
            lastPlayer = player;
        } else {
            long now = System.currentTimeMillis();
            for (Map.Entry<Item, Integer> e : cur.entrySet()) {
                int diff = e.getValue() - prev.getOrDefault(e.getKey(), 0);
                if (diff > 0) push(e.getKey(), diff, now);
            }
        }

        Map<Item, Integer> tmp = prev;
        prev = cur;
        cur = tmp;
    }

    private void push(Item item, int amount, long now) {
        Entry found = null;
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).item == item) {
                found = entries.remove(i);
                break;
            }
        }
        if (found == null) found = new Entry(item);
        found.count += amount;
        found.time = now;
        String name = names.computeIfAbsent(item, it -> it.getDefaultInstance().getHoverName().getString());
        found.text = "+" + found.count + " " + name;
        entries.add(found);
    }

    private void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (entries.isEmpty()) return;

        long now = System.currentTimeMillis();
        long life = (long) (FeedConfig.seconds * 1000f);
        entries.removeIf(e -> now - e.time > life);
        int n = Math.min(entries.size(), FeedConfig.maxLines);
        if (n == 0) return;

        Font font = Minecraft.getInstance().font;
        boolean right = FeedConfig.right;
        boolean bottom = FeedConfig.bottom;
        float ax = right ? g.guiWidth() - FeedConfig.margin : FeedConfig.margin;
        float ay = bottom ? g.guiHeight() - FeedConfig.margin : FeedConfig.margin;

        g.pose().pushMatrix();
        g.pose().translate(ax, ay);
        g.pose().scale(FeedConfig.scale, FeedConfig.scale);

        for (int i = 0; i < n; i++) {
            Entry e = entries.get(entries.size() - 1 - i);
            long remaining = life - (now - e.time);
            int alpha = remaining >= FADE_MS ? 255 : (int) Math.max(8, remaining * 255 / FADE_MS);
            int x = right ? -font.width(e.text) : 0;
            int y = bottom ? -(i + 1) * LINE_HEIGHT : i * LINE_HEIGHT;
            g.text(font, e.text, x, y, (alpha << 24) | 0xFFFFFF, true);
        }

        g.pose().popMatrix();
    }
}
