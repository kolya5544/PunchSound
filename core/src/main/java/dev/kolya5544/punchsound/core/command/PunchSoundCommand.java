package dev.kolya5544.punchsound.core.command;

import dev.kolya5544.punchsound.core.PunchSoundAddon;
import dev.kolya5544.punchsound.core.PunchSoundConfiguration;
import dev.kolya5544.punchsound.core.config.PlayerRuleEntry;
import dev.kolya5544.punchsound.core.config.ServerRuleEntry;
import dev.kolya5544.punchsound.core.rule.PunchSoundRules;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.labymod.api.client.chat.command.Command;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.network.server.ServerAddress;
import net.labymod.api.configuration.exception.ConfigurationSaveException;

public class PunchSoundCommand extends Command {

  private final PunchSoundAddon addon;

  public PunchSoundCommand(PunchSoundAddon addon) {
    super("punchsound", "psound");
    this.addon = addon;
    this.messagePrefix(Component.text("[Punch Sound]", NamedTextColor.AQUA));
  }

  @Override
  public boolean execute(String prefix, String[] arguments) {
    if (arguments.length < 1) {
      this.displayHelp();
      return true;
    }

    String section = arguments[0].toLowerCase();
    if (section.equals("server")) {
      this.handleServer(Arrays.copyOfRange(arguments, 1, arguments.length));
      return true;
    }

    if (section.equals("player")) {
      this.handlePlayer(Arrays.copyOfRange(arguments, 1, arguments.length));
      return true;
    }

    if (section.equals("friends")) {
      this.handleFriends(Arrays.copyOfRange(arguments, 1, arguments.length));
      return true;
    }

    this.displayHelp();
    return true;
  }

  @Override
  public List<String> complete(String[] arguments) {
    if (arguments.length == 1) {
      return List.of("punchsound", "psound");
    }

    if (arguments.length == 2) {
      return List.of("server", "player", "friends");
    }

    if (arguments.length == 3 && arguments[1].equalsIgnoreCase("server")) {
      return List.of("whitelist", "blacklist");
    }

    if (arguments.length == 3 && arguments[1].equalsIgnoreCase("player")) {
      return List.of("whitelist", "blacklist");
    }

    if (arguments.length == 4) {
      return List.of("add", "addcurrent", "remove", "list", "clear");
    }

    return Collections.emptyList();
  }

  private void handleServer(String[] arguments) {
    if (arguments.length < 2) {
      this.displayServerHelp();
      return;
    }

    List<ServerRuleEntry> list = this.serverList(arguments[0]);
    if (list == null) {
      this.displayServerHelp();
      return;
    }

    String action = arguments[1].toLowerCase();
    if (action.equals("list")) {
      this.displayServerList(arguments[0], list);
      return;
    }

    if (action.equals("clear")) {
      list.clear();
      this.saveAndDisplay("Cleared server " + arguments[0] + ".");
      return;
    }

    if (action.equals("addcurrent")) {
      ServerAddress current = PunchSoundRules.currentServerAddress();
      if (current == null) {
        this.displayMessage(Component.text("No current multiplayer server found.", NamedTextColor.RED));
        return;
      }

      PunchSoundRules.addServer(list, current.toString());
      this.saveAndDisplay("Added current server to server " + arguments[0] + ": " + current);
      return;
    }

    if (arguments.length < 3) {
      this.displayServerHelp();
      return;
    }

    String address = arguments[2];
    if (action.equals("add")) {
      PunchSoundRules.addServer(list, address);
      this.saveAndDisplay("Added server to " + arguments[0] + ": "
          + PunchSoundRules.normalizeServerEntry(address));
      return;
    }

    if (action.equals("remove") || action.equals("delete")) {
      boolean removed = PunchSoundRules.removeServer(list, address);
      this.saveAndDisplay((removed ? "Removed" : "Did not find") + " server in "
          + arguments[0] + ": " + PunchSoundRules.normalizeServerEntry(address));
      return;
    }

    this.displayServerHelp();
  }

  private void handlePlayer(String[] arguments) {
    if (arguments.length < 2) {
      this.displayPlayerHelp();
      return;
    }

    List<PlayerRuleEntry> list = this.playerList(arguments[0]);
    if (list == null) {
      this.displayPlayerHelp();
      return;
    }

    String action = arguments[1].toLowerCase();
    if (action.equals("list")) {
      this.displayPlayerList(arguments[0], list);
      return;
    }

    if (action.equals("clear")) {
      list.clear();
      this.saveAndDisplay("Cleared player " + arguments[0] + ".");
      return;
    }

    if (arguments.length < 3) {
      this.displayPlayerHelp();
      return;
    }

    String player = arguments[2];
    if (action.equals("add")) {
      PunchSoundRules.addPlayer(list, player);
      this.saveAndDisplay("Added player to " + arguments[0] + ": "
          + PunchSoundRules.normalizePlayerEntry(player));
      return;
    }

    if (action.equals("remove") || action.equals("delete")) {
      boolean removed = PunchSoundRules.removePlayer(list, player);
      this.saveAndDisplay((removed ? "Removed" : "Did not find") + " player in "
          + arguments[0] + ": " + PunchSoundRules.normalizePlayerEntry(player));
      return;
    }

    this.displayPlayerHelp();
  }

  private void handleFriends(String[] arguments) {
    if (arguments.length != 1) {
      this.displayMessage(Component.text("/punchsound friends <on|off>", NamedTextColor.GRAY));
      return;
    }

    String value = arguments[0].toLowerCase();
    if (value.equals("on") || value.equals("true")) {
      this.addon.configuration().friendsOnly().set(true);
      this.saveAndDisplay("Friends-only punches enabled.");
      return;
    }

    if (value.equals("off") || value.equals("false")) {
      this.addon.configuration().friendsOnly().set(false);
      this.saveAndDisplay("Friends-only punches disabled.");
      return;
    }

    this.displayMessage(Component.text("/punchsound friends <on|off>", NamedTextColor.GRAY));
  }

  private List<ServerRuleEntry> serverList(String name) {
    PunchSoundConfiguration config = this.addon.configuration();
    if (name.equalsIgnoreCase("whitelist")) {
      return config.serverWhitelist();
    }

    if (name.equalsIgnoreCase("blacklist")) {
      return config.serverBlacklist();
    }

    return null;
  }

  private List<PlayerRuleEntry> playerList(String name) {
    PunchSoundConfiguration config = this.addon.configuration();
    if (name.equalsIgnoreCase("whitelist")) {
      return config.playerWhitelist();
    }

    if (name.equalsIgnoreCase("blacklist")) {
      return config.playerBlacklist();
    }

    return null;
  }

  private void displayServerList(String name, List<ServerRuleEntry> list) {
    if (list.isEmpty()) {
      this.displayMessage(Component.text("Server " + name + " is empty.", NamedTextColor.GRAY));
      return;
    }

    this.displayMessage(Component.text("Server " + name + ": " + joinServers(list), NamedTextColor.GRAY));
  }

  private void displayPlayerList(String name, List<PlayerRuleEntry> list) {
    if (list.isEmpty()) {
      this.displayMessage(Component.text("Player " + name + " is empty.", NamedTextColor.GRAY));
      return;
    }

    this.displayMessage(Component.text("Player " + name + ": " + joinPlayers(list), NamedTextColor.GRAY));
  }

  private String joinServers(List<ServerRuleEntry> list) {
    List<String> values = new ArrayList<>();
    for (ServerRuleEntry entry : list) {
      values.add(entry.address().get());
    }
    return String.join(", ", values);
  }

  private String joinPlayers(List<PlayerRuleEntry> list) {
    List<String> values = new ArrayList<>();
    for (PlayerRuleEntry entry : list) {
      values.add(entry.player().get());
    }
    return String.join(", ", values);
  }

  private void saveAndDisplay(String message) {
    try {
      this.addon.saveConfiguration();
      this.displayMessage(Component.text(message, NamedTextColor.GREEN));
    } catch (ConfigurationSaveException exception) {
      this.displayMessage(Component.text("Changed, but failed to save configuration.", NamedTextColor.RED));
      this.addon.logger().warn("Failed to save Punch Sound configuration.", exception);
    }
  }

  private void displayHelp() {
    this.displayMessage(Component.text("/punchsound server <whitelist|blacklist> <add|addcurrent|remove|list|clear>", NamedTextColor.GRAY));
    this.displayMessage(Component.text("/punchsound player <whitelist|blacklist> <add|remove|list|clear>", NamedTextColor.GRAY));
    this.displayMessage(Component.text("/punchsound friends <on|off>", NamedTextColor.GRAY));
  }

  private void displayServerHelp() {
    this.displayMessage(Component.text("/punchsound server <whitelist|blacklist> add <address>", NamedTextColor.GRAY));
    this.displayMessage(Component.text("/punchsound server <whitelist|blacklist> addcurrent", NamedTextColor.GRAY));
    this.displayMessage(Component.text("/punchsound server <whitelist|blacklist> remove <address>", NamedTextColor.GRAY));
  }

  private void displayPlayerHelp() {
    this.displayMessage(Component.text("/punchsound player <whitelist|blacklist> add <name-or-uuid>", NamedTextColor.GRAY));
    this.displayMessage(Component.text("/punchsound player <whitelist|blacklist> remove <name-or-uuid>", NamedTextColor.GRAY));
  }
}
