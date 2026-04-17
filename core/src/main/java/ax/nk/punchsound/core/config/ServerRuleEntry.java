package ax.nk.punchsound.core.config;

import net.labymod.api.client.component.Component;
import net.labymod.api.client.gui.screen.widget.widgets.input.TextFieldWidget.TextFieldSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.CustomTranslation;
import net.labymod.api.configuration.settings.annotation.SettingOrder;
import net.labymod.api.configuration.settings.type.list.ListSettingConfig;
import org.jetbrains.annotations.NotNull;

public class ServerRuleEntry extends Config implements ListSettingConfig {

  @TextFieldSetting(maxLength = 128)
  @CustomTranslation("punchsound.settings.serverRuleAddress")
  @SettingOrder(0)
  private final ConfigProperty<String> address = new ConfigProperty<>("");

  public ServerRuleEntry() {
  }

  public ServerRuleEntry(String address) {
    this.address.set(address);
  }

  public ConfigProperty<String> address() {
    return this.address;
  }

  @Override
  public @NotNull Component entryDisplayName() {
    String value = this.address.get();
    return value.isBlank()
        ? Component.translatable("punchsound.settings.serverRuleAddress.newEntry")
        : Component.text(value);
  }

  @Override
  public @NotNull Component newEntryTitle() {
    return Component.translatable("punchsound.settings.serverRuleAddress.newEntry");
  }

  @Override
  public boolean isInvalid() {
    return this.address.get().isBlank();
  }
}
