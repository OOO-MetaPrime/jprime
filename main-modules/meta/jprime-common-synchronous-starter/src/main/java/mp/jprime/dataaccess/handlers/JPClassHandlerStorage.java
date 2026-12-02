package mp.jprime.dataaccess.handlers;

import mp.jprime.dataaccess.beans.JPId;
import mp.jprime.dataaccess.beans.JPObject;
import mp.jprime.dataaccess.params.JPCreate;
import mp.jprime.dataaccess.params.JPDelete;
import mp.jprime.dataaccess.params.JPSelect;
import mp.jprime.dataaccess.params.JPUpdate;

import java.util.List;

/**
 * Логика вызова CRUD-хендлеров
 */
public interface JPClassHandlerStorage {
  /**
   * Перед созданием производим поиск на совпадение
   *
   * @param query JPCreate
   * @return Идентификатор найденного объекта
   */
  JPId find(JPCreate query);

  /**
   * Дозаполянет список объектов
   *
   * @param query Запрос объектов
   * @param list  Список объектов
   * @return Дополненный список объектов
   */
  List<JPObject> wrap(JPSelect query, List<JPObject> list);

  /**
   * Перед созданием
   *
   * @param query JPCreate
   */
  void beforeCreate(JPCreate query);

  /**
   * Перед обновлением
   *
   * @param query JPUpdate
   */
  void beforeUpdate(JPUpdate query);

  /**
   * Перед удалением
   *
   * @param query JPDelete
   */
  void beforeDelete(JPDelete query);

  /**
   * Признак использования кастомного удаления
   *
   * @param query JPDelete
   * @return Да/Нет
   */
  boolean useCustomDelete(JPDelete query);

  /**
   * Кастомное удаление
   *
   * @param query JPDelete
   */
  void customDelete(JPDelete query);


  /**
   * После создания
   *
   * @param objectId Идентификатор объекта
   * @param query    JPCreate
   */
  void afterCreate(Comparable objectId, JPCreate query);

  /**
   * После обновления
   *
   * @param query JPUpdate
   */
  void afterUpdate(JPUpdate query);

  /**
   * После удаления
   *
   * @param query JPDelete
   */
  void afterDelete(JPDelete query);
}
