package mp.jprime.parsers.base;

import mp.jprime.json.beans.JsonStringRange;
import mp.jprime.json.services.JPObjectMapper;
import mp.jprime.lang.JPRange;
import mp.jprime.lang.JPStringRange;
import mp.jprime.parsers.BaseTypeParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * String -> JPStringRange
 */
@Service
public final class StringToJPStringRange extends BaseTypeParser<String, JPStringRange> {
  private final JPObjectMapper jpObjectMapper;

  private StringToJPStringRange(@Autowired  JPObjectMapper jpObjectMapper) {
    this.jpObjectMapper = jpObjectMapper;
  }

  @Override
  public JPStringRange parse(String value) {
    if (value == null || value.isEmpty()) {
      return null;
    }
    if (value.equals(JPRange.EMPTY)) {
      return JPStringRange.emptyRange();
    }

    if (value.strip().startsWith("{")) {
      JsonStringRange range = jpObjectMapper.toObject(JsonStringRange.class, value);
      return JPStringRange.create(range.getLower(), range.getUpper());
    }

    boolean lowerClose = value.charAt(0) == '[';
    boolean upperClose = value.charAt(value.length() - 1) == ']';
    int delim = value.indexOf(',');

    if (delim == -1) {
      throw new IllegalArgumentException("Cannot find comma character");
    }

    String lowerStr = value.substring(1, delim);
    String upperStr = value.substring(delim + 1, value.length() - 1);

    String lower = null;
    String upper = null;

    if (!(lowerStr.length() == 0 || lowerStr.endsWith(JPRange.INFINITY))) {
      lower = lowerStr;
    }

    if (!(upperStr.length() == 0 || upperStr.endsWith(JPRange.INFINITY))) {
      upper = upperStr;
    }

    return JPStringRange.create(lower, upper);
  }

  @Override
  public Class<String> getInputType() {
    return String.class;
  }

  @Override
  public Class<JPStringRange> getOutputType() {
    return JPStringRange.class;
  }
}
