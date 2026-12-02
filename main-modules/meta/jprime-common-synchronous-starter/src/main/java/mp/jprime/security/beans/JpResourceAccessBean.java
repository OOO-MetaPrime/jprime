package mp.jprime.security.beans;

import mp.jprime.dataaccess.params.query.Filter;
import mp.jprime.security.JpResourceAccess;

/**
 * Доступ к ресурсу
 */
public final class JpResourceAccessBean implements JpResourceAccess {
  private final static JpResourceAccess FALSE_ACCESS = new JpResourceAccessBean(Boolean.FALSE, null);
  private final static JpResourceAccess TRUE_ACCESS = new JpResourceAccessBean(Boolean.TRUE, null);

  private final boolean access;
  private final Filter filter;

  private JpResourceAccessBean(boolean access, Filter filter) {
    this.access = access;
    this.filter = filter;
  }

  @Override
  public boolean isAccess() {
    return access;
  }

  @Override
  public Filter getFilter() {
    return filter;
  }

  public static JpResourceAccess from(boolean access) {
    return access ? TRUE_ACCESS : FALSE_ACCESS;
  }

  public static JpResourceAccess from(boolean access, Filter filter) {
    if (filter == null) {
      return from(access);
    } else {
      return new JpResourceAccessBean(access, filter);
    }
  }
}


