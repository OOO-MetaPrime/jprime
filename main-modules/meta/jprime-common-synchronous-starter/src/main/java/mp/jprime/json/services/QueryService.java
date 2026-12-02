package mp.jprime.json.services;

import mp.jprime.common.JPOrder;
import mp.jprime.common.JPOrderDirection;
import mp.jprime.dataaccess.Source;
import mp.jprime.dataaccess.beans.JPId;
import mp.jprime.dataaccess.beans.JPMutableData;
import mp.jprime.dataaccess.enums.*;
import mp.jprime.dataaccess.params.*;
import mp.jprime.dataaccess.params.query.Filter;
import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.json.beans.*;
import mp.jprime.lang.JPJsonNode;
import mp.jprime.security.AuthInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

/**
 * Сервис трансформации запросов и условий
 */
@Service
public class QueryService {
  private static final Predicate<String> ATTR_TRUE_PREDICATE = attrCode -> true;
  private static final Function<String, Predicate<String>> ATTR_TRUE_FILTER = classCode -> ATTR_TRUE_PREDICATE;
  private final JPJsonMapper jpJsonMapper;

  private QueryService(
      @Autowired JPJsonMapper jpJsonMapper
  ) {
    this.jpJsonMapper = jpJsonMapper;
  }

  /**
   * Максимальное количество в выборке по умолчанию
   */
  public static final int MAX_LIMIT = 50;

  private final Function<String, String> CLASS_MAP_FUNCTION = (classCode) -> classCode;
  private final BiFunction<String, String, String> REF_CLASS_FUNCTION = (classCode, refAttrCode) -> null;
  private final BiFunction<String, String, String> ATTR_MAP_FUNCTION = (classCode, attrCode) -> attrCode;

  /**
   * Создает описание выборки
   *
   * @param json Строка запроса
   * @return Описание выборки
   */
  public JsonSelect getQuery(String json) {
    if (json == null || json.isEmpty()) {
      return null;
    }
    return jpJsonMapper.toObject(JsonSelect.class, json);
  }

  /**
   * Создает описание выборки агрегации
   *
   * @param json Строка запроса
   * @return Описание выборки агрегации
   */
  public JsonAggrQuery getAggrQuery(String json) {
    if (json == null || json.isEmpty()) {
      return null;
    }
    return jpJsonMapper.toObject(JsonAggrQuery.class, json);
  }

  /**
   * Создает описание выборки
   *
   * @param query Query
   * @return Описание выборки
   */
  public String toString(JsonSelect query) {
    return jpJsonMapper.toString(query);
  }

  /**
   * Создает описание выборки агрегации
   *
   * @param query Query
   * @return Описание выборки агрегации
   */
  public String toString(JsonAggrQuery query) {
    return jpJsonMapper.toString(query);
  }

  /**
   * Создает описание выборки
   *
   * @param select JPSelect
   * @return Описание выборки
   */
  public String toString(JPSelect select) {
    return toString(getQuery(select));
  }

  /**
   * Создает описание выборки
   *
   * @param json Строка запроса
   * @return Описание выборки
   */
  public JPSelect.Builder getSelect(String json) {
    return getSelect(null, json, null);
  }

  /**
   * Создает описание выборки
   *
   * @param jpClassCode Метаописание класса
   * @param json        Строка запроса
   * @param auth        Данные аутентификации
   * @return Описание выборки
   */
  public JPSelect.Builder getSelect(String jpClassCode, String json, AuthInfo auth) {
    try {
      return getSelect(jpClassCode, getQuery(json), auth);
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Создает описание выборки
   *
   * @param jpClassCode Метаописание класса
   * @param query       Описание запроса
   * @param auth        Данные аутентификации
   * @return Описание выборки
   */
  public JPSelect.Builder getSelect(String jpClassCode, JsonSelect query, AuthInfo auth) {
    try {
      JPSelect.Builder builder = JPSelect
          .from(jpClassCode)
          .offset(0)
          .auth(auth)
          .limit(MAX_LIMIT);
      if (query != null) {
        builder
            .offset(query.getOffset() != null ? query.getOffset() : 0)
            .totalCount(query.isTotalCount())
            .limit(query.getLimit() != null ? query.getLimit() : MAX_LIMIT);
        Collection<String> attrs = query.getAttrs();
        if (attrs != null && !attrs.isEmpty()) {
          attrs.forEach(builder::attr);
        }
        Map<String, String> linkAttrs = query.getLinkAttrs();
        if (linkAttrs != null && !linkAttrs.isEmpty()) {
          linkAttrs.forEach((k, v) -> builder.attr(k, v != null && !v.isEmpty() ? v.split(",") : null));
        }
        JsonExpr filter = query.getFilter();
        if (filter != null) {
          builder.where(toFilter(filter));
        }
        Collection<JsonJPOrder> orders = query.getOrders();
        if (orders != null && !orders.isEmpty()) {
          orders.forEach(y -> appendOrderBy(builder, y));
        }
      }
      builder.useDefaultJpAttrs(Boolean.TRUE);
      return builder;
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Создает описание агрегации
   *
   * @param jpClassCode Метаописание класса
   * @param json        Строка запроса
   * @param auth        Данные аутентификации
   * @return Описание агрегации
   */
  public JPAggregate.Builder getAggregate(String jpClassCode, String json, AuthInfo auth) {
    try {
      return getAggregate(jpClassCode, getAggrQuery(json), auth);
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Создает описание агрегации
   *
   * @param jpClassCode Метаописание класса
   * @param query       Описание запроса
   * @param auth        Данные аутентификации
   * @return Описание агрегации
   */
  public JPAggregate.Builder getAggregate(String jpClassCode, JsonAggrQuery query, AuthInfo auth) {
    try {
      JPAggregate.Builder builder = JPAggregate
          .from(jpClassCode)
          .auth(auth);
      if (query != null) {
        Collection<JsonAggregate> aggrs = query.getAggrs();
        if (aggrs != null && !aggrs.isEmpty()) {
          aggrs.forEach(y -> appendAggr(builder, y));
        }
        JsonExpr filter = query.getFilter();
        if (filter != null) {
          builder.where(toFilter(filter));
        }
      }
      return builder;
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Учет агрегации
   *
   * @param builder Построитель JPAggregate
   * @param aggr    агрегация
   */
  private void appendAggr(JPAggregate.Builder builder, JsonAggregate aggr) {
    String alias = aggr.getAlias();
    String attr = aggr.getAttr();
    String oper = aggr.getOperator();
    AggregationOperator operator = oper != null ? AggregationOperator.getOperator(oper) : null;
    if (alias != null && attr != null && operator != null) {
      builder.aggr(alias, attr, operator);
    }
  }

  /**
   * Учет агрегации
   *
   * @param aggr         агрегация
   * @param classCode    Код класса
   * @param attrCodeFunc Логика маппинга атрибута
   * @return агрегация
   */
  private JsonAggregate toAggr(mp.jprime.dataaccess.params.query.Aggregate aggr,
                               String classCode,
                               BiFunction<String, String, String> attrCodeFunc) {
    String attr = aggr.getAttr();
    attr = attr != null ? attrCodeFunc.apply(classCode, attr) : null;
    String alias = aggr.getAlias();
    AggregationOperator oper = aggr.getOperator();
    if (alias != null && attr != null && oper != null) {
      JsonAggregate json = new JsonAggregate();
      json.setAlias(alias);
      json.setAttr(attr);
      json.setOperator(oper.getCode());
      return json;
    }
    return null;
  }

  /**
   * Создает описание выборки агрегации
   *
   * @param aggregate Описание запроса
   * @return Описание выборки
   */
  public JsonAggrQuery getAggrQuery(JPAggregate aggregate) {
    return getAggrQuery(aggregate, REF_CLASS_FUNCTION, ATTR_MAP_FUNCTION);
  }

  /**
   * Создает описание выборки агрегации
   *
   * @param aggregate        Описание запроса
   * @param refClassCodeFunc Логика маппинга класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание выборки
   */
  public JsonAggrQuery getAggrQuery(JPAggregate aggregate,
                                    BiFunction<String, String, String> refClassCodeFunc,
                                    BiFunction<String, String, String> attrCodeFunc) {
    String classCode = aggregate.getJpClass();

    JsonAggrQuery query = new JsonAggrQuery();
    Filter where = aggregate.getWhere();
    if (where != null) {
      query.setFilter(toExp(where, classCode, refClassCodeFunc, attrCodeFunc));
    }
    query.setAggrs(
        aggregate.getAggrs()
            .stream()
            .map(aggr -> toAggr(aggr, classCode, attrCodeFunc))
            .collect(Collectors.toList())
    );
    return query;
  }

  /**
   * Создает описание выборки
   *
   * @param select Описание запроса
   * @return Описание выборки
   */
  public JsonSelect getQuery(JPSelect select) {
    return getQuery(select, REF_CLASS_FUNCTION, ATTR_MAP_FUNCTION);
  }

  /**
   * Создает описание выборки
   *
   * @param select           Описание запроса
   * @param refClassCodeFunc Логика маппинга класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание выборки
   */
  public JsonSelect getQuery(JPSelect select,
                             BiFunction<String, String, String> refClassCodeFunc,
                             BiFunction<String, String, String> attrCodeFunc) {
    String classCode = select.getJpClass();

    JsonSelect query = new JsonSelect();
    query.setLimit(select.getLimit());
    query.setOffset(select.getOffset());
    query.setTotalCount(select.isTotalCount());
    query.setAttrs(
        select.getAttrs()
            .stream()
            .map(attrCode -> attrCodeFunc.apply(classCode, attrCode))
            .filter(Objects::nonNull)
            .collect(Collectors.toList())
    );
    query.setLinkAttrs(
        select.getAttrs()
            .stream()
            .collect(HashMap::new,
                (m, linkAttr) -> {
                  Collection<String> attrs = select.getLinkAttrs(linkAttr);
                  if (attrs != null && !attrs.isEmpty()) {
                    attrs = attrs.stream()
                        .map(attrCode -> attrCodeFunc.apply(refClassCodeFunc.apply(classCode, linkAttr), attrCode))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                    m.put(attrCodeFunc.apply(classCode, linkAttr), StringUtils.join(attrs, ","));
                  }
                },
                HashMap::putAll)
    );
    Filter where = select.getWhere();
    if (where != null) {
      query.setFilter(toExp(where, classCode, refClassCodeFunc, attrCodeFunc));
    }
    query.setOrders(
        select.getOrderBy()
            .stream()
            .map(order -> this.toOrder(order, classCode, attrCodeFunc))
            .filter(Objects::nonNull)
            .collect(Collectors.toList())
    );
    return query;
  }


  /**
   * Учет условия
   *
   * @param filter Условие
   * @return Expr Условие
   */
  public JsonExpr toExp(Filter filter) {
    return JsonExpr.toJson(filter);
  }

  /**
   * Учет условия
   *
   * @param filter           Условие
   * @param classCode        Кодовое имя класса
   * @param refClassCodeFunc Логика маппинга класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Expr Условие
   */
  public JsonExpr toExp(Filter filter,
                        String classCode,
                        BiFunction<String, String, String> refClassCodeFunc,
                        BiFunction<String, String, String> attrCodeFunc) {
    return JsonExpr.toJson(filter, classCode, refClassCodeFunc, attrCodeFunc);
  }

  /**
   * Учет сортировки
   *
   * @param order        сортировка
   * @param classCode    Код класса
   * @param attrCodeFunc Логика маппинга атрибута
   * @return сортировка
   */
  private JsonJPOrder toOrder(JPOrder order,
                              String classCode,
                              BiFunction<String, String, String> attrCodeFunc) {
    String attrName = attrCodeFunc.apply(classCode, order.getAttr());
    if (attrName == null) {
      return null;
    }
    if (order.getOrder() == JPOrderDirection.ASC) {
      return JsonJPOrder.asc(attrName);
    } else if (order.getOrder() == JPOrderDirection.DESC) {
      return JsonJPOrder.desc(attrName);
    }
    return null;
  }

  /**
   * Учет условия
   *
   * @param exp Условие
   * @return Filter Условие
   */
  public Filter toFilter(JsonExpr exp) {
    return JsonExpr.toFilter(exp);
  }

  /**
   * Учет условия
   *
   * @param json Строка с json
   * @return Filter условие
   */
  public Filter toFilter(String json) {
    if (json == null || json.isEmpty()) {
      return null;
    }
    return toFilter(jpJsonMapper.toObject(JsonExpr.class, json));
  }

  /**
   * Учет условия
   *
   * @param jsonNode Обёртка
   * @return Filter условие
   */
  public Filter toFilter(JPJsonNode jsonNode) {
    if (jsonNode == null) {
      return null;
    }
    return toFilter(jpJsonMapper.toObject(JsonExpr.class, jsonNode));
  }

  /**
   * Учет сортировки
   *
   * @param builder Построитель JPSelect
   * @param order   Условие сортировки
   */
  private void appendOrderBy(JPSelect.Builder builder, JsonJPOrder order) {
    if (order.getAsc() != null) {
      builder.orderBy(order.getAsc(), JPOrderDirection.ASC);
    } else if (order.getDesc() != null) {
      builder.orderBy(order.getDesc(), JPOrderDirection.DESC);
    }
  }

  /**
   * Создает описание данных
   *
   * @param json Строка запроса
   * @return Описание данных
   */
  public JsonObjectData getObjectData(String json) {
    return jpJsonMapper.toObject(JsonObjectData.class, json);
  }

  /**
   * Создает описание данных
   *
   * @param json Строка запроса
   * @return Описание данных
   */
  public JsonUpdate getUpdate(String json) {
    return jpJsonMapper.toObject(JsonUpdate.class, json);
  }

  /**
   * Создает описание данных
   *
   * @param json Строка запроса
   * @return Описание данных
   */
  public JsonIdentityData getIdentityData(String json) {
    return jpJsonMapper.toObject(JsonIdentityData.class, json);
  }

  /**
   * Создает описание данных
   *
   * @param json Строка запроса
   * @return Описание данных
   */
  public JsonIdentityData getDeleteData(String json) {
    return jpJsonMapper.toObject(JsonIdentityData.class, json);
  }

  /**
   * Создает описание данных
   *
   * @param data DeleteData
   * @return Описание данных
   */
  public String toString(JsonIdentityData data) {
    return jpJsonMapper.toString(data);
  }

  /**
   * Создает описание данных
   *
   * @param data ObjectData
   * @return Описание данных
   */
  public String toString(JsonUpdate data) {
    return jpJsonMapper.toString(data);
  }

  /**
   * Создает описание создания
   *
   * @param query Описание запроса
   * @param auth  Данные аутентификации
   * @return Описание создания
   */
  public JPCreate.Builder getCreate(JsonObjectData query, AuthInfo auth) {
    return getCreate(query, null, auth);
  }

  /**
   * Создает описание создания
   *
   * @param query  Описание запроса
   * @param source Источник данных
   * @param auth   Данные аутентификации
   * @return Описание создания
   */
  public JPCreate.Builder getCreate(JsonObjectData query, Source source, AuthInfo auth) {
    if (query == null) {
      return null;
    }
    try {
      JPCreate.Builder builder = JPCreate
          .create(query.getClassCode())
          .source(source)
          .auth(auth);
      Map<String, Object> data = query.getData();
      if (data != null && !data.isEmpty()) {
        data.forEach(builder::set);
      }
      Map<String, JsonObjectLinkedData> linkedData = query.getLinkedData();
      if (linkedData != null && !linkedData.isEmpty()) {
        linkedData.forEach((x, y) -> addWith(x, y, builder, source, auth));
      }
      return builder;
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Создает описание создания
   *
   * @param query      Описание запроса
   * @param attrFilter Фильтр атрибутов
   * @return Описание создания
   */
  private JsonObjectData toObjectData(JPCreate query, Function<String, Predicate<String>> attrFilter) {
    return toObjectData(query, attrFilter, CLASS_MAP_FUNCTION, REF_CLASS_FUNCTION, ATTR_MAP_FUNCTION);
  }

  /**
   * Создает описание создания
   *
   * @param query            Описание запроса
   * @param classCodeFunc    Логика маппинга класса
   * @param refClassCodeFunc Логика маппинга ссылочного класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание создания
   */
  private JsonObjectData toObjectData(JPCreate query,
                                      Function<String, String> classCodeFunc,
                                      BiFunction<String, String, String> refClassCodeFunc,
                                      BiFunction<String, String, String> attrCodeFunc) {
    return toObjectData(query, ATTR_TRUE_FILTER, classCodeFunc, refClassCodeFunc, attrCodeFunc);
  }

  /**
   * Создает описание создания
   *
   * @param query            Описание запроса
   * @param attrFilter       Фильтр атрибутов
   * @param classCodeFunc    Логика маппинга класса
   * @param refClassCodeFunc Логика маппинга ссылочного класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание создания
   */
  private JsonObjectData toObjectData(JPCreate query,
                                      Function<String, Predicate<String>> attrFilter,
                                      Function<String, String> classCodeFunc,
                                      BiFunction<String, String, String> refClassCodeFunc,
                                      BiFunction<String, String, String> attrCodeFunc) {
    if (query == null) {
      return null;
    }
    String fromClassCode = query.getJpClass();
    String toClassCode = classCodeFunc.apply(fromClassCode);

    JsonObjectData data = toJsonObjectData(query, attrFilter, fromClassCode, toClassCode, attrCodeFunc);

    Map<String, Collection<JPCreate>> linkedData = query.getLinkedData();
    if (linkedData != null && !linkedData.isEmpty()) {
      linkedData.forEach((x, y) -> {
        String attr = attrCodeFunc.apply(fromClassCode, x);
        if (attr != null) {
          addCreateWith(attr, attrFilter, classCodeFunc, refClassCodeFunc, attrCodeFunc, y, data);
        }
      });
    }
    return data;
  }

  private JsonObjectData toJsonObjectData(JPSave query,
                                          Function<String, Predicate<String>> attrFilter,
                                          String fromClassCode,
                                          String toClassCode,
                                          BiFunction<String, String, String> attrCodeFunc) {
    JsonObjectData data = new JsonObjectData();
    toFillData(query.getData(), fromClassCode, toClassCode, attrFilter, attrCodeFunc, data);
    return data;
  }

  private JsonUpdate toJsonUpdate(JPUpdate update, String fromClassCode, String toClassCode,
                                  Function<String, Predicate<String>> attrFilter, BiFunction<String, String, String> attrCodeFunc) {
    return toJsonUpdate(update.getData(), fromClassCode, toClassCode, attrFilter, attrCodeFunc);
  }

  private JsonUpdate toJsonUpdate(JPConditionalUpdate update, String fromClassCode, String toClassCode,
                                  Function<String, Predicate<String>> attrFilter, BiFunction<String, String, String> attrCodeFunc) {
    return toJsonUpdate(update.getData(), fromClassCode, toClassCode, attrFilter, attrCodeFunc);
  }

  private JsonUpdate toJsonUpdate(JPMutableData updateData,
                                  String fromClassCode,
                                  String toClassCode,
                                  Function<String, Predicate<String>> attrFilter,
                                  BiFunction<String, String, String> attrCodeFunc) {
    JsonUpdate data = new JsonUpdate();
    toFillData(updateData, fromClassCode, toClassCode, attrFilter, attrCodeFunc, data);
    return data;
  }

  private void toFillData(JPMutableData mutableData,
                          String fromClassCode,
                          String toClassCode,
                          Function<String, Predicate<String>> attrFilter,
                          BiFunction<String, String, String> attrCodeFunc,
                          JsonObjectData data) {
    data.setClassCode(toClassCode);
    Predicate<String> attrClassFilter = attrFilter.apply(fromClassCode);
    if (mutableData != null && !mutableData.isEmpty()) {
      mutableData.forEach((x, y) -> {
        if (attrClassFilter != null && !attrClassFilter.test(x)) {
          return;
        }
        String attr = attrCodeFunc.apply(fromClassCode, x);
        if (attr != null) {
          data.getData().put(attr, y);
        }
      });
    }
  }


  /**
   * Создает описание удаления
   *
   * @param query         Описание запроса
   * @param classCodeFunc Логика маппинга класса
   * @return Описание удаления
   */
  private JsonObjectData toObjectData(JPDelete query, Function<String, String> classCodeFunc) {
    if (query == null) {
      return null;
    }
    String classCode = classCodeFunc.apply(query.getJpId().getJpClass());

    JsonObjectData data = new JsonObjectData();
    data.setId(query.getJpId().getId());
    data.setClassCode(classCode);
    return data;
  }

  private void addCreateWith(String attrCode,
                             Function<String, Predicate<String>> attrFilter,
                             Function<String, String> classCodeFunc,
                             BiFunction<String, String, String> refClassCodeFunc,
                             BiFunction<String, String, String> attrCodeFunc,
                             Collection<JPCreate> creates,
                             JsonObjectData data) {
    if (data == null || attrCode == null || creates == null || creates.isEmpty()) {
      return;
    }
    JsonObjectLinkedData linked = data.getLinkedData().computeIfAbsent(attrCode, x -> new JsonObjectLinkedData());
    creates.forEach(x -> linked.getCreate().add(toObjectData(x, attrFilter, classCodeFunc, refClassCodeFunc, attrCodeFunc)));
  }

  private void addUpdateWith(String attrCode,
                             Function<String, Predicate<String>> attrFilter,
                             Function<String, String> classCodeFunc,
                             BiFunction<String, String, String> refClassCodeFunc,
                             BiFunction<String, String, String> attrCodeFunc,
                             Collection<JPUpdate> updates,
                             JsonObjectData data) {
    if (data == null || attrCode == null || updates == null || updates.isEmpty()) {
      return;
    }
    JsonObjectLinkedData linked = data.getLinkedData().computeIfAbsent(attrCode, x -> new JsonObjectLinkedData());
    updates.forEach(x -> linked.getUpdate().add(toJsonUpdate(x, attrFilter, classCodeFunc, refClassCodeFunc, attrCodeFunc)));
  }

  private void addDeleteWith(String attrCode,
                             Function<String, String> classCodeFunc,
                             Collection<JPDelete> deletes,
                             JsonObjectData data) {
    if (data == null || attrCode == null || deletes == null || deletes.isEmpty()) {
      return;
    }
    JsonObjectLinkedData linked = data.getLinkedData().computeIfAbsent(attrCode, x -> new JsonObjectLinkedData());
    deletes.stream()
        .filter(Objects::nonNull)
        .forEach(x -> linked.getDelete().add(toObjectData(x, classCodeFunc)));
  }

  /**
   * Создает описание создания
   *
   * @param json Строка запроса
   * @param auth Данные аутентификации
   * @return Описание создания
   */
  public JPCreate.Builder getCreate(String json, AuthInfo auth) {
    return getCreate(json, null, auth);
  }

  /**
   * Создает описание создания
   *
   * @param json   Строка запроса
   * @param source Источник данных
   * @param auth   Данные аутентификации
   * @return Описание создания
   */
  public JPCreate.Builder getCreate(String json, Source source, AuthInfo auth) {
    try {
      return getCreate(getObjectData(json), source, auth);
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Создает описание обновления
   *
   * @param json Строка запроса
   * @param auth Данные аутентификации
   * @return Описание обновления
   */
  public JPUpdate.Builder getUpdate(String json, AuthInfo auth) {
    return getUpdate(json, null, auth);
  }

  /**
   * Создает описание обновления
   *
   * @param json   Строка запроса
   * @param source Источник данных
   * @param auth   Данные аутентификации
   * @return Описание обновления
   */
  public JPUpdate.Builder getUpdate(String json, Source source, AuthInfo auth) {
    try {
      return getUpdate(getUpdate(json), source, auth);
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Создает описание удаления
   *
   * @param json Строка запроса
   * @param auth Данные аутентификации
   * @return Описание удаления
   */
  public JPDelete.Builder getDelete(String json, AuthInfo auth) {
    try {
      return getDelete(getDeleteData(json), auth);
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Создает описание удаления
   *
   * @param query Описание запроса
   * @param auth  Данные аутентификации
   * @return Описание удаления
   */
  public JPDelete.Builder getDelete(JsonIdentityData query, AuthInfo auth) {
    return getDelete(query, null, auth);
  }


  /**
   * Создает описание удаления
   *
   * @param query  Описание запроса
   * @param source Источник данных
   * @param auth   Данные аутентификации
   * @return Описание удаления
   */
  public JPDelete.Builder getDelete(JsonIdentityData query, Source source, AuthInfo auth) {
    if (query == null) {
      return null;
    }
    return JPDelete
        .delete(JPId.get(query.getClassCode(), query.getId()))
        .source(source)
        .auth(auth);
  }

  /**
   * Создает описание обновления
   *
   * @param update Описание запроса
   * @param auth   Данные аутентификации
   * @return Описание обновления
   */
  public JPUpdate.Builder getUpdate(JsonUpdate update, AuthInfo auth) {
    return getUpdate(update, null, auth);
  }

  /**
   * Создает описание обновления
   *
   * @param update Описание запроса
   * @param source Источник данных
   * @param auth   Данные аутентификации
   * @return Описание обновления
   */
  public JPUpdate.Builder getUpdate(JsonUpdate update, Source source, AuthInfo auth) {
    try {
      if (update == null) {
        return null;
      }
      if (update.getId() == null) {
        return null;
      }
      JPUpdate.Builder builder = JPUpdate
          .update(JPId.get(update.getClassCode(), update.getId()))
          .source(source)
          .auth(auth);
      Map<String, Object> data = update.getData();
      if (data != null && !data.isEmpty()) {
        data.forEach(builder::set);
      }
      Map<String, JsonObjectLinkedData> linkedData = update.getLinkedData();
      if (linkedData != null && !linkedData.isEmpty()) {
        linkedData.forEach((x, y) -> addWith(x, y, builder, source, auth));
      }
      JsonExpr filter = update.getFilter();
      if (filter != null) {
        builder.where(toFilter(filter));
      }
      return builder;
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }


  /**
   * Создает описание обновления
   *
   * @param query      Описание запроса
   * @param attrFilter Фильтр атрибутов
   * @return Описание обновления
   */
  private JsonUpdate toJsonUpdate(JPUpdate query, Function<String, Predicate<String>> attrFilter) {
    return toJsonUpdate(query, attrFilter, CLASS_MAP_FUNCTION, REF_CLASS_FUNCTION, ATTR_MAP_FUNCTION);
  }


  /**
   * Создает описание обновления
   *
   * @param query      Описание запроса
   * @param attrFilter Фильтр атрибутов
   * @return Описание обновления
   */
  private JsonUpdate toJsonUpdate(JPConditionalUpdate query, Function<String, Predicate<String>> attrFilter) {
    return toJsonUpdate(query, attrFilter, CLASS_MAP_FUNCTION, REF_CLASS_FUNCTION, ATTR_MAP_FUNCTION);
  }

  /**
   * Создает описание обновления
   *
   * @param update           Описание запроса
   * @param attrFilter       Фильтр атрибутов
   * @param classCodeFunc    Логика маппинга класса
   * @param refClassCodeFunc Логика маппинга класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание обновления
   */
  private JsonUpdate toJsonUpdate(JPUpdate update,
                                  Function<String, Predicate<String>> attrFilter,
                                  Function<String, String> classCodeFunc,
                                  BiFunction<String, String, String> refClassCodeFunc,
                                  BiFunction<String, String, String> attrCodeFunc) {
    if (update == null) {
      return null;
    }
    String classCode = update.getJpId().getJpClass();

    JsonUpdate data = toJsonUpdate(update, classCode, classCodeFunc.apply(update.getJpId().getJpClass()), attrFilter, attrCodeFunc);
    data.setId(update.getJpId().getId());

    Map<String, Collection<JPCreate>> linkedCreate = update.getLinkedCreate();
    if (linkedCreate != null && !linkedCreate.isEmpty()) {
      linkedCreate.forEach((x, y) -> addCreateWith(
          attrCodeFunc.apply(classCode, x),
          attrFilter,
          classCodeFunc,
          refClassCodeFunc,
          attrCodeFunc,
          y,
          data));
    }
    Map<String, Collection<JPUpdate>> linkedUpdate = update.getLinkedUpdate();
    if (linkedUpdate != null && !linkedUpdate.isEmpty()) {
      linkedUpdate.forEach((x, y) -> addUpdateWith(
          attrCodeFunc.apply(classCode, x),
          attrFilter,
          classCodeFunc,
          refClassCodeFunc,
          attrCodeFunc,
          y,
          data));
    }
    Map<String, Collection<JPDelete>> linkedDelete = update.getLinkedDelete();
    if (linkedDelete != null && !linkedDelete.isEmpty()) {
      linkedDelete.forEach((x, y) -> addDeleteWith(
          attrCodeFunc.apply(classCode, x),
          classCodeFunc,
          y,
          data));
    }
    Filter where = update.getWhere();
    if (where != null) {
      data.setFilter(toExp(where, classCode, refClassCodeFunc, attrCodeFunc));
    }
    return data;
  }

  /**
   * Создает описание обновления
   *
   * @param update           Описание запроса
   * @param classCodeFunc    Логика маппинга класса
   * @param refClassCodeFunc Логика маппинга класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание обновления
   */
  private JsonUpdate toJsonUpdate(JPConditionalUpdate update,
                                  Function<String, String> classCodeFunc,
                                  BiFunction<String, String, String> refClassCodeFunc,
                                  BiFunction<String, String, String> attrCodeFunc) {
    return toJsonUpdate(update, ATTR_TRUE_FILTER, classCodeFunc, refClassCodeFunc, attrCodeFunc);
  }

  /**
   * Создает описание обновления
   *
   * @param update           Описание запроса
   * @param attrFilter       Фильтр атрибутов
   * @param classCodeFunc    Логика маппинга класса
   * @param refClassCodeFunc Логика маппинга класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание обновления
   */
  private JsonUpdate toJsonUpdate(JPConditionalUpdate update,
                                  Function<String, Predicate<String>> attrFilter,
                                  Function<String, String> classCodeFunc,
                                  BiFunction<String, String, String> refClassCodeFunc,
                                  BiFunction<String, String, String> attrCodeFunc) {
    if (update == null) {
      return null;
    }
    String classCode = update.getJpClass();

    JsonUpdate data = toJsonUpdate(update, classCode, classCodeFunc.apply(classCode), attrFilter, attrCodeFunc);
    data.setId(null);

    Filter where = update.getWhere();
    if (where != null) {
      data.setFilter(toExp(where, classCode, refClassCodeFunc, attrCodeFunc));
    }
    return data;
  }

  /**
   * Создает описание удаления
   *
   * @param delete Описание запроса
   * @return Описание обновления
   */
  private JsonConditionalDelete toJsonConditionalDelete(JPConditionalDelete delete) {
    return toJsonConditionalDelete(delete, CLASS_MAP_FUNCTION, REF_CLASS_FUNCTION, ATTR_MAP_FUNCTION);
  }

  /**
   * Создает описание удаления
   *
   * @param delete           Описание запроса
   * @param classCodeFunc    Логика маппинга класса
   * @param refClassCodeFunc Логика маппинга класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание обновления
   */
  private JsonConditionalDelete toJsonConditionalDelete(JPConditionalDelete delete,
                                                        Function<String, String> classCodeFunc,
                                                        BiFunction<String, String, String> refClassCodeFunc,
                                                        BiFunction<String, String, String> attrCodeFunc) {
    return JsonConditionalDelete.of(
        classCodeFunc.apply(delete.getJpClass()),
        delete.getWhere() != null ? toExp(delete.getWhere(), delete.getJpClass(), refClassCodeFunc, attrCodeFunc) : null
    );
  }

  /**
   * Создает описание удаления
   *
   * @param query Описание запроса
   * @return Описание удаления
   */
  private JsonIdentityData toIdentityData(JPDelete query) {
    JsonIdentityData data = new JsonIdentityData();
    data.setId(query.getJpId().getId());
    data.setClassCode(query.getJpId().getJpClass());
    return data;
  }

  private void addWith(String attrName, JsonObjectLinkedData data, JPCreate.Builder builder,
                       Source source, AuthInfo auth) {
    if (data == null || attrName == null) {
      return;
    }
    Collection<JsonObjectData> creates = data.getCreate();
    if (creates != null && !creates.isEmpty()) {
      creates.stream()
          .filter(Objects::nonNull)
          .forEach(x -> builder.addWith(attrName, getCreate(x, source, auth).build()));
    }
  }

  private void addWith(String attrName, JsonObjectLinkedData data, JPUpdate.Builder builder,
                       Source source, AuthInfo auth) {
    if (data == null || attrName == null) {
      return;
    }
    Collection<JsonObjectData> creates = data.getCreate();
    if (creates != null && !creates.isEmpty()) {
      creates.stream()
          .filter(Objects::nonNull)
          .forEach(x -> builder.addWith(attrName, getCreate(x, source, auth).build()));
    }
    Collection<JsonUpdate> updates = data.getUpdate();
    if (updates != null && !updates.isEmpty()) {
      updates.stream()
          .filter(Objects::nonNull)
          .forEach(x -> builder.addWith(attrName, getUpdate(x, source, auth).build()));
    }
    Collection<JsonObjectData> deletes = data.getDelete();
    if (deletes != null && !deletes.isEmpty()) {
      deletes.stream()
          .filter(Objects::nonNull)
          .forEach(x -> builder.addWith(attrName, getDelete(x, source, auth).build()));
    }
  }

  /**
   * Создает описание запроса
   *
   * @param update     JPUpdate
   * @param attrFilter Фильтр атрибутов
   * @return Описание выборки
   */
  public String toString(JPUpdate update, Function<String, Predicate<String>> attrFilter) {
    return toString(toJsonUpdate(update, attrFilter));
  }

  /**
   * Создает описание запроса
   *
   * @param update     JPConditionalUpdate
   * @param attrFilter Фильтр атрибутов
   * @return Описание выборки
   */
  public String toString(JPConditionalUpdate update, Function<String, Predicate<String>> attrFilter) {
    return toString(toJsonUpdate(update, attrFilter));
  }

  /**
   * Создает описание запроса
   *
   * @param update           JPUpdate
   * @param classCodeFunc    Логика маппинга класса
   * @param refClassCodeFunc Логика маппинга ссылочного класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание выборки
   */
  public String toString(JPUpdate update,
                         Function<String, String> classCodeFunc,
                         BiFunction<String, String, String> refClassCodeFunc,
                         BiFunction<String, String, String> attrCodeFunc) {
    return toString(toJsonUpdate(update, ATTR_TRUE_FILTER, classCodeFunc, refClassCodeFunc, attrCodeFunc));
  }

  /**
   * Создает описание запроса
   *
   * @param update           JPConditionalUpdate
   * @param classCodeFunc    Логика маппинга класса
   * @param refClassCodeFunc Логика маппинга ссылочного класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание выборки
   */
  public String toString(JPConditionalUpdate update,
                         Function<String, String> classCodeFunc,
                         BiFunction<String, String, String> refClassCodeFunc,
                         BiFunction<String, String, String> attrCodeFunc) {
    return toString(toJsonUpdate(update, classCodeFunc, refClassCodeFunc, attrCodeFunc));
  }

  /**
   * Создает описание запроса
   *
   * @param create     JPCreate
   * @param attrFilter Фильтр атрибутов
   * @return Описание выборки
   */
  public String toString(JPCreate create, Function<String, Predicate<String>> attrFilter) {
    return toString(toObjectData(create, attrFilter));
  }

  /**
   * Создает описание запроса
   *
   * @param create           JPCreate
   * @param classCodeFunc    Логика маппинга класса
   * @param refClassCodeFunc Логика маппинга ссылочного класса
   * @param attrCodeFunc     Логика маппинга атрибута
   * @return Описание выборки
   */
  public String toString(JPCreate create,
                         Function<String, String> classCodeFunc,
                         BiFunction<String, String, String> refClassCodeFunc,
                         BiFunction<String, String, String> attrCodeFunc) {
    return toString(toObjectData(create, classCodeFunc, refClassCodeFunc, attrCodeFunc));
  }

  /**
   * Создает описание запроса
   *
   * @param delete JPDelete
   * @return Описание выборки
   */
  public String toString(JPDelete delete) {
    return toString(toIdentityData(delete));
  }

  /**
   * Создает описание запроса
   *
   * @param delete JPDelete
   * @return Описание выборки
   */
  public String toString(JPConditionalDelete delete) {
    return toString(toJsonConditionalDelete(delete));
  }

  public String toString(JPConditionalDelete delete,
                         Function<String, String> classCodeFunc,
                         BiFunction<String, String, String> refClassCodeFunc,
                         BiFunction<String, String, String> attrCodeFunc) {
    return toString(toJsonConditionalDelete(delete, classCodeFunc, refClassCodeFunc, attrCodeFunc));
  }
}