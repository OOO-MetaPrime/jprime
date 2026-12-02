package mp.jprime.dataaccess.checkers.filters;

import mp.jprime.dataaccess.checkers.JpNotContainsAction;
import mp.jprime.dataaccess.params.query.filters.attr.annotations.FilterLink;
import mp.jprime.dataaccess.params.query.filters.attr.range.NEQRange;
import mp.jprime.lang.JPMap;
import mp.jprime.lang.JPRange;
import mp.jprime.lang.JPStringRange;
import mp.jprime.security.AuthInfo;

/**
 * Не равен период
 */
@FilterLink(
    filterClass = NEQRange.class
)
public class CheckNEQRange extends CheckBaseFilter<NEQRange> {
  @Override
  public boolean check(NEQRange filter,
                       JPMap data,
                       AuthInfo auth,
                       JpNotContainsAction action) {
    Object filterValue = filter.getValue();

    String attrCode = filter.getAttrCode();
    if (!data.containsKey(attrCode)) {
      if (JpNotContainsAction.FALSE == action) {
        return false;
      } else if (JpNotContainsAction.TRUE == action) {
        return true;
      }
    }
    Object attrValue = attrCode != null ? data.get(attrCode) : null;
    if (filterValue == null && attrValue == null) {
      return Boolean.FALSE;
    } else if (filterValue != null && attrValue != null) {
      Class<?> toClass = toClass(JPStringRange.class, attrValue, filterValue, JPRange.class);
      filterValue = parseTo(toClass, filterValue, auth);
      attrValue = parseTo(toClass, attrValue, auth);
      return filterValue != null && !filterValue.equals(attrValue);
    }
    return Boolean.FALSE;
  }
}
