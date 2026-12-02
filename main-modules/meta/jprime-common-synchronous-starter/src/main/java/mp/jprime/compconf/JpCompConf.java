package mp.jprime.compconf;

import mp.jprime.lang.JPJsonNode;

/**
 * Данные конфигуратора
 */
public interface JpCompConf {
  /**
   * Настройки конфигуратора компонента
   *
   * @return Настройки
   */
  JpCompConfSettings getSettings();

  /**
   * Признак использования переданных данных
   *
   * @return Да/Нет
   */
  boolean isSetValues();

  /**
   * Данные для конфигуратора компонент
   *
   * @return Данные
   */
  JPJsonNode getValues();
}
