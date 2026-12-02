package mp.jprime.dataaccess.checkers.filters;

import mp.jprime.dataaccess.checkers.JpNotContainsAction;
import mp.jprime.dataaccess.params.query.filters.attr.Like;
import mp.jprime.dataaccess.params.query.filters.attr.annotations.FilterLink;
import mp.jprime.lang.JPMap;
import mp.jprime.security.AuthInfo;
import org.apache.commons.lang3.Strings;

/**
 * Содержит
 */
@FilterLink(
    filterClass = Like.class
)
public class CheckLike extends CheckBaseFilter<Like> {
  @Override
  public boolean check(Like filter, JPMap data, AuthInfo auth, JpNotContainsAction action) {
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
      return parseAttrValue != null && Strings.CI.contains(parseAttrValue, parseFilterValue);
    }
    return Boolean.FALSE;
  }
}
