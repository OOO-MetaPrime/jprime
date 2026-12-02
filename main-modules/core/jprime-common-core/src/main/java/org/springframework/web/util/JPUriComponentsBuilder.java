package org.springframework.web.util;

import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.server.ServerRequest;

import java.net.URI;

/**
 * Пришлось делать свою обертку, так как adaptFromForwardedHeaders в UriComponentsBuilder пакетной видимости
 */
public final class JPUriComponentsBuilder {

  /**
   * Create a new {@code UriComponents} object from the URI associated with
   * the given HttpRequest while also overlaying with values from the headers
   * "Forwarded" (<a href="https://tools.ietf.org/html/rfc7239">RFC 7239</a>),
   * or "X-Forwarded-Host", "X-Forwarded-Port", and "X-Forwarded-Proto" if
   * "Forwarded" is not found.
   *
   * @param request the source request
   * @return the URI components of the URI
   * @since 4.1.5
   */
  public static UriComponentsBuilder fromServerRequest(ServerRequest request) {
    return fromServerRequest(request, null);
  }

  /**
   * Create a new {@code UriComponents} object from the URI associated with
   * the given HttpRequest while also overlaying with values from the headers
   * "Forwarded" (<a href="https://tools.ietf.org/html/rfc7239">RFC 7239</a>),
   * or "X-Forwarded-Host", "X-Forwarded-Port", and "X-Forwarded-Proto" if
   * "Forwarded" is not found.
   *
   * @param request the source request
   * @return the URI components of the URI
   * @since 4.1.5
   */
  public static UriComponentsBuilder fromServerRequest(ServerRequest request, String path) {
    URI originalUri = request.uri();
    HttpHeaders headers = request.headers().asHttpHeaders();

    ForwardedHeaderUtils.ForwardedInfo info = headers.containsHeader("Forwarded")
        ? ForwardedHeaderUtils.parseStandardHeader(originalUri, headers)
        : ForwardedHeaderUtils.parseXForwardedHeaders(originalUri, headers);

    UriComponentsBuilder builder = info.uriComponentsBuilder();
    if (path != null) {
      String prefix = headers.getFirst("X-Forwarded-Prefix");
      builder.replacePath((prefix != null ? "/" + String.join("", prefix.split(",")) : "") + path);
    }
    return builder;
  }
}