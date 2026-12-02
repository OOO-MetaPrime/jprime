package mp.jprime.meta;

import mp.jprime.formats.JPStringFormat;
import mp.jprime.meta.beans.JPType;

/**
 * Метаописание атрибута
 */
public interface JPAttr {
  /**
   * Код класса
   *
   * @return Код класса
   */
  String getJpClassCode();

  /**
   * Идентификатор/гуид атрибута
   *
   * @return Идентификатор/гуид атрибута
   */
  String getGuid();

  /**
   * Кодовое имя атрибута
   *
   * @return Кодовое имя атрибута
   */
  String getCode();

  /**
   * Возвращает признак идентификатора
   *
   * @return Да/Нет
   */
  boolean isIdentifier();

  /**
   * Возвращает признак обязательности
   *
   * @return Да/Нет
   */
  boolean isMandatory();

  /**
   * Тип атрибута
   *
   * @return Тип атрибута
   */
  JPType getType();

  /**
   * Признак обновляемости значения атрибута
   *
   * @return Да/Нет
   */
  default boolean isUpdatable() {
    JPType type = getType();
    return type != JPType.VIRTUALREFERENCE && type != JPType.NONE;
  }

  /**
   * Тип строкового поля
   *
   * @return Тип строкового поля
   */
  JPStringFormat getStringFormat();

  /**
   * Маска строкового поля
   *
   * @return Маска строкового поля
   */
  String getStringMask();

  /**
   * Возвращает длину
   *
   * @return Длина
   */
  Integer getLength();

  /**
   * Название атрибута
   *
   * @return Название атрибута
   */
  String getName();

  /**
   * Короткое название атрибута
   *
   * @return Короткое название атрибута
   */
  String getShortName();

  /**
   * Описание атрибута
   *
   * @return Описание атрибута
   */
  String getDescription();

  /**
   * Уникальный qName атрибута
   *
   * @return Уникальный qName атрибута
   */
  String getQName();

  /**
   * Кодовое имя пакета/группировки метаописания атрибута
   *
   * @return Кодовое имя пакета/группировки метаописания атрибута
   */
  String getJpPackage();

  /**
   * Признак атрибута только для внутреннего доступа
   *
   * @return Признак атрибута только для внутреннего доступа
   */
  boolean isInner();

  /**
   * Код класса, на который ссылается
   *
   * @return Код класса, на который ссылается
   */
  String getRefJpClass();

  /**
   * Код атрибута, на который ссылается
   *
   * @return Код атрибута, на который ссылается
   */
  String getRefJpAttr();

  /**
   * Возвращает описание файла
   *
   * @return Описание файла
   */
  JPFile getRefJpFile();

  /**
   * Возвращает описание простой дроби
   *
   * @return Описание простой дроби
   */
  JPSimpleFraction getSimpleFraction();

  /**
   * Возвращает описание денежного типа
   *
   * @return Описание денежного типа
   */
  JPMoney getMoney();

  /**
   * Возвращает описание пространственных данных
   *
   * @return описание пространственных данных
   */
  JPGeometry getGeometry();

  /**
   * Описание виртуальной ссылки
   *
   * @return Описание виртуальной ссылки
   */
  JPVirtualPath getVirtualReference();

  /**
   * Тип значения атрибута
   *
   * @return Тип значения атрибута
   */
  default JPType getValueType() {
    JPVirtualPath path = getType() == JPType.VIRTUALREFERENCE ? getVirtualReference() : null;
    return path != null && path.getType() != null ? path.getType() : getType();
  }

  /**
   * Код атрибута, содержащего подпись
   *
   * @return Код атрибута, содержащего подпись
   */
  String getSignAttrCode();

  /**
   * Признак логирования значения атрибута при действии над объектами (удаление/создание/изменение)
   *
   * @return Признак логирования значения атрибута при действии над объектами (удаление/создание/изменение)
   */
  default boolean isActionLog() {
    return true;
  }
}
