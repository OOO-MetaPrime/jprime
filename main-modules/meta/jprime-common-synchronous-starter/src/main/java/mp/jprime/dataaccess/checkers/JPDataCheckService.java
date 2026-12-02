package mp.jprime.dataaccess.checkers;

import mp.jprime.common.JPOrder;
import mp.jprime.dataaccess.beans.JPObject;
import mp.jprime.dataaccess.params.JPSelect;
import mp.jprime.dataaccess.params.query.Filter;
import mp.jprime.lang.JPMap;
import mp.jprime.security.AuthInfo;

import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Сервис проверки данных указанному условию
 */
public interface JPDataCheckService {
  /**
   * Возвращает количество объектов, удовлетворяющих выборке
   *
   * @param select  JPSelect
   * @param objects Полный список объектов
   * @return Количество в выборке
   */
  Long getTotalCount(JPSelect select, Collection<JPObject> objects);

  /**
   * Сортирует переданный список объектов по условию orders
   *
   * @param orders  Настройки сортировки
   * @param objects Полный список объектов
   * @return Результирующий список
   */
  Collection<JPObject> sort(Collection<JPOrder> orders, Collection<JPObject> objects);

  /**
   * Фильтрует переданный список объектов по условию JPSelect
   *
   * @param select  JPSelect
   * @param objects Полный список объектов
   * @return Результирующий список
   */
  Collection<JPObject> getList(JPSelect select, Collection<JPObject> objects);

  /**
   * Фильтрует переданный список объектов по условию Filter
   *
   * @param filter  Filter
   * @param objects Полный список объектов
   * @return Результирующий список
   */
  default Collection<JPObject> getList(Filter filter, Collection<JPObject> objects) {
    if (filter == null || objects == null) {
      return objects;
    }
    return objects.stream()
        .filter(x -> check(filter, x.getData(), null, JpNotContainsAction.NULL_VALUE))
        .toList();
  }


  /**
   * Сортируем переданный список по указанным значениям
   *
   * @param orders    Настройки сортировки
   * @param list      Список данных
   * @param valueFunc Логика получения значения
   * @return Отсортированный список
   */
  <T> List<T> sort(Collection<JPOrder> orders,
                   Collection<T> list,
                   BiFunction<T, String, Comparable> valueFunc);

  /**
   * Проверяем условие по переданным данным
   *
   * @param filter Условие
   * @param data   Данные
   * @param auth   AuthInfo
   * @param action Действие, в случае отсутствия ключа в data
   * @return Да/Нет
   */
  boolean check(Filter filter, JPMap data, AuthInfo auth, JpNotContainsAction action);

  /**
   * Проверяем условие по переданным данным
   *
   * @param filter Условие
   * @param data   Данные
   * @param auth   AuthInfo
   * @return Да/Нет
   */
  default boolean check(Filter filter, JPMap data, AuthInfo auth) {
    return check(filter, data, auth, JpNotContainsAction.FALSE);
  }

  /**
   * Проверяем условие по переданным данным
   *
   * @param filter Условие
   * @param data   Данные
   * @return Да/Нет
   */
  default boolean check(Filter filter, JPMap data) {
    return check(filter, data, null, JpNotContainsAction.FALSE);
  }
}
