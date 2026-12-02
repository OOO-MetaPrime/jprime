package mp.jprime.compconf.beans;

import mp.jprime.compconf.JpCompConf;
import mp.jprime.lang.JPJsonNode;
import mp.jprime.compconf.JpCompConfSettings;

/**
 * Данные конфигуратора
 */
public final class JpCompConfBean implements JpCompConf {
  private final JpCompConfSettings settings;
  private final boolean setValues;
  private final JPJsonNode values;

  private JpCompConfBean(JpCompConfSettings settings, boolean setValues, JPJsonNode values) {
    this.settings = settings;
    this.setValues = setValues;
    this.values = values;
  }

  public static JpCompConf of(JpCompConfSettings settings, boolean setValues, JPJsonNode values) {
    return new JpCompConfBean(settings, setValues, values);
  }

  @Override
  public JpCompConfSettings getSettings() {
    return settings;
  }

  @Override
  public boolean isSetValues() {
    return setValues;
  }

  @Override
  public JPJsonNode getValues() {
    return values;
  }
}
