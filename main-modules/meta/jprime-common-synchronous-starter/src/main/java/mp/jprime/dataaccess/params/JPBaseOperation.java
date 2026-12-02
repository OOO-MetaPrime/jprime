package mp.jprime.dataaccess.params;

import mp.jprime.dataaccess.Source;
import mp.jprime.security.AuthInfo;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Базовый класс для параметров CRUD операций
 */
abstract public class JpBaseOperation {
  private final Source source;
  private final AuthInfo auth;
  private Map<String, String> props;
  private final Map<String, String> rootObjectProps;

  protected JpBaseOperation(Source source,
                            AuthInfo auth,
                            Map<String, String> props,
                            Map<String, String> rootObjectProps) {
    this.source = source;
    this.auth = auth;
    this.props = props == null ? null : new HashMap<>(props);
    this.rootObjectProps = rootObjectProps == null || rootObjectProps.isEmpty() ? null : new HashMap<>(rootObjectProps);
  }

  /**
   * Источник данных
   *
   * @return Источник данных
   */
  public Source getSource() {
    return source != null ? source : Source.SYSTEM;
  }

  /**
   * Добавляет дополнительное свойство
   *
   * @param key   Ключ
   * @param value Значение
   */
  public void setProperty(String key, String value) {
    if (props == null) {
      props = new HashMap<>();
    }
    props.put(key, value);
  }

  /**
   * Возвращает дополнительное свойство
   *
   * @param key Ключ
   * @return Значение
   */
  public String getProperty(String key) {
    return props != null ? props.get(key) : null;
  }

  /**
   * Признак заполнености свойства
   *
   * @param key Ключ
   * @return Да/Нет
   */
  public boolean containsProperty(String key) {
    return props != null && props.containsKey(key);
  }

  /**
   * Возвращает свойство корневого объекта
   *
   * @param key Ключ
   * @return Значение
   */
  public String getRootObjectProperty(String key) {
    return rootObjectProps != null ? rootObjectProps.get(key) : null;
  }

  /**
   * Признак заполнености свойства корневого объекта
   *
   * @param key Ключ
   * @return Да/Нет
   */
  public boolean containsRootObjectProperty(String key) {
    return rootObjectProps != null && rootObjectProps.containsKey(key);
  }

  /**
   * Данные авторизации
   * Могут быть не указаны
   *
   * @return Данные авторизации
   */
  public AuthInfo getAuth() {
    return auth;
  }

  public abstract static class Builder<T extends Builder<?>> {
    protected AuthInfo auth;
    protected Source source;
    protected Map<String, String> props;
    protected Map<String, String> rootObjectProps;

    /**
     * Создание JPBaseOperation
     *
     * @return JPBaseOperation
     */
    abstract public JpBaseOperation build();

    /**
     * Аутентификация
     *
     * @return Аутентификация
     */
    public AuthInfo getAuth() {
      return auth;
    }

    /**
     * Источник данных
     *
     * @return Источник данных
     */
    public Source getSource() {
      return source;
    }

    /**
     * Дополнительное свойство
     *
     * @return Builder
     */
    public Map<String, String> getProps() {
      if (props == null) {
        return Collections.emptyMap();
      }
      return props;
    }

    /**
     * Свойство корневого объекта
     *
     * @return Builder
     */
    public Map<String, String> getRootObjectProps() {
      if (rootObjectProps == null) {
        return Collections.emptyMap();
      }
      return rootObjectProps;
    }

    /**
     * Аутентификация
     *
     * @param auth Аутентификация
     * @return Builder
     */
    public T auth(AuthInfo auth) {
      this.auth = auth;
      return (T) this;
    }

    /**
     * Источник данных
     *
     * @param source Источник данных
     * @return Builder
     */
    public T source(Source source) {
      this.source = source;
      return (T) this;
    }

    /**
     * Дополнительное свойство
     *
     * @param key   Ключ
     * @param value Значение
     * @return Builder
     */
    public T property(String key, String value) {
      if (props == null) {
        props = new HashMap<>();
      }
      props.put(key, value);
      return (T) this;
    }

    public T rootObjectProps(Map<String, String> props) {
      if (props != null && !props.isEmpty()) {
        if (rootObjectProps == null) {
          rootObjectProps = new HashMap<>();
        }
        rootObjectProps.putAll(props);
      }
      return (T) this;
    }

    /**
     * Свойство корневого объекта
     *
     * @param operation JpBaseOperation
     * @return Builder
     */
    public T rootObjectProps(JpBaseOperation operation) {
      if (operation.rootObjectProps != null) {
        if (rootObjectProps == null) {
          rootObjectProps = new HashMap<>();
        }
        rootObjectProps.putAll(operation.rootObjectProps);
      }
      return (T) this;
    }

    /**
     * Свойство корневого объекта
     *
     * @param key   Ключ
     * @param value Значение
     * @return Builder
     */
    public T rootObjectProperty(String key, String value) {
      if (rootObjectProps == null) {
        rootObjectProps = new HashMap<>();
      }
      rootObjectProps.put(key, value);
      return (T) this;
    }
  }
}
