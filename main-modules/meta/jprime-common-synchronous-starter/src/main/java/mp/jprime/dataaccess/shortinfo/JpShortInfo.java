package mp.jprime.dataaccess.shortinfo;

import mp.jprime.compconf.JpCompConf;

/**
 * Короткие сведения об объекте
 */
public interface JpShortInfo {
  /**
   * Информация
   *
   * @return Информация
   */
  JpCompConf getInfo();
}
