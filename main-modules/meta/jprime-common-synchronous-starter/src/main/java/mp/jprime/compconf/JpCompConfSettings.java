package mp.jprime.compconf;

import mp.jprime.dataaccess.params.query.Filter;
import mp.jprime.lang.JPJsonNode;
import mp.jprime.meta.JPProperty;

import java.util.List;
import java.util.UUID;

/**
 * Настройки конфигуратора компонента
 */
public interface JpCompConfSettings extends JpCompConfSettingsInfo {
  /**
   * Настройки заголовка
   *
   * @return Настройки заголовка
   */
  TitleSettings getTitleSettings();

  /**
   * Настройки панелей
   *
   * @return Настройки панелей
   */
  PanelSettings getPanelSettings();

  /**
   * Настройка дерева представлений и элементов
   *
   * @return Настройки дерева
   */
  List<Node> getNodes();

  /**
   * Список полей
   *
   * @return Список полей
   */
  List<JPProperty> getFields();

  /**
   * Настройки уникальности значений полей и свойств
   *
   * @return Настройки уникальности значений полей и свойств
   */
  List<UniqueSettings> getUniqueSettings();

  /**
   * Настройки заголовков enum
   *
   * @return Настройки заголовков enum
   */
  List<EnumNameSettings> getEnumNameSettings();

  /**
   * Настройки расчетных полей и свойств
   *
   * @return Настройки расчетных полей и свойств
   */
  List<FormulaSettings> getFormulaSettings();

  /**
   * Настройки заголовка
   */
  interface TitleSettings {
    /**
     * Корневой элемент первой зоны
     *
     * @return Код элемента
     */
    String getZone1Field();

    /**
     * Поля первой зоны
     *
     * @return Список кодов полей
     */
    List<String> getZone1();

    /**
     * Корневой элемент второй зоны
     *
     * @return Код элемента
     */
    String getZone2Field();

    /**
     * Поля второй зоны
     *
     * @return Список кодов полей
     */
    List<String> getZone2();
  }

  /**
   * Настройки панели
   */
  interface PanelSettings {
    /**
     * Левая панель
     *
     * @return Настройки
     */
    Settings getPrimary();

    /**
     * Правая панель
     *
     * @return Настройки
     */
    Settings getSecondary();

    /**
     * Настройка
     */
    interface Settings {
      /**
       * Название
       *
       * @return Название
       */
      String getTitle();
    }
  }

  /**
   * Настройка узла
   */
  interface Node {
    /**
     * Код узла
     *
     * @return Код
     */
    String getCode();

    /**
     * Название узла
     *
     * @return Название узла
     */
    String getTitle();

    /**
     * Представление узла
     *
     * @return Представление узла
     */
    String getView();

    /**
     * Настройки узла
     *
     * @return Настройки элеменузлата
     */
    JPJsonNode getSettings();

    /**
     * Вложенные узлы
     *
     * @return Вложенные узлы
     */
    List<Node> getNodes();

    /**
     * Настройки элементов
     *
     * @return Список элементов
     */
    List<Element> getElements();

    /**
     * Условие отображения
     *
     * @return Условие отображения
     */
    Filter getViewFilter();
  }

  /**
   * Настройка элемента
   */
  interface Element {
    /**
     * Код типа элемента
     *
     * @return Код типа
     */
    String getType();

    /**
     * Код представления
     *
     * @return Код представления
     */
    String getView();

    /**
     * Настройки элемента
     *
     * @return Настройки элемента
     */
    JPJsonNode getSettings();

    /**
     * Условие отображения
     *
     * @return Условие отображения
     */
    Filter getViewFilter();
  }

  /**
   * Настройки уникальности значений полей и свойств
   */
  interface UniqueSettings {
    /**
     * Поле, для свойств которого настраивается уникальность
     *
     * @return Код поля
     */
    String getField();

    /**
     * Список полей (или свойств при заполненом field) между которыми проверяется уникальность
     *
     * @return Список кодов полей
     */
    List<String> getKit();
  }

  /**
   * Настройки заголовков enum
   */
  interface EnumNameSettings {
    /**
     * Поле, для которого настраивается заголовок
     *
     * @return Код поля
     */
    String getField();

    /**
     * Свойство поля, для которого настраивается заголовок
     *
     * @return Код свойста
     */
    String getProp();

    /**
     * Атрибуты, участвующие в заголовке
     *
     * @return Список кодов полей атрибутов
     */
    List<String> getAttrs();

    /**
     * Шаблон заголовка
     *
     * @return Форма имени
     */
    String getName();
  }

  /**
   * Настройки расчетных полей и свойств
   */
  interface FormulaSettings {
    /**
     * Поле, для которого настраивается формула
     *
     * @return Код поля
     */
    String getField();

    /**
     * Свойство поля, для которого настраивается формула
     *
     * @return Код свойста
     */
    String getProp();

    /**
     * Параметризованная формула
     *
     * @return Параметризованная формула
     */
    String getFormula();
  }

  record JpCompConfSettingsRecord(UUID getCode, String getTitle,
                                  TitleSettings getTitleSettings, PanelSettings getPanelSettings,
                                  List<Node> getNodes, List<JPProperty> getFields,
                                  List<UniqueSettings> getUniqueSettings,
                                  List<EnumNameSettings> getEnumNameSettings,
                                  List<FormulaSettings> getFormulaSettings) implements JpCompConfSettings {

  }

  record PanelSettingsRecord(String getTitle) implements PanelSettings.Settings {

  }

  record TitleSettingsRecord(String getZone1Field, List<String> getZone1,
                             String getZone2Field, List<String> getZone2) implements TitleSettings {

  }

  record NodeRecord(String getCode, String getTitle, String getView, JPJsonNode getSettings,
                    List<Node> getNodes, List<Element> getElements, Filter getViewFilter) implements Node {

  }

  record ElementRecord(String getType, String getView, JPJsonNode getSettings,
                       Filter getViewFilter) implements Element {

  }

  record UniqueSettingsRecord(String getField, List<String> getKit) implements UniqueSettings {

  }

  record EnumNameSettingsRecord(String getField, String getProp, List<String> getAttrs,
                                String getName) implements EnumNameSettings {

  }

  record FormulaSettingsRecord(String getField, String getProp, String getFormula) implements FormulaSettings {

  }

  static JpCompConfSettings of(UUID code, String title, TitleSettings titleSettings, PanelSettings panelSettings,
                               List<Node> nodes, List<JPProperty> fields,
                               List<UniqueSettings> uniqueSettings, List<EnumNameSettings> enumNameSettings,
                               List<FormulaSettings> formulaSettings) {
    return new JpCompConfSettingsRecord(code, title, titleSettings, panelSettings, nodes, fields,
        uniqueSettings, enumNameSettings, formulaSettings);
  }

  static TitleSettings ofTitleSettings(String zone1Field, List<String> zone1,
                                       String zone2Field, List<String> zone2) {
    return new TitleSettingsRecord(zone1Field, zone1, zone2Field, zone2);
  }

  static PanelSettings ofPanelSettings(String primaryTitle, String secondaryTitle) {
    PanelSettings.Settings p = primaryTitle == null ? null : new PanelSettingsRecord(primaryTitle);
    PanelSettings.Settings s = secondaryTitle == null ? null : new PanelSettingsRecord(secondaryTitle);
    return new PanelSettings() {
      @Override
      public Settings getPrimary() {
        return p;
      }

      @Override
      public Settings getSecondary() {
        return s;
      }
    };
  }

  static Node ofNode(String code, String title, String view, JPJsonNode settings, List<Node> nodes, List<Element> elements, Filter viewFilter) {
    return new NodeRecord(code, title, view, settings, nodes, elements, viewFilter);
  }

  static Element ofElement(String type, String view, JPJsonNode settings, Filter viewFilter) {
    return new ElementRecord(type, view, settings, viewFilter);
  }

  static UniqueSettings ofUniqueSettings(String field, List<String> kit) {
    return new UniqueSettingsRecord(field, kit);
  }

  static EnumNameSettings ofEnumNameSettings(String field, String prop, List<String> attrs, String name) {
    return new EnumNameSettingsRecord(field, prop, attrs, name);
  }

  static FormulaSettings ofFormulaSettings(String field, String prop, String formula) {
    return new FormulaSettingsRecord(field, prop, formula);
  }
}
