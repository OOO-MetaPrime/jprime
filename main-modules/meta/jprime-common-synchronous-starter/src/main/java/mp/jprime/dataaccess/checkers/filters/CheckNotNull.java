package mp.jprime.dataaccess.checkers.filters;

import mp.jprime.dataaccess.checkers.JpNotContainsAction;
import mp.jprime.dataaccess.params.query.filters.attr.NotNull;
import mp.jprime.dataaccess.params.query.filters.attr.annotations.FilterLink;
import mp.jprime.lang.JPArray;
import mp.jprime.lang.JPMap;
import mp.jprime.security.AuthInfo;

import java.util.Collection;

/**
 * не Null
 */
@FilterLink(
    filterClass = NotNull.class
)
public class CheckNotNull extends CheckBaseFilter<NotNull> {
  @Override
  public boolean check(NotNull filter, JPMap data, AuthInfo auth, JpNotContainsAction action) {
    String attrCode = filter.getAttrCode();
    if (!data.containsKey(attrCode)) {
      if (JpNotContainsAction.FALSE == action) {
        return false;
      } else if (JpNotContainsAction.TRUE == action) {
        return true;
      }
    }
    Object attrValue = attrCode != null ? data.get(attrCode) : null;
    if (attrValue instanceof Collection<?> aC) {
      return !aC.isEmpty();
    } else if (attrValue instanceof JPArray<?> aA) {
      return !aA.isEmpty();
    } else if (attrValue != null) {
      return Boolean.TRUE;
    }
    return Boolean.FALSE;
  }
}
