package mp.jprime.compconf;

import java.util.UUID;

/**
 * Общая информация о настройке конфигуратора компонента
 */
public interface JpCompConfSettingsInfo {
  /**
   * Код настройки
   *
   * @return код настройки
   */
  UUID getCode();

  /**
   * Название настройки
   *
   * @return Название настройки
   */
  String getTitle();

  record JpCompConfSettingsInfoRecord(UUID getCode, String getTitle) implements JpCompConfSettingsInfo {

  }

  static JpCompConfSettingsInfo of(UUID code, String title) {
    return new JpCompConfSettingsInfoRecord(code, title);
  }
}
