package mp.jprime.dataaccess.shortinfo;

import mp.jprime.dataaccess.shortinfo.beans.JpObjectShortInfoParamsBean;
import mp.jprime.security.AuthInfo;

/**
 * Логика работы с дополнительными сведениями об объекте
 */
public interface JpObjectShortInfoService {
  /**
   * Возвращает сведения об объекте
   *
   * @param params Параметры для получения сведений
   */
  JpShortInfo getShortInfo(JpObjectShortInfoParams params);

  /**
   * Возвращает сведения об объекте
   *
   * @param jpClassCode Кодовое имя класса объекта
   * @param id          Идентификатор объекта
   * @param auth        Данные авторизации
   */
  default JpShortInfo getShortInfo(String jpClassCode, Object id, AuthInfo auth) {
    return getShortInfo(JpObjectShortInfoParamsBean.newBuilder(jpClassCode, id).auth(auth).build());
  }
}
