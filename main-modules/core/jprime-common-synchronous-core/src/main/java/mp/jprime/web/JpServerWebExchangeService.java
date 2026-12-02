package mp.jprime.web;

import org.springframework.web.server.ServerWebExchange;

import java.util.Map;

/**
 * Методы работы с ServerWebExchange
 */
public interface JpServerWebExchangeService {
  /**
   * Возвращает значения корневого объекта
   *
   * @return Список значений корневого объекта
   */
  Map<String, String> getRootObjectProps(ServerWebExchange swe);

  /**
   * Возвращает IP адрес клиента
   *
   * @return IP адрес клиента
   */
  String getRemoteHost(ServerWebExchange e);

  /**
   * Возвращает baseUrl
   *
   * @param e ServerWebExchange
   * @return baseUrl
   */
  String getBaseUrl(ServerWebExchange e);

  /**
   * Возвращает корректный X-Forwarded-For, добавив текущий
   *
   * @param e ServerWebExchange
   * @return X-Forwarded-For
   */
  String appendXForwardedFor(ServerWebExchange e);
}
