package ax.nk.punchsound.core;

import ax.nk.punchsound.core.command.PunchSoundCommand;
import ax.nk.punchsound.core.listener.PunchDetectionListener;
import net.labymod.api.addon.LabyAddon;
import net.labymod.api.models.addon.annotation.AddonMain;

@AddonMain
public class PunchSoundAddon extends LabyAddon<PunchSoundConfiguration> {

  @Override
  protected void enable() {
    this.registerSettingCategory();
    this.registerListener(new PunchDetectionListener(this));
    this.registerCommand(new PunchSoundCommand(this));

    this.logger().info("Punch Sound enabled");
  }

  @Override
  protected Class<PunchSoundConfiguration> configurationClass() {
    return PunchSoundConfiguration.class;
  }
}
