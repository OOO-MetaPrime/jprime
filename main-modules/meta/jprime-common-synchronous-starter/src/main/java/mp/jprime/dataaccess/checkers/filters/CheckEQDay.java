package mp.jprime.dataaccess.checkers.filters;

import mp.jprime.dataaccess.checkers.JpNotContainsAction;
import mp.jprime.dataaccess.params.query.filters.attr.EQDay;
import mp.jprime.dataaccess.params.query.filters.attr.annotations.FilterLink;
import mp.jprime.lang.JPMap;
import mp.jprime.security.AuthInfo;

import java.time.LocalDate;

/**
 * День равен (Дата)
 */
@FilterLink(
    filterClass = EQDay.class
)
public class CheckEQDay extends CheckBaseFilter<EQDay> {

  @Override
  public boolean check(EQDay filter, JPMap data, AuthInfo auth, JpNotContainsAction action) {
    LocalDate filterValue = filter.getValue();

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
      return Boolean.TRUE;
    } else if (filterValue != null) {
      LocalDate parseAttrValue = parseTo(filterValue.getClass(), attrValue, auth);
      return parseAttrValue != null && parseAttrValue.equals(filterValue);
    }
    return Boolean.FALSE;
  }

}
