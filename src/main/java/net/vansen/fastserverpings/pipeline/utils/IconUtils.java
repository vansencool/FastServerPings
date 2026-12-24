package net.vansen.fastserverpings.pipeline.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for applying server icons.
 */
public class IconUtils {
    public static final Object SERVERS_FILE_LOCK = new Object();

    private static final long SAVE_DELAY_MS = 2000;

    // Icons waiting to be saved, by server ip.
    private static final Map<String, byte[]> PENDING = new HashMap<>();

    /**
     * Applies the favicon to the given server entry.
     *
     * @param entry   the server entry
     * @param favicon the favicon sent by the server, or null if it didn't send one
     * @param saver   vanilla's callback, saves the server list
     */
    public static void apply(@NotNull ServerData entry, @Nullable ServerStatus.Favicon favicon, @NotNull Runnable saver) {
        if (favicon == null || Arrays.equals(favicon.iconBytes(), entry.getIconBytes())) return;

        entry.setIconBytes(ServerData.validateIcon(favicon.iconBytes()));
        saver.run();
    }

    /**
     * Queues the entry's icon to be saved.
     *
     * @param entry the server entry
     */
    public static void queueSave(@NotNull ServerData entry) {
        if (PENDING.isEmpty()) {
            CompletableFuture.delayedExecutor(SAVE_DELAY_MS, TimeUnit.MILLISECONDS, Minecraft.getInstance()).execute(IconUtils::savePending);
        }
        PENDING.put(entry.ip, entry.getIconBytes());
    }

    private static void savePending() {
        Map<String, byte[]> icons = new HashMap<>(PENDING);
        PENDING.clear();
        Util.ioPool().execute(() -> saveIcons(icons));
    }

    private static void saveIcons(@NotNull Map<String, byte[]> icons) {
        synchronized (SERVERS_FILE_LOCK) {
            ServerList servers = new ServerList(Minecraft.getInstance());
            servers.load();

            boolean changed = false;
            for (int i = 0; i < servers.size(); i++) {
                ServerData server = servers.get(i);
                if (!icons.containsKey(server.ip)) continue;

                byte[] icon = icons.get(server.ip);
                if (Arrays.equals(icon, server.getIconBytes())) continue;

                server.setIconBytes(icon);
                changed = true;
            }

            if (changed) servers.save();
        }
    }
}
