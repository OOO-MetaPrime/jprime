package mp.jprime.parsers.base;

import mp.jprime.json.services.JPJsonMapper;
import mp.jprime.lang.JPStringArray;
import mp.jprime.parsers.BaseTypeParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;

import java.util.Collections;
import java.util.List;

/**
 * String -> JPStringArray
 */
@Service
public final class StringToJPStringArray extends BaseTypeParser<String, JPStringArray> {
  private final TypeReference<List<String>> TYPE_REF = new TypeReference<>() {};

  private final JPJsonMapper jsonMapper;

  private StringToJPStringArray(
      @Autowired JPJsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  public JPStringArray parse(String value) {
    if (value == null) {
      return null;
    }
    if (value.startsWith("[")) {
      List<String> values = jsonMapper.toObject(TYPE_REF, value);
      return values == null || values.isEmpty() ? null : JPStringArray.of(values);
    }
    return JPStringArray.of(Collections.singletonList(value));
  }

  public Class<String> getInputType() {
    return String.class;
  }

  public Class<JPStringArray> getOutputType() {
    return JPStringArray.class;
  }
}
