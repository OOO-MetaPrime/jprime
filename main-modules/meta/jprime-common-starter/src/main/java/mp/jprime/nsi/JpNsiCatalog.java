package mp.jprime.nsi;

import java.util.Collection;

/**
 * Каталог НСИ
 */
public interface JpNsiCatalog {
  /**
   * Код каталога
   *
   * @return Код каталога
   */
  String getCatalog();

  /**
   * Название каталога
   *
   * @return Название
   */
  String getName();

  /**
   * Описание каталога
   *
   * @return Описание каталога
   */
  String getDescription();

  /**
   * Роли доступа
   *
   * @return Список ролей для доступа
   */
  Collection<String> getRoles();

  /**
   * Настройки доступа
   *
   * @return Настройки для доступа
   */
  JpNsiAccess getNsiAccess();
}
