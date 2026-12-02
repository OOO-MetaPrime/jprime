package mp.jprime.compconf.json.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import mp.jprime.json.beans.JsonExpr;
import mp.jprime.lang.JPJsonNode;
import mp.jprime.meta.json.beans.JsonJPProperty;

import java.util.List;
import java.util.UUID;

/**
 * Настройки конфигуратора компонента
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(
    {
        "code",
        "title",
        "titleSettings",
        "panelSettings",
        "nodes",
        "fields",
        "uniqueSettings",
        "enumNameSettings",
        "formulaSettings"
    }
)
public class JsonCompConfSettings {
  private UUID code;
  private String title;
  private TitleSettings titleSettings;
  private PanelSettings panelSettings;
  private List<Node> nodes;
  private List<JsonJPProperty> fields;
  private List<UniqueSettings> uniqueSettings;
  private List<EnumNameSettings> enumNameSettings;
  private List<FormulaSettings> formulaSettings;

  public JsonCompConfSettings() {
  }

  public UUID getCode() {
    return code;
  }

  public void setCode(UUID code) {
    this.code = code;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public TitleSettings getTitleSettings() {
    return titleSettings;
  }

  public void setTitleSettings(TitleSettings titleSettings) {
    this.titleSettings = titleSettings;
  }

  public PanelSettings getPanelSettings() {
    return panelSettings;
  }

  public void setPanelSettings(PanelSettings panelSettings) {
    this.panelSettings = panelSettings;
  }

  public List<Node> getNodes() {
    return nodes;
  }

  public void setNodes(List<Node> nodes) {
    this.nodes = nodes;
  }

  public List<JsonJPProperty> getFields() {
    return fields;
  }

  public void setFields(List<JsonJPProperty> fields) {
    this.fields = fields;
  }

  public List<UniqueSettings> getUniqueSettings() {
    return uniqueSettings;
  }

  public void setUniqueSettings(List<UniqueSettings> uniqueSettings) {
    this.uniqueSettings = uniqueSettings;
  }

  public List<EnumNameSettings> getEnumNameSettings() {
    return enumNameSettings;
  }

  public void setEnumNameSettings(List<EnumNameSettings> enumNameSettings) {
    this.enumNameSettings = enumNameSettings;
  }

  public List<FormulaSettings> getFormulaSettings() {
    return formulaSettings;
  }

  public void setFormulaSettings(List<FormulaSettings> formulaSettings) {
    this.formulaSettings = formulaSettings;
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonPropertyOrder(
      {
          "zone1Field",
          "zone1",
          "zone2Field",
          "zone2"
      }
  )
  public static class TitleSettings {
    private String zone1Field;
    private List<String> zone1;
    private String zone2Field;
    private List<String> zone2;

    public TitleSettings() {
    }

    public String getZone1Field() {
      return zone1Field;
    }

    public void setZone1Field(String zone1Field) {
      this.zone1Field = zone1Field;
    }

    public List<String> getZone1() {
      return zone1;
    }

    public void setZone1(List<String> zone1) {
      this.zone1 = zone1;
    }

    public String getZone2Field() {
      return zone2Field;
    }

    public void setZone2Field(String zone2Field) {
      this.zone2Field = zone2Field;
    }

    public List<String> getZone2() {
      return zone2;
    }

    public void setZone2(List<String> zone2) {
      this.zone2 = zone2;
    }
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonPropertyOrder(
      {
          "primary",
          "secondary"
      }
  )
  public static class PanelSettings {
    private Settings primary;
    private Settings secondary;

    public PanelSettings() {
    }

    public Settings getPrimary() {
      return primary;
    }

    public void setPrimary(Settings primary) {
      this.primary = primary;
    }

    public Settings getSecondary() {
      return secondary;
    }

    public void setSecondary(Settings secondary) {
      this.secondary = secondary;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonPropertyOrder(
        {
            "title"
        }
    )
    public static class Settings {
      private String title;

      public Settings() {
      }

      public String getTitle() {
        return title;
      }

      public void setTitle(String title) {
        this.title = title;
      }
    }
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonPropertyOrder(
      {
          "code",
          "title",
          "view",
          "settings",
          "nodes",
          "elements",
          "viewFilter",
      }
  )
  public static class Node {
    private String code;
    private String title;
    private String view;
    private JPJsonNode settings;
    private List<Node> nodes;
    private List<Element> elements;
    private JsonExpr viewFilter;

    public Node() {
    }

    public String getCode() {
      return code;
    }

    public void setCode(String code) {
      this.code = code;
    }

    public String getTitle() {
      return title;
    }

    public void setTitle(String title) {
      this.title = title;
    }

    public String getView() {
      return view;
    }

    public void setView(String view) {
      this.view = view;
    }

    public JPJsonNode getSettings() {
      return settings;
    }

    public void setSettings(JPJsonNode settings) {
      this.settings = settings;
    }

    public List<Node> getNodes() {
      return nodes;
    }

    public void setNodes(List<Node> nodes) {
      this.nodes = nodes;
    }

    public List<Element> getElements() {
      return elements;
    }

    public void setElements(List<Element> elements) {
      this.elements = elements;
    }

    public JsonExpr getViewFilter() {
      return viewFilter;
    }

    public void setViewFilter(JsonExpr viewFilter) {
      this.viewFilter = viewFilter;
    }
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonPropertyOrder(
      {
          "type",
          "view",
          "settings",
          "viewFilter",
      }
  )
  public static class Element {
    private String type;
    private String view;
    private JPJsonNode settings;
    private JsonExpr viewFilter;

    public Element() {
    }

    public String getType() {
      return type;
    }

    public void setType(String type) {
      this.type = type;
    }

    public String getView() {
      return view;
    }

    public void setView(String view) {
      this.view = view;
    }

    public JPJsonNode getSettings() {
      return settings;
    }

    public void setSettings(JPJsonNode settings) {
      this.settings = settings;
    }

    public JsonExpr getViewFilter() {
      return viewFilter;
    }

    public void setViewFilter(JsonExpr viewFilter) {
      this.viewFilter = viewFilter;
    }
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonPropertyOrder(
      {
          "field",
          "kit",
      }
  )
  public static class UniqueSettings {
    private String field;
    private List<String> kit;

    public String getField() {
      return field;
    }

    public void setField(String field) {
      this.field = field;
    }

    public List<String> getKit() {
      return kit;
    }

    public void setKit(List<String> kit) {
      this.kit = kit;
    }
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonPropertyOrder(
      {
          "field",
          "prop",
          "attrs",
          "name",
      }
  )
  public static class EnumNameSettings {
    private String field;
    private String prop;
    private List<String> attrs;
    private String name;

    public String getField() {
      return field;
    }

    public void setField(String field) {
      this.field = field;
    }

    public String getProp() {
      return prop;
    }

    public void setProp(String prop) {
      this.prop = prop;
    }

    public List<String> getAttrs() {
      return attrs;
    }

    public void setAttrs(List<String> attrs) {
      this.attrs = attrs;
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @JsonPropertyOrder(
      {
          "field",
          "prop",
          "formula",
      }
  )
  public static class FormulaSettings {
    private String field;
    private String prop;
    private String formula;

    public String getField() {
      return field;
    }

    public void setField(String field) {
      this.field = field;
    }

    public String getProp() {
      return prop;
    }

    public void setProp(String prop) {
      this.prop = prop;
    }

    public String getFormula() {
      return formula;
    }

    public void setFormula(String formula) {
      this.formula = formula;
    }
  }
}
