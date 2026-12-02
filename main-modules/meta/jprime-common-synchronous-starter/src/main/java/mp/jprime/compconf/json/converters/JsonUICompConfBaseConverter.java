package mp.jprime.compconf.json.converters;

import mp.jprime.json.beans.JsonExpr;
import mp.jprime.meta.JPProperty;
import mp.jprime.meta.json.beans.JsonJPProperty;
import mp.jprime.compconf.JpCompConfSettings;
import mp.jprime.compconf.JpCompConfSettingsInfo;
import mp.jprime.compconf.json.beans.JsonCompConfSettings;
import mp.jprime.compconf.json.beans.JsonCompConfSettingsInfo;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Сервис конвертации настроек конфигуратора компонент: API-бин в REST-JSON и обратно
 */
public abstract class JsonUICompConfBaseConverter {

  /**
   * Конвертация {@link JpCompConfSettingsInfo} -> {@link JsonCompConfSettingsInfo}
   */
  public JsonCompConfSettingsInfo toJson(JpCompConfSettingsInfo bean) {
    if (bean == null) {
      return null;
    }

    JsonCompConfSettingsInfo result = new JsonCompConfSettingsInfo();
    result.setCode(bean.getCode());
    result.setTitle(bean.getTitle());
    return result;
  }

  /**
   * Конвертация {@link JpCompConfSettings} -> {@link JsonCompConfSettings}
   */
  public JsonCompConfSettings toJson(JpCompConfSettings bean) {
    if (bean == null) {
      return null;
    }
    JsonCompConfSettings result = new JsonCompConfSettings();
    fill(result, bean);
    return result;
  }

  /**
   * Конвертация {@link JpCompConfSettings} -> {@link JsonCompConfSettings}
   */
  protected void fill(JsonCompConfSettings result, JpCompConfSettings bean) {
    JpCompConfSettings.TitleSettings titleSettings = bean.getTitleSettings();
    JpCompConfSettings.PanelSettings panelSettings = bean.getPanelSettings();
    List<JpCompConfSettings.Node> nodes = bean.getNodes();
    List<JPProperty> fields = bean.getFields();
    List<JpCompConfSettings.UniqueSettings> uniqueSettings = bean.getUniqueSettings();
    List<JpCompConfSettings.EnumNameSettings> enumNameSettings = bean.getEnumNameSettings();
    List<JpCompConfSettings.FormulaSettings> formulaSettings = bean.getFormulaSettings();

    result.setCode(bean.getCode());
    result.setTitle(bean.getTitle());
    result.setTitleSettings(toJson(titleSettings));
    result.setPanelSettings(toJson(panelSettings));
    result.setNodes(
        nodes == null || nodes.isEmpty() ? null : nodes.stream()
            .map(this::toJson)
            .filter(Objects::nonNull)
            .toList()
    );
    result.setFields(
        fields == null || fields.isEmpty() ? null : fields.stream()
            .map(JsonJPProperty::toJson)
            .filter(Objects::nonNull)
            .toList()
    );
    result.setUniqueSettings(
        uniqueSettings == null || uniqueSettings.isEmpty() ? null : uniqueSettings.stream()
            .map(this::toJson)
            .filter(Objects::nonNull)
            .toList()
    );
    result.setEnumNameSettings(
        enumNameSettings == null || enumNameSettings.isEmpty() ? null : enumNameSettings.stream()
            .map(this::toJson)
            .filter(Objects::nonNull)
            .toList()
    );
    result.setFormulaSettings(
        formulaSettings == null || formulaSettings.isEmpty() ? null : formulaSettings.stream()
            .map(this::toJson)
            .filter(Objects::nonNull)
            .toList()
    );
  }

  /**
   * Конвертация {@link JsonCompConfSettings} -> {@link JpCompConfSettings}
   */
  public JpCompConfSettings toBean(JsonCompConfSettings json) {
    if (json == null) {
      return null;
    }
    return toBean(json.getCode(), json.getTitle(), json);
  }
  /**
   * Конвертация {@link JsonCompConfSettings} -> {@link JpCompConfSettings}
   */
  public JpCompConfSettings toBean(UUID code, String title, JsonCompConfSettings json) {
    if (json == null) {
      return null;
    }
    JsonCompConfSettings.TitleSettings titleSettings = json.getTitleSettings();
    JsonCompConfSettings.PanelSettings panelSettings = json.getPanelSettings();
    List<JsonCompConfSettings.Node> nodes = json.getNodes();
    List<JsonJPProperty> fields = json.getFields();
    List<JsonCompConfSettings.UniqueSettings> uniqueSettings = json.getUniqueSettings();
    List<JsonCompConfSettings.EnumNameSettings> enumNameSettings = json.getEnumNameSettings();
    List<JsonCompConfSettings.FormulaSettings> formulaSettings = json.getFormulaSettings();

    return JpCompConfSettings.of(code, title,
        titleSettings == null ? null :
            JpCompConfSettings.ofTitleSettings(
                titleSettings.getZone1Field(),
                titleSettings.getZone1(),
                titleSettings.getZone2Field(),
                titleSettings.getZone2()
            ),
        panelSettings == null ? null :
            JpCompConfSettings.ofPanelSettings(
                panelSettings.getPrimary() != null ? panelSettings.getPrimary().getTitle() : null,
                panelSettings.getSecondary() != null ? panelSettings.getSecondary().getTitle() : null
            ),
        nodes == null || nodes.isEmpty() ? Collections.emptyList() : nodes.stream()
            .map(this::toBean)
            .filter(Objects::nonNull)
            .toList(),
        fields == null || fields.isEmpty() ? Collections.emptyList() : fields.stream()
            .map(JsonJPProperty::toJPProperty)
            .filter(Objects::nonNull)
            .toList(),
        uniqueSettings == null || uniqueSettings.isEmpty() ? Collections.emptyList() : uniqueSettings.stream()
            .map(this::toBean)
            .filter(Objects::nonNull)
            .toList(),
        enumNameSettings == null || enumNameSettings.isEmpty() ? Collections.emptyList() : enumNameSettings.stream()
            .map(this::toBean)
            .filter(Objects::nonNull)
            .toList(),
        formulaSettings == null || formulaSettings.isEmpty() ? Collections.emptyList() : formulaSettings.stream()
            .map(this::toBean)
            .filter(Objects::nonNull)
            .toList()
    );
  }

  private JpCompConfSettings.Node toBean(JsonCompConfSettings.Node json) {
    if (json == null) {
      return null;
    }
    List<JsonCompConfSettings.Node> nodes = json.getNodes();
    List<JsonCompConfSettings.Element> elements = json.getElements();
    return JpCompConfSettings.ofNode(json.getCode(), json.getTitle(),
        json.getView(), json.getSettings(),
        nodes == null || nodes.isEmpty() ? Collections.emptyList() : nodes.stream()
            .map(this::toBean)
            .filter(Objects::nonNull)
            .toList(),
        elements == null || elements.isEmpty() ? Collections.emptyList() : elements.stream()
            .map(this::toBean)
            .filter(Objects::nonNull)
            .toList(),
        JsonExpr.toFilter(json.getViewFilter())
    );
  }

  private JsonCompConfSettings.Node toJson(JpCompConfSettings.Node bean) {
    if (bean == null) {
      return null;
    }
    List<JpCompConfSettings.Node> nodes = bean.getNodes();
    List<JpCompConfSettings.Element> elements = bean.getElements();

    JsonCompConfSettings.Node result = new JsonCompConfSettings.Node();
    result.setCode(bean.getCode());
    result.setTitle(bean.getTitle());
    result.setView(bean.getView());
    result.setSettings(bean.getSettings());
    result.setNodes(
        nodes == null || nodes.isEmpty() ? null : nodes.stream()
            .map(this::toJson)
            .filter(Objects::nonNull)
            .toList()
    );
    result.setElements(
        elements == null || elements.isEmpty() ? null : elements.stream()
            .map(this::toJson)
            .filter(Objects::nonNull)
            .toList()
    );
    result.setViewFilter(JsonExpr.toJson(bean.getViewFilter()));
    return result;
  }

  private JpCompConfSettings.Element toBean(JsonCompConfSettings.Element json) {
    if (json == null) {
      return null;
    }
    return JpCompConfSettings.ofElement(
        json.getType(), json.getView(), json.getSettings(),
        JsonExpr.toFilter(json.getViewFilter())
    );
  }

  private JsonCompConfSettings.Element toJson(JpCompConfSettings.Element bean) {
    if (bean == null) {
      return null;
    }
    JsonCompConfSettings.Element result = new JsonCompConfSettings.Element();
    result.setType(bean.getType());
    result.setView(bean.getView());
    result.setSettings(bean.getSettings());
    result.setViewFilter(JsonExpr.toJson(bean.getViewFilter()));
    return result;
  }

  private JsonCompConfSettings.TitleSettings toJson(JpCompConfSettings.TitleSettings bean) {
    if (bean == null) {
      return null;
    }
    JsonCompConfSettings.TitleSettings result = new JsonCompConfSettings.TitleSettings();
    result.setZone1Field(bean.getZone1Field());
    result.setZone1(bean.getZone1());
    result.setZone2Field(bean.getZone2Field());
    result.setZone2(bean.getZone2());
    return result;
  }

  private JsonCompConfSettings.PanelSettings toJson(JpCompConfSettings.PanelSettings bean) {
    if (bean == null) {
      return null;
    }
    JpCompConfSettings.PanelSettings.Settings primary = bean.getPrimary();
    JpCompConfSettings.PanelSettings.Settings secondary = bean.getSecondary();

    JsonCompConfSettings.PanelSettings result = new JsonCompConfSettings.PanelSettings();
    if (primary != null) {
      JsonCompConfSettings.PanelSettings.Settings s = new JsonCompConfSettings.PanelSettings.Settings();
      s.setTitle(primary.getTitle());

      result.setPrimary(s);
    }

    if (secondary != null) {
      JsonCompConfSettings.PanelSettings.Settings s = new JsonCompConfSettings.PanelSettings.Settings();
      s.setTitle(secondary.getTitle());

      result.setSecondary(s);
    }
    return result;
  }

  private JpCompConfSettings.UniqueSettings toBean(JsonCompConfSettings.UniqueSettings json) {
    if (json == null) {
      return null;
    }
    return JpCompConfSettings.ofUniqueSettings(json.getField(), json.getKit());
  }

  private JsonCompConfSettings.UniqueSettings toJson(JpCompConfSettings.UniqueSettings bean) {
    if (bean == null) {
      return null;
    }
    JsonCompConfSettings.UniqueSettings result = new JsonCompConfSettings.UniqueSettings();
    result.setField(bean.getField());
    result.setKit(bean.getKit());
    return result;
  }

  private JpCompConfSettings.EnumNameSettings toBean(JsonCompConfSettings.EnumNameSettings json) {
    if (json == null) {
      return null;
    }
    return JpCompConfSettings.ofEnumNameSettings(json.getField(), json.getProp(), json.getAttrs(), json.getName());
  }

  private JsonCompConfSettings.EnumNameSettings toJson(JpCompConfSettings.EnumNameSettings bean) {
    if (bean == null) {
      return null;
    }
    JsonCompConfSettings.EnumNameSettings result = new JsonCompConfSettings.EnumNameSettings();
    result.setField(bean.getField());
    result.setProp(bean.getProp());
    result.setAttrs(bean.getAttrs());
    result.setName(bean.getName());
    return result;
  }

  private JpCompConfSettings.FormulaSettings toBean(JsonCompConfSettings.FormulaSettings json) {
    if (json == null) {
      return null;
    }
    return JpCompConfSettings.ofFormulaSettings(json.getField(), json.getProp(), json.getFormula());
  }

  private JsonCompConfSettings.FormulaSettings toJson(JpCompConfSettings.FormulaSettings bean) {
    if (bean == null) {
      return null;
    }
    JsonCompConfSettings.FormulaSettings result = new JsonCompConfSettings.FormulaSettings();
    result.setField(bean.getField());
    result.setProp(bean.getProp());
    result.setFormula(bean.getFormula());
    return result;
  }
}
