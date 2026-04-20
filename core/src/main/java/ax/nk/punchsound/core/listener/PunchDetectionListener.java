package ax.nk.punchsound.core.listener;

import ax.nk.punchsound.core.PunchSoundAddon;
import ax.nk.punchsound.core.PunchSoundConfiguration;
import ax.nk.punchsound.core.rule.PunchSoundRules;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.labymod.api.Laby;
import net.labymod.api.client.Minecraft;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.entity.player.ClientPlayer;
import net.labymod.api.client.entity.player.Player;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.client.world.ClientWorld;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.lifecycle.GameTickEvent;
import net.labymod.api.util.math.AxisAlignedBoundingBox;
import net.labymod.api.util.math.vector.FloatVector3;

public class PunchDetectionListener {

  private static final int TRACKED_PLAYER_EXPIRY_MILLIS = 10_000;
  private static final float FRONT_CONE_DOT_THRESHOLD = 0.57357645F;

  private final PunchSoundAddon addon;
  private final Map<UUID, SwingState> swingStates = new HashMap<>();
  private final Map<UUID, Long> attackerCooldowns = new HashMap<>();

  private int previousHurtTime;
  private float previousHealth = -1.0F;
  private long lastGlobalSoundMillis;

  public PunchDetectionListener(PunchSoundAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onGameTick(GameTickEvent event) {
    if (event.phase() != Phase.PRE) {
      return;
    }

    Minecraft minecraft = Laby.labyAPI().minecraft();
    ClientPlayer clientPlayer = minecraft.getClientPlayer();
    ClientWorld world = minecraft.clientWorld();
    if (clientPlayer == null || world == null) {
      this.reset();
      return;
    }

    PunchSoundConfiguration config = this.addon.configuration();
    if (!config.enabled().get() || !PunchSoundRules.isCurrentServerAllowed(config)) {
      this.snapshotClientPlayer(clientPlayer);
      this.snapshotSwingStates(world, clientPlayer);
      return;
    }

    if (config.registeredHits().get() && this.wasClientPlayerHurt(clientPlayer)) {
      this.playSound("punchsound.messages.reason.registeredHit");
    }

    if (config.swingInference().get()) {
      this.detectSwingingPlayers(world, clientPlayer);
    } else {
      this.snapshotSwingStates(world, clientPlayer);
    }

    this.snapshotClientPlayer(clientPlayer);
    this.expireOldState(System.currentTimeMillis());
  }

  private boolean wasClientPlayerHurt(ClientPlayer clientPlayer) {
    int hurtTime = clientPlayer.getHurtTime();
    float health = clientPlayer.getHealth() + clientPlayer.getAbsorptionHealth();

    boolean hurtTimeStarted = this.previousHurtTime <= 0 && hurtTime > 0;
    boolean healthDropped = this.previousHealth >= 0.0F && health < this.previousHealth;
    return hurtTimeStarted || healthDropped;
  }

  private void detectSwingingPlayers(ClientWorld world, ClientPlayer clientPlayer) {
    long now = System.currentTimeMillis();

    for (Player player : world.getPlayers()) {
      if (player.getUniqueId().equals(clientPlayer.getUniqueId())) {
        continue;
      }

      SwingState state = this.swingStates.computeIfAbsent(player.getUniqueId(), id -> new SwingState());
      boolean newSwing = this.isNewSwing(player, state);
      state.update(player, now);

      if (!newSwing
          || !PunchSoundRules.isPlayerAllowed(this.addon.configuration(), player)
          || !this.isPotentialPunch(player, clientPlayer, world)) {
        continue;
      }

      Long nextAllowed = this.attackerCooldowns.get(player.getUniqueId());
      if (nextAllowed != null && nextAllowed > now) {
        continue;
      }

      this.attackerCooldowns.put(
          player.getUniqueId(),
          now + this.addon.configuration().cooldownMillis().get()
      );
      this.playSound("punchsound.messages.reason.swingInferred", Component.text(player.getName()));
    }
  }

  private boolean isNewSwing(Player player, SwingState state) {
    float progress = player.getArmSwingProgress();
    boolean swinging = player.isSwingingHand();

    if (!state.initialized) {
      return false;
    }

    return swinging && (!state.swinging || progress < state.armSwingProgress);
  }

  private boolean isPotentialPunch(Player attacker, ClientPlayer target, ClientWorld world) {
    PunchSoundConfiguration config = this.addon.configuration();
    double maxDistance = config.detectionRange().get();
    if (attacker.getDistanceSquared(target) > maxDistance * maxDistance) {
      return false;
    }

    FloatVector3 attackerEyes = attacker.eyePosition();
    FloatVector3 targetCenter = new FloatVector3(target.axisAlignedBoundingBox().getCenter());
    if (world.isBlockInBetween(attackerEyes, targetCenter)) {
      return false;
    }

    if (config.frontOnly().get() && !this.isInFrontOfTarget(attacker, target)) {
      return false;
    }

    AxisAlignedBoundingBox targetBox = target.axisAlignedBoundingBox();
    return targetBox.rayIntersects(attackerEyes, attacker.perspectiveVector(1.0F));
  }

  private boolean isInFrontOfTarget(Player attacker, ClientPlayer target) {
    FloatVector3 targetLook = target.perspectiveVector(1.0F);
    FloatVector3 targetToAttacker = attacker.eyePosition()
        .sub(target.eyePosition())
        .normalize();

    return dot(targetLook, targetToAttacker) >= FRONT_CONE_DOT_THRESHOLD;
  }

  private static float dot(FloatVector3 first, FloatVector3 second) {
    return first.getX() * second.getX()
        + first.getY() * second.getY()
        + first.getZ() * second.getZ();
  }

  private void playSound(String reasonTranslationKey, Component... reasonArguments) {
    long now = System.currentTimeMillis();
    PunchSoundConfiguration config = this.addon.configuration();
    if (config.onlyWhenUnfocused().get() && Laby.labyAPI().minecraft().minecraftWindow().isFocused()) {
      return;
    }

    if (this.lastGlobalSoundMillis + config.cooldownMillis().get() > now) {
      return;
    }

    this.notifyActuated(reasonTranslationKey, reasonArguments);

    try {
      ResourceLocation sound = ResourceLocation.parse(config.selectedSound());
      Laby.labyAPI().minecraft().sounds().playSound(sound, config.volume().get(), config.pitch().get());
      this.lastGlobalSoundMillis = now;
    } catch (Exception exception) {
      this.addon.logger().warn("Failed to play punch sound for {}.", reasonTranslationKey, exception);
    }
  }

  private void notifyActuated(String reasonTranslationKey, Component... reasonArguments) {
    if (!this.addon.configuration().chatNotifications().get()) {
      return;
    }

    Component message = Component.text("[PunchSound] ", NamedTextColor.AQUA)
        .append(Component.translatable("punchsound.messages.detectedPunch", NamedTextColor.GRAY))
        .append(Component.text(" "))
        .append(Component.translatable(reasonTranslationKey, NamedTextColor.WHITE, reasonArguments));

    Laby.labyAPI().minecraft().chatExecutor().displayClientMessage(message, false);
  }

  private void snapshotClientPlayer(ClientPlayer clientPlayer) {
    this.previousHurtTime = clientPlayer.getHurtTime();
    this.previousHealth = clientPlayer.getHealth() + clientPlayer.getAbsorptionHealth();
  }

  private void snapshotSwingStates(ClientWorld world, ClientPlayer clientPlayer) {
    long now = System.currentTimeMillis();
    for (Player player : world.getPlayers()) {
      if (!player.getUniqueId().equals(clientPlayer.getUniqueId())) {
        this.swingStates.computeIfAbsent(player.getUniqueId(), id -> new SwingState())
            .update(player, now);
      }
    }
  }

  private void expireOldState(long now) {
    Iterator<Map.Entry<UUID, SwingState>> swingIterator = this.swingStates.entrySet().iterator();
    while (swingIterator.hasNext()) {
      if (swingIterator.next().getValue().lastSeenMillis + TRACKED_PLAYER_EXPIRY_MILLIS < now) {
        swingIterator.remove();
      }
    }

    this.attackerCooldowns.entrySet()
        .removeIf(entry -> entry.getValue() + TRACKED_PLAYER_EXPIRY_MILLIS < now);
  }

  private void reset() {
    this.previousHurtTime = 0;
    this.previousHealth = -1.0F;
    this.swingStates.clear();
    this.attackerCooldowns.clear();
  }

  private static class SwingState {

    private boolean initialized;
    private boolean swinging;
    private float armSwingProgress;
    private long lastSeenMillis;

    private void update(Player player, long now) {
      this.initialized = true;
      this.swinging = player.isSwingingHand();
      this.armSwingProgress = player.getArmSwingProgress();
      this.lastSeenMillis = now;
    }
  }
}
