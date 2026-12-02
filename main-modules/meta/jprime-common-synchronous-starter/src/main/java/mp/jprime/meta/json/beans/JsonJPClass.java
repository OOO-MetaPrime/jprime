package mp.jprime.meta.json.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Collection;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class JsonJPClass {
  /**
   * Глобальный идентификатор
   */
  private String guid;
  /**
   * Кодовое имя
   */
  private String code;
  /**
   * Полный код класса
   */
  private String qName;
  /**
   * Теги класса
   */
  private Collection<String> tags;
  /**
   * Название класса
   */
  private String name;
  /**
   * Короткое название класса
   */
  private String shortName;
  /**
   * Описание класса
   */
  private String description;
  /**
   * Настройки доступа
   */
  private String jpPackage;
  /**
   * Признак неизменяемости метаописания
   */
  private boolean immutable;
  /**
   * Настройки корневого объекта
   */
  private Map<String, String> rootProps;
  /**
   * Список атрибутов класса
   */
  private Collection<JsonJPAttr> attrs;
  /**
   * Признак логирования действий над объектами (удаление/создание/изменение)
   */
  private Boolean actionLog;

  public JsonJPClass() {

  }

  private JsonJPClass(String code, String guid, String qName, Collection<String> tags,
                      String name, String shortName, String description, String jpPackage,
                      boolean immutable,
                      Map<String, String> rootProps, Collection<JsonJPAttr> attrs, Boolean actionLog) {
    this.code = code;
    this.guid = guid;
    this.qName = qName;
    this.tags = tags;
    this.name = name;
    this.shortName = shortName;
    this.description = description;
    this.jpPackage = jpPackage;
    this.immutable = immutable;
    this.rootProps = rootProps == null || rootProps.isEmpty() ? null : rootProps;
    this.attrs = attrs;
    this.actionLog = actionLog;
  }

  /**
   * Кодовое имя
   *
   * @return Кодовое имя
   */
  public String getCode() {
    return code;
  }

  /**
   * Глобальный идентификатор
   *
   * @return Глобальный идентификатор
   */
  public String getGuid() {
    return guid;
  }

  /**
   * Полный код класса
   *
   * @return Полный код класса
   */
  public String getQName() {
    return qName;
  }

  /**
   * Теги класса
   *
   * @return Теги класса
   */
  public Collection<String> getTags() {
    return tags;
  }

  /**
   * Название класса
   *
   * @return Название класса
   */
  public String getName() {
    return name;
  }

  /**
   * Короткое название класса
   *
   * @return Короткое название класса
   */
  public String getShortName() {
    return shortName;
  }

  /**
   * Описание класса
   *
   * @return Описание класса
   */
  public String getDescription() {
    return description;
  }

  /**
   * Настройки доступа
   *
   * @return Настройки доступа
   */
  public String getJpPackage() {
    return jpPackage;
  }

  /**
   * Настройки корневого объекта
   *
   * @return Настройки корневого объекта
   */
  @JsonInclude(JsonInclude.Include.NON_DEFAULT)
  public Map<String, String> getRootProps() {
    return rootProps;
  }

  /**
   * Список атрибутов класса
   *
   * @return Список атрибутов класса
   */
  @JsonInclude(JsonInclude.Include.NON_DEFAULT)
  public Collection<JsonJPAttr> getAttrs() {
    return attrs;
  }

  /**
   * Признак неизменности класса
   *
   * @return Да/Нет
   */
  public boolean isImmutable() {
    return immutable;
  }

  /**
   * Признак логирования действий над объектами (удаление/создание/изменение)
   *
   * @return Признак логирования действий над объектами (удаление/создание/изменение)
   */
  public Boolean isActionLog() {
    return actionLog;
  }

  /**
   * Построитель JsonJPClass
   *
   * @return Builder
   */
  public static Builder newBuilder() {
    return new Builder();
  }

  /**
   * Построитель JsonJPClass
   */
  public static final class Builder {
    private String guid;
    private String code;
    private String qName;
    private Collection<String> tags;
    private String name;
    private String shortName;
    private String description;
    private String jpPackage;
    private boolean immutable;
    private Boolean actionLog;
    private Map<String, String> rootProps;
    private Collection<JsonJPAttr> attrs;

    private Builder() {

    }

    public Builder code(String code) {
      this.code = code;
      return this;
    }

    public Builder guid(String guid) {
      this.guid = guid;
      return this;
    }

    public Builder qName(String qName) {
      this.qName = qName;
      return this;
    }

    /**
     * Теги класса
     *
     * @param tags Теги класса
     * @return Builder
     */
    public Builder tags(Collection<String> tags) {
      this.tags = tags;
      return this;
    }

    /**
     * Название класса
     *
     * @param name Название класса
     * @return Builder
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Короткое название класса
     *
     * @param shortName Короткое название класса
     * @return Builder
     */
    public Builder shortName(String shortName) {
      this.shortName = shortName;
      return this;
    }


    public Builder description(String description) {
      this.description = description;
      return this;
    }

    public Builder jpPackage(String jpPackage) {
      this.jpPackage = jpPackage;
      return this;
    }

    public Builder immutable(boolean immutable) {
      this.immutable = immutable;
      return this;
    }

    public Builder actionLog(Boolean actionLog) {
      this.actionLog = actionLog;
      return this;
    }

    public Builder rootProps(Map<String, String> rootProps) {
      this.rootProps = rootProps;
      return this;
    }

    public Builder attrs(Collection<JsonJPAttr> attrs) {
      this.attrs = attrs;
      return this;
    }

    public JsonJPClass build() {
      return new JsonJPClass(code, guid, qName, tags, name, shortName, description, jpPackage,
          immutable, rootProps, attrs, actionLog);
    }
  }
}
