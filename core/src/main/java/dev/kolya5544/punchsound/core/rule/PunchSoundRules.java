package dev.kolya5544.punchsound.core.rule;

import dev.kolya5544.punchsound.core.PunchSoundConfiguration;
import dev.kolya5544.punchsound.core.config.PlayerRuleEntry;
import dev.kolya5544.punchsound.core.config.ServerRuleEntry;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.labymod.api.Laby;
import net.labymod.api.client.entity.player.Player;
import net.labymod.api.client.network.server.ServerAddress;
import net.labymod.api.client.network.server.ServerData;
import net.labymod.api.labyconnect.LabyConnect;
import net.labymod.api.labyconnect.LabyConnectSession;
import org.jetbrains.annotations.Nullable;

public final class PunchSoundRules {

  private PunchSoundRules() {
  }

  public static boolean isCurrentServerAllowed(PunchSoundConfiguration config) {
    ServerAddress current = currentServerAddress();
    if (current == null) {
      return true;
    }

    if (matchesServer(config.serverBlacklist(), current)) {
      return false;
    }

    return config.serverWhitelist().isEmpty()
        || matchesServer(config.serverWhitelist(), current);
  }

  public static boolean isPlayerAllowed(PunchSoundConfiguration config, Player player) {
    if (matchesPlayer(config.playerBlacklist(), player)) {
      return false;
    }

    if (config.friendsOnly().get() && !isLabyModFriend(player.getUniqueId())) {
      return false;
    }

    return config.playerWhitelist().isEmpty()
        || matchesPlayer(config.playerWhitelist(), player);
  }

  public static @Nullable ServerAddress currentServerAddress() {
    ServerData serverData = Laby.labyAPI().serverController().getCurrentServerData();
    return serverData == null ? null : serverData.address();
  }

  public static String normalizeServerEntry(String value) {
    ServerAddress address = ServerAddress.parse(value.trim().toLowerCase(Locale.ROOT));
    return address == null ? value.trim().toLowerCase(Locale.ROOT) : address.toString();
  }

  public static String normalizePlayerEntry(String value) {
    return value.trim();
  }

  public static void addServer(List<ServerRuleEntry> entries, String address) {
    String normalized = normalizeServerEntry(address);
    if (!normalized.isBlank() && !containsServerEntry(entries, normalized)) {
      entries.add(new ServerRuleEntry(normalized));
    }
  }

  public static boolean removeServer(List<ServerRuleEntry> entries, String address) {
    String normalized = normalizeServerEntry(address);
    boolean removed = false;
    Iterator<ServerRuleEntry> iterator = entries.iterator();
    while (iterator.hasNext()) {
      if (normalizeServerEntry(iterator.next().address().get()).equals(normalized)) {
        iterator.remove();
        removed = true;
      }
    }
    return removed;
  }

  public static void addPlayer(List<PlayerRuleEntry> entries, String player) {
    String normalized = normalizePlayerEntry(player);
    if (!normalized.isBlank() && !containsPlayerEntry(entries, normalized)) {
      entries.add(new PlayerRuleEntry(normalized));
    }
  }

  public static boolean removePlayer(List<PlayerRuleEntry> entries, String player) {
    String normalized = normalizePlayerEntry(player);
    boolean removed = false;
    Iterator<PlayerRuleEntry> iterator = entries.iterator();
    while (iterator.hasNext()) {
      if (iterator.next().player().get().equalsIgnoreCase(normalized)) {
        iterator.remove();
        removed = true;
      }
    }
    return removed;
  }

  private static boolean matchesServer(List<ServerRuleEntry> entries, ServerAddress current) {
    for (ServerRuleEntry entry : entries) {
      if (matchesServer(entry.address().get(), current)) {
        return true;
      }
    }
    return false;
  }

  private static boolean matchesServer(String rawEntry, ServerAddress current) {
    String entry = rawEntry.trim().toLowerCase(Locale.ROOT);
    if (entry.isBlank()) {
      return false;
    }

    ServerAddress address = ServerAddress.parse(entry);
    if (address == null) {
      return false;
    }

    boolean entryHasPort = entry.contains(":");
    if (entryHasPort) {
      return address.matches(current);
    }

    return address.getHost().equalsIgnoreCase(current.getHost());
  }

  private static boolean matchesPlayer(List<PlayerRuleEntry> entries, Player player) {
    for (PlayerRuleEntry entry : entries) {
      String value = entry.player().get().trim();
      if (value.equalsIgnoreCase(player.getName())) {
        return true;
      }

      try {
        if (UUID.fromString(value).equals(player.getUniqueId())) {
          return true;
        }
      } catch (IllegalArgumentException ignored) {
      }
    }
    return false;
  }

  private static boolean isLabyModFriend(UUID uniqueId) {
    LabyConnect labyConnect = Laby.labyAPI().labyConnect();
    if (labyConnect == null || !labyConnect.isAuthenticated()) {
      return false;
    }

    LabyConnectSession session = labyConnect.getSession();
    return session != null && session.getFriend(uniqueId) != null;
  }

  private static boolean containsServerEntry(List<ServerRuleEntry> entries, String address) {
    String normalized = normalizeServerEntry(address);
    for (ServerRuleEntry entry : entries) {
      if (normalizeServerEntry(entry.address().get()).equals(normalized)) {
        return true;
      }
    }
    return false;
  }

  private static boolean containsPlayerEntry(List<PlayerRuleEntry> entries, String player) {
    for (PlayerRuleEntry entry : entries) {
      if (entry.player().get().equalsIgnoreCase(player)) {
        return true;
      }
    }
    return false;
  }
}
