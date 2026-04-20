package ax.nk.punchsound.core;

import ax.nk.punchsound.core.config.PlayerRuleEntry;
import ax.nk.punchsound.core.config.ServerRuleEntry;
import ax.nk.punchsound.core.config.SoundPreset;
import java.util.ArrayList;
import java.util.List;
import net.labymod.api.addon.AddonConfig;
import net.labymod.api.client.gui.screen.widget.widgets.input.dropdown.DropdownWidget.DropdownEntryTranslationPrefix;
import net.labymod.api.client.gui.screen.widget.widgets.input.dropdown.DropdownWidget.DropdownSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.TextFieldWidget.TextFieldSetting;
import net.labymod.api.configuration.loader.annotation.ConfigName;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingOrder;
import net.labymod.api.configuration.settings.annotation.SettingRequires;
import net.labymod.api.configuration.settings.annotation.SettingSection;

@ConfigName("settings")
public class PunchSoundConfiguration extends AddonConfig {

  @SwitchSetting
  @SettingSection(value = "basic", translation = "punchsound.settings.sections.basic")
  @SettingOrder(0)
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @SwitchSetting
  @SettingSection(value = "detection", translation = "punchsound.settings.sections.detection")
  @SettingOrder(1)
  private final ConfigProperty<Boolean> swingInference = new ConfigProperty<>(true);

  @SwitchSetting
  @SettingOrder(2)
  private final ConfigProperty<Boolean> frontOnly = new ConfigProperty<>(false);

  @SliderSetting(min = 2.5F, max = 6.0F, steps = 0.1F)
  @SettingOrder(3)
  private final ConfigProperty<Float> detectionRange = new ConfigProperty<>(3.5F);

  @SwitchSetting
  @SettingSection(value = "advanced", translation = "punchsound.settings.sections.advanced")
  @SettingOrder(4)
  private final ConfigProperty<Boolean> chatNotifications = new ConfigProperty<>(false);

  @SwitchSetting
  @SettingOrder(5)
  private final ConfigProperty<Boolean> onlyWhenUnfocused = new ConfigProperty<>(true);

  @SwitchSetting
  @SettingOrder(6)
  private final ConfigProperty<Boolean> registeredHits = new ConfigProperty<>(false);

  @SwitchSetting
  @SettingSection(value = "players", translation = "punchsound.settings.sections.players")
  @SettingOrder(7)
  private final ConfigProperty<Boolean> friendsOnly = new ConfigProperty<>(false);

  @SettingSection(value = "servers", translation = "punchsound.settings.sections.servers")
  @SettingOrder(8)
  private final List<ServerRuleEntry> serverWhitelist = new ArrayList<>();

  @SettingOrder(9)
  private final List<ServerRuleEntry> serverBlacklist = new ArrayList<>();

  @SettingOrder(10)
  private final List<PlayerRuleEntry> playerWhitelist = new ArrayList<>();

  @SettingOrder(11)
  private final List<PlayerRuleEntry> playerBlacklist = new ArrayList<>();

  @DropdownSetting
  @DropdownEntryTranslationPrefix("punchsound.settings.soundPreset.entries")
  @SettingSection(value = "sound", translation = "punchsound.settings.sections.sound")
  @SettingOrder(12)
  private final ConfigProperty<SoundPreset> soundPreset = ConfigProperty.createEnum(SoundPreset.PLAYER_HURT);

  @TextFieldSetting(maxLength = 96)
  @SettingRequires(value = "soundPreset", required = "CUSTOM")
  @SettingOrder(13)
  private final ConfigProperty<String> customSound = new ConfigProperty<>("minecraft:entity.player.hurt");

  @SliderSetting(min = 0.05F, max = 2.0F, steps = 0.05F)
  @SettingOrder(14)
  private final ConfigProperty<Float> volume = new ConfigProperty<>(1.0F);

  @SliderSetting(min = 0.5F, max = 2.0F, steps = 0.05F)
  @SettingOrder(15)
  private final ConfigProperty<Float> pitch = new ConfigProperty<>(1.0F);

  @SliderSetting(min = 100.0F, max = 2000.0F, steps = 50.0F)
  @SettingOrder(16)
  private final ConfigProperty<Integer> cooldownMillis = new ConfigProperty<>(450);

  @Override
  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public ConfigProperty<Boolean> registeredHits() {
    return this.registeredHits;
  }

  public ConfigProperty<Boolean> swingInference() {
    return this.swingInference;
  }

  public ConfigProperty<Boolean> chatNotifications() {
    return this.chatNotifications;
  }

  public ConfigProperty<Boolean> onlyWhenUnfocused() {
    return this.onlyWhenUnfocused;
  }

  public ConfigProperty<Boolean> frontOnly() {
    return this.frontOnly;
  }

  public ConfigProperty<Boolean> friendsOnly() {
    return this.friendsOnly;
  }

  public List<ServerRuleEntry> serverWhitelist() {
    return this.serverWhitelist;
  }

  public List<ServerRuleEntry> serverBlacklist() {
    return this.serverBlacklist;
  }

  public List<PlayerRuleEntry> playerWhitelist() {
    return this.playerWhitelist;
  }

  public List<PlayerRuleEntry> playerBlacklist() {
    return this.playerBlacklist;
  }

  public ConfigProperty<SoundPreset> soundPreset() {
    return this.soundPreset;
  }

  public ConfigProperty<String> customSound() {
    return this.customSound;
  }

  public String selectedSound() {
    SoundPreset preset = this.soundPreset.get();
    return preset == SoundPreset.CUSTOM ? this.customSound.get() : preset.soundId();
  }

  public ConfigProperty<Float> volume() {
    return this.volume;
  }

  public ConfigProperty<Float> pitch() {
    return this.pitch;
  }

  public ConfigProperty<Float> detectionRange() {
    return this.detectionRange;
  }

  public ConfigProperty<Integer> cooldownMillis() {
    return this.cooldownMillis;
  }
}
