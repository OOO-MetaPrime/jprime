package mp.jprime.dataaccess.shortinfo.beans;

import mp.jprime.compconf.JpCompConf;
import mp.jprime.compconf.JpCompConfSettings;
import mp.jprime.compconf.beans.JpCompConfBean;
import mp.jprime.dataaccess.shortinfo.JpShortInfo;
import mp.jprime.lang.JPJsonNode;

/**
 * Реализация JpShortInfo
 */
public final class JpShortInfoBean implements JpShortInfo {
  private final JpCompConf info;

  private JpShortInfoBean(JpCompConfSettings settings, JPJsonNode values) {
    this.info = JpCompConfBean.of(settings, true, values);
  }

  public static JpShortInfo of(JpCompConfSettings settings, JPJsonNode values) {
    return new JpShortInfoBean(settings, values);
  }

  @Override
  public JpCompConf getInfo() {
    return info;
  }
}
