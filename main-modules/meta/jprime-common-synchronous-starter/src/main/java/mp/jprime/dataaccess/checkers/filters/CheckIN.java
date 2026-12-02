package mp.jprime.dataaccess.checkers.filters;

import mp.jprime.dataaccess.checkers.JpNotContainsAction;
import mp.jprime.dataaccess.params.query.filters.attr.IN;
import mp.jprime.dataaccess.params.query.filters.attr.annotations.FilterLink;
import mp.jprime.lang.JPArray;
import mp.jprime.lang.JPMap;
import mp.jprime.security.AuthInfo;
import org.springframework.util.CollectionUtils;

import java.util.Collection;

/**
 * В указанном списке
 */
@FilterLink(
    filterClass = IN.class
)
public class CheckIN extends CheckBaseFilter<IN> {
  @Override
  public boolean check(IN filter, JPMap data, AuthInfo auth, JpNotContainsAction action) {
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
    Class valueClass = getValueClass(attrValue);
    if (valueClass == null) {
      return Boolean.FALSE;
    }

    ParsedCollection parsedCollection = parseToCollection(valueClass, filter.getValue(), auth);
    Collection filterValue = parsedCollection.values();
    if (filterValue == null || filterValue.isEmpty()) {
      return parsedCollection.emptyValuesIgnore();
    }
    if (attrValue instanceof Collection<?> aC) {
      return CollectionUtils.containsAny(aC, filterValue);
    } else if (attrValue instanceof JPArray<?> aA) {
      return CollectionUtils.containsAny(aA.toList(), filterValue);
    } else {
      return filterValue.contains(attrValue);
    }
  }
}