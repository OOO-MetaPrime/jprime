package mp.jprime.dataaccess.params;

import mp.jprime.dataaccess.Source;
import mp.jprime.dataaccess.beans.JPId;
import mp.jprime.security.AuthInfo;

import java.util.Map;

/**
 * Запрос удаления
 */
public class JPDelete extends JpBaseOperation {
  private final JPId jpId;

  private JPDelete(JPId jpId,
                   AuthInfo auth,
                   Source source,
                   Map<String, String> props,
                   Map<String, String> rootObjectProps) {
    super(source, auth, props, rootObjectProps);
    this.jpId = jpId;
  }

  /**
   * Идентификатор объекта
   *
   * @return Идентификатор объекта
   */
  public JPId getJpId() {
    return jpId;
  }

  /**
   * Класс объекта
   *
   * @return Класс объекта
   */
  public String getJpClass() {
    return getJpId().getJpClass();
  }

  /**
   * Построитель Builder
   *
   * @param jpId Идентификатор объекта
   * @return Builder
   */
  public static Builder delete(JPId jpId) {
    return new Builder(jpId);
  }

  /**
   * Построитель JPDelete
   *
   * @param jpClass Кодовое имя метаописания класса
   * @param id      Идентификатор объекта
   * @return Builder
   */
  public static Builder delete(String jpClass, Object id) {
    return new Builder(JPId.get(jpClass, id));
  }

  /**
   * Построитель JPDelete
   */
  public static final class Builder extends JpBaseOperation.Builder<Builder> {
    private final JPId jpId;

    private Builder(JPId jpId) {
      this.jpId = jpId;
    }

    /**
     * Создаем JPDelete
     *
     * @return JPDelete
     */
    public JPDelete build() {
      return new JPDelete(jpId, auth, source, props, rootObjectProps);
    }
  }
}
