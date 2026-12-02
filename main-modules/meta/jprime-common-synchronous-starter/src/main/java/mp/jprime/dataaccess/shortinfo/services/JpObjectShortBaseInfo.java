package mp.jprime.dataaccess.shortinfo.services;

import mp.jprime.compconf.JpCompConfSettings;
import mp.jprime.compconf.json.beans.JsonCompConfSettings;
import mp.jprime.compconf.json.converters.JsonUICompConfConverter;
import mp.jprime.dataaccess.shortinfo.JpObjectShortInfo;
import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.json.services.JPJsonMapper;
import mp.jprime.parsers.ParserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStream;

/**
 * Базовая реализация JpObjectShortInfo
 */
public abstract class JpObjectShortBaseInfo implements JpObjectShortInfo {
  protected JPJsonMapper jsonMapper;
  protected ParserService parserService;
  private JsonUICompConfConverter converter;

  @Autowired
  private void setJsonMapper(JPJsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  @Autowired
  private void setParserService(ParserService parserService) {
    this.parserService = parserService;
  }

  @Autowired
  public void setConverter(JsonUICompConfConverter converter) {
    this.converter = converter;
  }

  protected JpCompConfSettings toCompConfSettings(Resource res) {
    try {
      try (InputStream is = res.getInputStream()) {
        return converter.toBean(jsonMapper.toObject(JsonCompConfSettings.class, is));
      }
    } catch (IOException e) {
      throw JPRuntimeException.wrapException(e);
    }
  }
}
