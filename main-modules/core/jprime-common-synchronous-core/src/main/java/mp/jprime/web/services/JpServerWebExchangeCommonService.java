package mp.jprime.web.services;

import mp.jprime.web.JPHttpHeaders;
import mp.jprime.web.JpServerWebExchangeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebExchange;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Методы работы с ServerWebExchange
 */
@Service
public final class JpServerWebExchangeCommonService implements JpServerWebExchangeService {
  @Override
  public Map<String, String> getRootObjectProps(ServerWebExchange swe) {
    if (swe == null) {
      return Collections.emptyMap();
    }
    String prefix = JPHttpHeaders.Prefix.X_JPRIME_ROOT_OBJECT_PROPERTY;
    Map<String, String> result = null;
    for (var entry : swe.getRequest().getHeaders().headerSet()) {
      String name = entry.getKey();
      if (name.regionMatches(true, 0, prefix, 0, prefix.length())) {
        String property = name.substring(prefix.length());
        if (result == null) {
          result = new HashMap<>();
        }
        result.put(property, String.join(",", entry.getValue()));
      }
    }

    return result != null ? result : Collections.emptyMap();
  }

  @Override
  public String getRemoteHost(ServerWebExchange e) {
    String remoteHost = getHostAddress(e);
    String xFor = getXForwardedFor(e);
    return xFor != null ? xFor : remoteHost;
  }

  @Override
  public String getBaseUrl(ServerWebExchange e) {
    ServerHttpRequest r = e == null ? null : e.getRequest();
    URI uri = r == null ? null : r.getURI();
    if (uri == null) {
      return null;
    }
    HttpHeaders httpHeaders = r.getHeaders();

    String xAPIScheme = httpHeaders.getFirst("X-Forwarded-APIService-Proto");
    String xScheme = httpHeaders.getFirst("X-Forwarded-Proto");
    String xHost = httpHeaders.getFirst("X-Forwarded-Host");
    String prefix = httpHeaders.getFirst("X-Forwarded-Prefix");

    String scheme = xAPIScheme != null ? xAPIScheme : (xScheme != null ? xScheme : uri.getScheme());
    String host = (xHost != null ? xHost : uri.getAuthority());
    return (scheme != null ? scheme + "://" : "") +
        (host != null ? host : "") +
        (prefix != null ? prefix : "");
  }

  @Override
  public String appendXForwardedFor(ServerWebExchange e) {
    String remoteHost = getHostAddress(e);
    String xFor = getXForwardedFor(e);
    if (remoteHost == null) {
      return xFor;
    }
    return (xFor != null ? xFor + "," : "") + remoteHost;
  }

  private String getHostAddress(ServerWebExchange e) {
    ServerHttpRequest r = e == null ? null : e.getRequest();
    if (r == null) {
      return null;
    }
    InetSocketAddress isa = r.getRemoteAddress();
    InetAddress ia = isa != null ? isa.getAddress() : null;
    return ia != null ? ia.getHostAddress() : null;
  }

  private String getXForwardedFor(ServerWebExchange e) {
    ServerHttpRequest r = e == null ? null : e.getRequest();
    if (r == null) {
      return null;
    }
    HttpHeaders httpHeaders = r.getHeaders();
    return httpHeaders.getFirst(JPHttpHeaders.X_FORWARDED_FOR);
  }
}
