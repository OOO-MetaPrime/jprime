package mp.jprime.security.services;

import mp.jprime.security.AuthInfo;
import mp.jprime.security.JpResourceAccess;


/**
 * Проверка доступа к объектам
 */
public interface JPResourceAccessService {
  /**
   * Проверка доступа на чтение
   *
   * @param classCode Код метаописания
   * @param auth      AuthInfo
   * @return Да/Нет
   */
  JpResourceAccess checkRead(String classCode, AuthInfo auth);

  /**
   * Проверка доступа на удаление
   *
   * @param classCode Код метаописания
   * @param auth      AuthInfo
   * @return Да/Нет
   */
  JpResourceAccess checkDelete(String classCode, AuthInfo auth);

  /**
   * Проверка доступа на обновление
   *
   * @param classCode Код метаописания
   * @param auth      AuthInfo
   * @return Да/Нет
   */
  JpResourceAccess checkUpdate(String classCode, AuthInfo auth);

  /**
   * Проверка доступа на создание
   *
   * @param classCode Код метаописания
   * @param auth      AuthInfo
   * @return Да/Нет
   */
  JpResourceAccess checkCreate(String classCode, AuthInfo auth);
}
