package mp.jprime.parsers.base;

import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.json.services.JPJsonMapper;
import mp.jprime.lang.JPJsonNode;
import mp.jprime.lang.JPJsonString;
import mp.jprime.parsers.BaseTypeParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * JsonString -> JPJsonNode
 */
@Service
public final class JsonStringToJPJsonNodeParser extends BaseTypeParser<JPJsonString, JPJsonNode> {
  private final JPJsonMapper jsonMapper;

  private JsonStringToJPJsonNodeParser(
      @Autowired JPJsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  @Override
  public JPJsonNode parse(JPJsonString value) {
    try {
      return value == null ? null : JPJsonNode.from(jsonMapper.getObjectMapper().readTree(value.toString()));
    } catch (Exception e) {
      throw new JPRuntimeException(e.getMessage(), e);
    }
  }

  @Override
  public Class<JPJsonString> getInputType() {
    return JPJsonString.class;
  }

  @Override
  public Class<JPJsonNode> getOutputType() {
    return JPJsonNode.class;
  }
}
