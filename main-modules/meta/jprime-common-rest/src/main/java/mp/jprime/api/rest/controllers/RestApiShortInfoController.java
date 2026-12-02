package mp.jprime.api.rest.controllers;

import mp.jprime.compconf.json.beans.JsonCompConfExtSettings;
import mp.jprime.compconf.json.converters.JsonUICompConfExtConverter;
import mp.jprime.dataaccess.Source;
import mp.jprime.dataaccess.shortinfo.JpObjectShortInfoService;
import mp.jprime.dataaccess.shortinfo.beans.JpObjectShortInfoParamsBean;
import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.json.beans.JsonIdentityData;
import mp.jprime.json.services.QueryService;
import mp.jprime.meta.JPClass;
import mp.jprime.meta.JPMetaFilter;
import mp.jprime.reactor.core.publisher.JPMono;
import mp.jprime.security.AuthInfo;
import mp.jprime.security.jwt.JWTService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/v1")
public class RestApiShortInfoController {
  private final QueryService queryService;
  private final JpObjectShortInfoService jpObjectShortInfoService;
  private final JsonUICompConfExtConverter converter;
  private final JWTService jwtService;
  private final JPMetaFilter jpMetaFilter;

  public RestApiShortInfoController(
      @Autowired QueryService queryService,
      @Autowired JpObjectShortInfoService jpObjectShortInfoService,
      @Autowired JsonUICompConfExtConverter converter,
      @Autowired JWTService jwtService,
      @Autowired JPMetaFilter jpMetaFilter) {
    this.queryService = queryService;
    this.jpObjectShortInfoService = jpObjectShortInfoService;
    this.converter = converter;
    this.jwtService = jwtService;
    this.jpMetaFilter = jpMetaFilter;
  }

  @ResponseBody
  @PostMapping(value = "/{code}/shortinfo", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize("hasAuthority(@JPRoleConst.getAuthAccess())")
  @ResponseStatus(HttpStatus.OK)
  public Mono<JsonCompConfExtSettings> getShortInfo(ServerWebExchange swe,
                                                    @PathVariable("code") String code,
                                                    @RequestBody String query) {
    AuthInfo auth = jwtService.getAuthInfo(swe);
    JPClass jpClass = jpMetaFilter.get(code, auth);
    if (jpClass == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    JsonIdentityData jsonIdentityData;
    try {
      jsonIdentityData = queryService.getIdentityData(query);
    } catch (JPRuntimeException e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }
    return JPMono.fromCallable(() -> jpObjectShortInfoService.getShortInfo(
            JpObjectShortInfoParamsBean.newBuilder(jpClass.getCode(), jsonIdentityData.getId())
                .auth(auth)
                .source(Source.USER)
                .build()
        ))
        .map(x -> converter.toJson(x.getInfo()));
  }
}
