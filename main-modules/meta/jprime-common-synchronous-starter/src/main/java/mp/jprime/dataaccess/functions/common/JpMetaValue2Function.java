package mp.jprime.dataaccess.functions.common;

import mp.jprime.dataaccess.JPSyncObjectRepositoryService;
import mp.jprime.dataaccess.beans.JPObject;
import mp.jprime.dataaccess.functions.JPDataBaseFunction;
import mp.jprime.dataaccess.functions.JPDataFunctionParams;
import mp.jprime.dataaccess.functions.JPDataFunctionResult;
import mp.jprime.dataaccess.functions.beans.JPDataFunctionResultBean;
import mp.jprime.dataaccess.params.JPSelect;
import mp.jprime.dataaccess.params.query.Filter;
import mp.jprime.parsers.ParserService;
import mp.jprime.security.AuthInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Функция получения значения по мете c двумя условиями
 */
@Service
public final class JpMetaValue2Function extends JPDataBaseFunction<Object> {
  /**
   * Кодовое имя функции
   */
  private static final String CODE = "jpMetaValue2";

  /**
   * Шаблоны
   */
  public interface Template {
    // Значение функции
    String VALUE = "value";
  }

  /**
   * Аргументы
   */
  private interface Arg {
    // кодовое имя выбираемого атрибута
    String SELECT_ATTR = "selectAttr";
    // кодовое имя класса
    String JP_CLASS = "jpClass";
    // атрибут 1: кодовое имя
    String FILTER_ATTR_1 = "filterAttr1";
    // атрибут 1: значение
    String FILTER_VALUE_1 = "filterValue1";
    // атрибут 2: кодовое имя
    String FILTER_ATTR_2 = "filterAttr2";
    // атрибут 2: значение
    String FILTER_VALUE_2 = "filterValue2";
  }

  /**
   * Шаблоны для вызова функции
   */
  private static final Collection<String> TEMPLATES = Set.of(
      Template.VALUE
  );

  /**
   * Кодовые имена аргументов функции
   */
  private static final List<String> ARG_CODES = List.of(
      Arg.SELECT_ATTR,
      Arg.JP_CLASS,
      Arg.FILTER_ATTR_1,
      Arg.FILTER_VALUE_1,
      Arg.FILTER_ATTR_2,
      Arg.FILTER_VALUE_2
  );

  private final JPSyncObjectRepositoryService repo;
  private final ParserService parserService;

  private JpMetaValue2Function(@Autowired JPSyncObjectRepositoryService repo,
                               @Autowired ParserService parserService) {
    this.repo = repo;
    this.parserService = parserService;
  }

  @Override
  public String getCode() {
    return CODE;
  }

  @Override
  public Collection<String> getTemplates() {
    return TEMPLATES;
  }

  @Override
  protected List<String> getArgCodes() {
    return ARG_CODES;
  }

  @Override
  protected Map<JPDataFunctionParams, JPDataFunctionResult<Object>> compute(Collection<JPDataFunctionParams> params, AuthInfo auth) {
    Map<Key, Map<String, Map<String, Collection<JPDataFunctionParams>>>> cache = new HashMap<>();
    params.forEach(x -> {
      List<Object> args = x.getArgs();
      String selectAttr = parserService.toString(args.get(0));
      String jpClass = parserService.toString(args.get(1));
      String filter1Attr = parserService.toString(args.get(2));
      String filter1Value = parserService.toString(args.get(3));
      String filter2Attr = parserService.toString(args.get(4));
      String filter2Value = parserService.toString(args.get(5));
      if (StringUtils.isEmpty(selectAttr) ||
          StringUtils.isEmpty(jpClass) ||
          StringUtils.isEmpty(filter1Attr) ||
          StringUtils.isEmpty(filter2Attr) ||
          filter1Value == null ||
          filter2Value == null) {
        return;
      }
      Key key = new Key(selectAttr, jpClass, filter1Attr, filter2Attr);
      cache.computeIfAbsent(key, k -> new HashMap<>())
          .computeIfAbsent(filter1Value, k -> new HashMap<>())
          .computeIfAbsent(filter2Value, k -> new ArrayList<>())
          .add(x);
    });

    Map<JPDataFunctionParams, JPDataFunctionResult<Object>> result = new HashMap<>(params.size());
    for (var entry : cache.entrySet()) {
      Key key = entry.getKey();
      Map<String, Map<String, Collection<JPDataFunctionParams>>> values = entry.getValue();

      Collection<String> vals1 = values.keySet();
      Collection<String> vals2 = new HashSet<>();

      values.values().forEach(x -> vals2.addAll(x.keySet()));

      Collection<JPObject> list = repo.getList(
          JPSelect.from(key.jpClass())
              .attr(key.selectAttr())
              .attr(key.filter1Attr())
              .attr(key.filter2Attr())
              .where(
                  Filter.and(
                      Filter.attr(key.filter1Attr()).in(vals1),
                      Filter.attr(key.filter2Attr()).in(vals2)
                  )
              )
              .build()
      );


      Map<JPDataFunctionParams, Collection<JPDataFunctionResult<Object>>> resultCache = new HashMap<>(params.size());
      for (JPObject object : list) {
        String selectValue = parserService.toString(object.getAttrValue(key.selectAttr()));
        String filter1Value = parserService.toString(object.getAttrValue(key.filter1Attr()));
        String filter2Value = parserService.toString(object.getAttrValue(key.filter2Attr()));

        Map<String, Collection<JPDataFunctionParams>> subValues = values.get(filter1Value);
        Collection<JPDataFunctionParams> subParams = subValues != null ? subValues.get(filter2Value) : null;
        if (subParams == null || subParams.isEmpty()) {
          continue;
        }
        JPDataFunctionResult<Object> res = JPDataFunctionResultBean.of(selectValue);
        subParams.forEach(x ->
            resultCache
                .computeIfAbsent(x, k -> new ArrayList<>())
                .add(res)
        );
      }

      for (var resultEntry : resultCache.entrySet()) {
        Collection<JPDataFunctionResult<Object>> resultValues = resultEntry.getValue();
        if (resultValues != null && resultValues.size() == 1) {
          result.put(resultEntry.getKey(), resultValues.iterator().next());
        }
      }
    }
    return result;
  }

  private record Key(String selectAttr, String jpClass, String filter1Attr, String filter2Attr) {

  }
}
