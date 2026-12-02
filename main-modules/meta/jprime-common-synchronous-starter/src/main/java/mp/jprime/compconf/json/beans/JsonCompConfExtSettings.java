package mp.jprime.compconf.json.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import mp.jprime.lang.JPJsonNode;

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
        "formulaSettings",
        "setValues",
        "values"
    }
)
public class JsonCompConfExtSettings extends JsonCompConfSettings {
  private boolean setValues;
  private JPJsonNode values;

  public boolean isSetValues() {
    return setValues;
  }

  public void setSetValues(boolean setValues) {
    this.setValues = setValues;
  }

  public JPJsonNode getValues() {
    return values;
  }

  public void setValues(JPJsonNode values) {
    this.values = values;
  }
}
