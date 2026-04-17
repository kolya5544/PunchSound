package dev.kolya5544.punchsound.core.config;

public enum SoundPreset {
  PLAYER_HURT("minecraft:entity.player.hurt"),
  PLAYER_ATTACK_CRIT("minecraft:entity.player.attack.crit"),
  PLAYER_ATTACK_STRONG("minecraft:entity.player.attack.strong"),
  ARROW_HIT_PLAYER("minecraft:entity.arrow.hit_player"),
  NOTE_BLOCK_PLING("minecraft:block.note_block.pling"),
  EXPERIENCE_PICKUP("minecraft:entity.experience_orb.pickup"),
  CUSTOM("");

  private final String soundId;

  SoundPreset(String soundId) {
    this.soundId = soundId;
  }

  public String soundId() {
    return this.soundId;
  }
}
