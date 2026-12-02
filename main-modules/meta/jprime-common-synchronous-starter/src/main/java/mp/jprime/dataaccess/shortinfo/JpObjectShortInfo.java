package mp.jprime.dataaccess.shortinfo;

import java.util.Collection;

/**
 * Логика по дополнению значений
 */
public interface JpObjectShortInfo {
  /**
   * Список классов, для которых включается проверка
   *
   * @return Список кодовых имен классов
   */
  Collection<String> getJpClasses();

  /**
   * Возвращает сведения об объекте
   *
   * @param params Параметры для получения сведений
   */
  JpShortInfo getInfo(JpObjectShortInfoParams params);
}