package ax.nk.punchsound.core.config;

import net.labymod.api.client.component.Component;
import net.labymod.api.client.gui.screen.widget.widgets.input.TextFieldWidget.TextFieldSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.CustomTranslation;
import net.labymod.api.configuration.settings.annotation.SettingOrder;
import net.labymod.api.configuration.settings.type.list.ListSettingConfig;
import org.jetbrains.annotations.NotNull;

public class PlayerRuleEntry extends Config implements ListSettingConfig {

  @TextFieldSetting(maxLength = 64)
  @CustomTranslation("punchsound.settings.playerRuleName")
  @SettingOrder(0)
  private final ConfigProperty<String> player = new ConfigProperty<>("");

  public PlayerRuleEntry() {
  }

  public PlayerRuleEntry(String player) {
    this.player.set(player);
  }

  public ConfigProperty<String> player() {
    return this.player;
  }

  @Override
  public @NotNull Component entryDisplayName() {
    String value = this.player.get();
    return value.isBlank()
        ? Component.translatable("punchsound.settings.playerRuleName.newEntry")
        : Component.text(value);
  }

  @Override
  public @NotNull Component newEntryTitle() {
    return Component.translatable("punchsound.settings.playerRuleName.newEntry");
  }

  @Override
  public boolean isInvalid() {
    return this.player.get().isBlank();
  }
}
