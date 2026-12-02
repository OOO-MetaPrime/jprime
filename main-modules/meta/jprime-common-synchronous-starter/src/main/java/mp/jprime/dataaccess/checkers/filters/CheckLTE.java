package mp.jprime.dataaccess.checkers.filters;

import mp.jprime.dataaccess.checkers.JpNotContainsAction;
import mp.jprime.dataaccess.params.query.filters.attr.LTE;
import mp.jprime.dataaccess.params.query.filters.attr.annotations.FilterLink;
import mp.jprime.lang.JPMap;
import mp.jprime.security.AuthInfo;
import org.apache.commons.lang3.ObjectUtils;

/**
 * Меньше или равно
 */
@FilterLink(
    filterClass = LTE.class
)
public class CheckLTE extends CheckBaseFilter<LTE> {
  @Override
  public boolean check(LTE filter, JPMap data, AuthInfo auth, JpNotContainsAction action) {
    Object value = filter.getValue();

    String attrCode = filter.getAttrCode();
    if (!data.containsKey(attrCode)) {
      if (JpNotContainsAction.FALSE == action) {
        return false;
      } else if (JpNotContainsAction.TRUE == action) {
        return true;
      }
    }
    Object attrValue = attrCode != null ? data.get(attrCode) : null;
    if (attrValue == null) {
      return Boolean.FALSE;
    }
    return ObjectUtils.compare(
        (Comparable) attrValue,
        (Comparable) parseTo(attrValue.getClass(), value, auth)
    ) <= 0;
  }
}
