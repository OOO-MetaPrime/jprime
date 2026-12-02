package mp.jprime.meta.beans;

import mp.jprime.meta.JPAttr;
import mp.jprime.meta.JPClass;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Метаописание класса
 */
public final class JPClassBean implements JPClass {
  private final String guid;
  private final String code;
  /**
   * Название класса
   */
  private final String name;
  /**
   * Короткое название класса
   */
  private final String shortName;
  private final String description;
  private final String qName;
  private final Collection<String> tags;
  private final String jpPackage;
  private final boolean inner;
  private final boolean actionLog;
  private final Map<String, String> rootProps;
  private final Map<String, JPAttr> attrs;
  private final Collection<String> nonActionLogAttrs;
  private final Map<JPType, Collection<JPAttr>> typedAttrs = new ConcurrentHashMap<>();
  private final JPAttr primaryKeyAttr;
  private final Boolean immutable;

  private JPClassBean(String guid, String code, String name, String shortName, String description, String qName,
                      Collection<String> tags, String jpPackage, boolean inner, boolean actionLog,
                      Map<String, String> rootProps, Collection<JPAttr> attrs, boolean immutable) {
    this.immutable = immutable;

    this.guid = guid != null && !guid.isEmpty() ? guid : null;
    this.code = code != null && !code.isEmpty() ? code : null;
    this.name = name != null && !name.isEmpty() ? name : shortName;
    this.shortName = shortName != null && !shortName.isEmpty() ? shortName : this.name;
    this.description = description != null && !description.isEmpty() ? description : this.name;
    this.qName = qName != null && !qName.isEmpty() ? qName : null;
    this.tags = tags != null && !tags.isEmpty() ? Set.copyOf(tags) : Collections.emptySet();
    this.jpPackage = jpPackage != null && !jpPackage.isEmpty() ? jpPackage : null;
    this.inner = inner;
    this.actionLog = actionLog;

    // Ключевой атрибут
    JPAttr primaryKeyAttr = null;
    Map<String, JPAttr> attrMap = new LinkedHashMap<>();
    Collection<String> nonActionLogAttrsCollection = null;
    for (JPAttr attr : attrs) {
      attrMap.put(attr.getCode(), attr);
      if (attr.isIdentifier()) {
        primaryKeyAttr = attr;
      }
      if (!attr.isActionLog()) {
        if (nonActionLogAttrsCollection == null) {
          nonActionLogAttrsCollection = new HashSet<>();
        }
        nonActionLogAttrsCollection.add(attr.getCode());
      }
    }
    if (nonActionLogAttrsCollection != null) {
      this.nonActionLogAttrs = Collections.unmodifiableCollection(nonActionLogAttrsCollection);
    } else {
      this.nonActionLogAttrs = Collections.emptySet();
    }
    this.rootProps = rootProps != null && !rootProps.isEmpty() ? Map.copyOf(rootProps) : Collections.emptyMap();
    this.attrs = Collections.unmodifiableMap(attrMap);
    this.primaryKeyAttr = primaryKeyAttr;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    JPClassBean jpClass = (JPClassBean) o;
    return Objects.equals(code, jpClass.code);
  }

  @Override
  public int hashCode() {
    return Objects.hash(code);
  }

  @Override
  public String getGuid() {
    return guid;
  }

  @Override
  public String getCode() {
    return code;
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public String getShortName() {
    return shortName;
  }

  @Override
  public String getDescription() {
    return description;
  }

  @Override
  public String getQName() {
    return qName;
  }

  @Override
  public Collection<String> getTags() {
    return tags;
  }

  @Override
  public String getJpPackage() {
    return jpPackage;
  }

  @Override
  public boolean isInner() {
    return inner;
  }

  @Override
  public boolean isActionLog() {
    return actionLog;
  }

  @Override
  public boolean isActionLogAttr(String attrCode) {
    return !nonActionLogAttrs.contains(attrCode);
  }

  @Override
  public Map<String, String> getRootProps() {
    return rootProps;
  }

  @Override
  public String getRootProp(String key) {
    return rootProps.get(key);
  }

  @Override
  public Collection<JPAttr> getAttrs() {
    return attrs.values();
  }

  @Override
  public JPAttr getAttr(String code) {
    return attrs.get(code);
  }

  @Override
  public Collection<JPAttr> getAttrs(JPType jpType) {
    if (jpType == null) {
      return Collections.emptyList();
    }
    Collection<JPAttr> result = typedAttrs.get(jpType);
    if (result == null) {
      result = attrs.values().stream()
          .filter(x -> x.getType() == jpType)
          .toList();
      typedAttrs.put(jpType, result);
    }
    return result;
  }

  @Override
  public JPAttr getPrimaryKeyAttr() {
    return primaryKeyAttr;
  }

  @Override
  public boolean isImmutable() {
    return immutable;
  }

  @Override
  public String toString() {
    return "JPClass{" +
        "code='" + code + '\'' +
        ", guid='" + guid + '\'' +
        ", name='" + name + '\'' +
        ", shortName='" + shortName + '\'' +
        ", name='" + description + '\'' +
        ", qName='" + qName + '\'' +
        (tags.isEmpty() ? "" : ", tags='" + tags + '\'') +
        (rootProps.isEmpty() ? "" : ", rootProps='" + rootProps + '\'') +
        ", attrs=" + attrs +
        ", immutable = " + immutable +
        '}';
  }

  /**
   * Построитель JPClass
   *
   * @return Builder
   */
  public static Builder newBuilder() {
    return new Builder();
  }

  /**
   * Построитель JPClass
   */
  public static final class Builder {
    private String guid;
    private String code;
    private String name;
    private String shortName;
    private String description;
    private String qName;
    private Collection<String> tags;
    private String jpPackage;
    private boolean inner;
    private boolean actionLog;
    private Map<String, String> rootProps;
    private Collection<JPAttr> attrs;
    private boolean immutable = true;

    private Builder() {
    }

    /**
     * Создаем метаописание
     *
     * @return Метаописание
     */
    public JPClass build() {
      return new JPClassBean(guid, code, name, shortName, description, qName, tags,
          jpPackage, inner, actionLog, rootProps, attrs, immutable);
    }

    /**
     * Идентификатор/гуид класса
     *
     * @param guid Идентификатор/гуид класса
     * @return Builder
     */
    public Builder guid(String guid) {
      this.guid = guid;
      return this;
    }

    /**
     * Кодовое имя класса
     *
     * @param code Кодовое имя класса
     * @return Builder
     */
    public Builder code(String code) {
      this.code = code;
      return this;
    }

    /**
     * Название класса
     *
     * @param name Название класса
     * @return Название класса
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Короткое название класса
     *
     * @param shortName Короткое название класса
     * @return Короткое название класса
     */
    public Builder shortName(String shortName) {
      this.shortName = shortName;
      return this;
    }

    /**
     * Описание класса
     *
     * @param description Описание класса
     * @return Builder
     */
    public Builder description(String description) {
      this.description = description;
      return this;
    }

    /**
     * Уникальный qName класса
     *
     * @param qName Уникальный qName класса
     * @return Builder
     */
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
     * Теги класса
     *
     * @param tags Теги класса
     * @return Builder
     */
    public Builder tags(String... tags) {
      if (tags.length > 0) {
        this.tags = Arrays.asList(tags);
      }
      return this;
    }

    /**
     * Кодовое имя пакета/группировки метаописания класса
     *
     * @param jpPackage Кодовое имя пакета/группировки метаописания класса
     * @return Builder
     */
    public Builder jpPackage(String jpPackage) {
      this.jpPackage = jpPackage;
      return this;
    }

    /**
     * Признак класса только для внутреннего доступа
     *
     * @param inner Признак класса только для внутреннего доступа
     * @return Builder
     */
    public Builder inner(boolean inner) {
      this.inner = inner;
      return this;
    }

    /**
     * Признак логирования действий над объектами (удаление/создание/изменение)
     *
     * @param actionLog Признак логирования действий над объектами (удаление/создание/изменение)
     * @return Builder
     */
    public Builder actionLog(boolean actionLog) {
      this.actionLog = actionLog;
      return this;
    }

    /**
     * Настройки корневого объекта
     *
     * @param rootProps Настройки корневого объекта
     * @return Builder
     */
    public Builder rootProps(Map<String, String> rootProps) {
      this.rootProps = rootProps;
      return this;
    }

    /**
     * Атрибуты класса
     *
     * @param attrs Атрибуты класса
     * @return Builder
     */
    public Builder attrs(Collection<JPAttr> attrs) {
      this.attrs = attrs;
      return this;
    }

    /**
     * Признак неизменяемой меты
     *
     * @param immutable Признак неизменяемой меты
     * @return Builder
     */
    public Builder immutable(boolean immutable) {
      this.immutable = immutable;
      return this;
    }
  }
}
