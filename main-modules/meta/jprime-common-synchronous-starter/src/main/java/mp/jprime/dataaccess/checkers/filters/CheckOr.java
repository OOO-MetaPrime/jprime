package mp.jprime.dataaccess.checkers.filters;

import mp.jprime.dataaccess.checkers.JpNotContainsAction;
import mp.jprime.dataaccess.params.query.Filter;
import mp.jprime.dataaccess.params.query.filters.Or;
import mp.jprime.dataaccess.params.query.filters.attr.annotations.FilterLink;
import mp.jprime.lang.JPMap;
import mp.jprime.security.AuthInfo;

import java.util.Collection;

/**
 * Объединение условий по ИЛИ
 */
@FilterLink(
    filterClass = Or.class
)
public class CheckOr extends CheckBaseFilter<Or> {
  @Override
  public boolean check(Or filter, JPMap data, AuthInfo auth, JpNotContainsAction action) {
    Collection<Filter> childs = filter.getFilters();
    if (childs == null || childs.isEmpty()) {
      return Boolean.TRUE;
    }
    boolean result = Boolean.FALSE;
    for (Filter child : childs) {
      result = result || getJpDataCheckService().check(child, data, auth, action);
    }
    return result;
  }
}
