package mp.jprime.web;

import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.json.services.JPJsonMapper;
import mp.jprime.xml.services.JPXmlMapper;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.ClientTlsStrategyBuilder;
import org.apache.hc.client5.http.ssl.HostnameVerificationPolicy;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.TlsSocketStrategy;
import org.apache.hc.core5.ssl.SSLContexts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.http.converter.xml.JacksonXmlHttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import javax.net.ssl.SSLContext;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * RestClient
 */
@Service
public final class JPRestTemplate {
  private static final int CONNECT_TIMEOUT = 10;
  private static final int READ_TIMEOUT = 20;
  private static final int MAX_CONN_TOTAL = 100;
  private static final int MAX_CONN_PER_ROUTE = 20;

  private final RestClient restClient;
  private final RestClient restExchangeClient;

  private JPRestTemplate(@Autowired JPJsonMapper jsonMapper,
                         @Autowired JPXmlMapper xmlMapper) {
    try {
      SSLContext sslContext = SSLContexts.custom()
          .loadTrustMaterial(null, (cert, authType) -> true)
          .build();

      TlsSocketStrategy tlsSocketStrategy = ClientTlsStrategyBuilder.create()
          .setSslContext(sslContext)
          .setHostVerificationPolicy(HostnameVerificationPolicy.CLIENT)
          .setHostnameVerifier(NoopHostnameVerifier.INSTANCE)
          .buildClassic();

      ConnectionConfig connConfig = ConnectionConfig.custom()
          .setConnectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
          .build();

      PoolingHttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
          .setTlsSocketStrategy(tlsSocketStrategy)
          .setDefaultConnectionConfig(connConfig)
          .setMaxConnTotal(MAX_CONN_TOTAL)
          .setMaxConnPerRoute(MAX_CONN_PER_ROUTE)
          .build();

      RequestConfig requestConfig = RequestConfig.custom()
          .setResponseTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
          .setConnectionRequestTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
          .build();

      CloseableHttpClient httpClient = HttpClients.custom()
          .setConnectionManager(connectionManager)
          .setDefaultRequestConfig(requestConfig)
          .build();

      HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);

      this.restClient = RestClient.builder()
          .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
          .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
          .configureMessageConverters(builder -> {
            builder.withStringConverter(new StringHttpMessageConverter(StandardCharsets.UTF_8));
            builder.withXmlConverter(new JacksonXmlHttpMessageConverter(xmlMapper.getObjectMapper()));
            builder.withJsonConverter(new JacksonJsonHttpMessageConverter(jsonMapper.getObjectMapper()));
          })
          .requestFactory(factory)
          .build();

      this.restExchangeClient = RestClient.builder()
          .requestFactory(factory)
          .build();
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  public RestClient getRestClient() {
    return restClient;
  }

  /**
   * Запрос на скачивание файла
   *
   * @param entity RequestEntity
   * @return ResponseEntity&lt;Resource&gt;
   */
  public ResponseEntity<Resource> exchange(RequestEntity<?> entity) {
    return send(restExchangeClient, entity.getUrl(), entity.getMethod(), entity.getHeaders(), entity.getBody(), Resource.class);
  }

  /**
   * Отправка запроса
   *
   * @param entity       RequestEntity
   * @param responseType тип ответа
   * @return ResponseEntity&lt;T&gt;
   */
  public <T> ResponseEntity<T> exchange(RequestEntity<?> entity, Class<T> responseType) {
    return send(restClient, entity.getUrl(), entity.getMethod(), entity.getHeaders(), entity.getBody(), responseType);
  }

  /**
   * Отправка запроса
   *
   * @param url          URL
   * @param method       метод запроса
   * @param entity       сущность запроса
   * @param responseType тип ответа
   * @return ResponseEntity&lt;T&gt;
   */
  public <T> ResponseEntity<T> exchange(String url, HttpMethod method, HttpEntity<?> entity, Class<T> responseType) {
    return send(restClient, URI.create(url), method, entity.getHeaders(), entity.getBody(), responseType);
  }

  /**
   * Отправка запроса
   *
   * @param url          URL
   * @param method       метод запроса
   * @param headers      заголовки запроса
   * @param responseType тип ответа
   * @return ResponseEntity&lt;T&gt;
   */
  public <T> ResponseEntity<T> exchange(String url, HttpMethod method, HttpHeaders headers, Class<T> responseType) {
    return send(restClient, URI.create(url), method, headers, null, responseType);
  }

  private <T> ResponseEntity<T> send(RestClient client,
                                     URI url,
                                     HttpMethod method,
                                     HttpHeaders headers,
                                     Object body,
                                     Class<T> responseType) {
    RestClient.RequestBodySpec spec = client.method(method).uri(url);
    if (headers != null) {
      spec.headers(h -> h.addAll(headers));
    }
    if (body != null) {
      spec.body(body);
    }
    return spec.retrieve().toEntity(responseType);
  }
}
