package mp.jprime.dataaccess.checkers.filters;

import mp.jprime.dataaccess.checkers.JpNotContainsAction;
import mp.jprime.dataaccess.params.query.filters.attr.NotStartsWith;
import mp.jprime.dataaccess.params.query.filters.attr.annotations.FilterLink;
import mp.jprime.lang.JPMap;
import mp.jprime.security.AuthInfo;
import org.springframework.util.StringUtils;

/**
 * Не начинается С
 */
@FilterLink(
    filterClass = NotStartsWith.class
)
public class CheckNotStartsWith extends CheckBaseFilter<NotStartsWith> {
  @Override
  public boolean check(NotStartsWith filter, JPMap data, AuthInfo auth, JpNotContainsAction action) {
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
    if (attrValue != null) {
      String parseAttrValue = parseTo(String.class, attrValue, auth);
      String parseFilterValue = parseTo(String.class, filterValue, auth);
      return parseAttrValue != null && !StringUtils.startsWithIgnoreCase(parseAttrValue, parseFilterValue);
    }
    return Boolean.FALSE;
  }
}
