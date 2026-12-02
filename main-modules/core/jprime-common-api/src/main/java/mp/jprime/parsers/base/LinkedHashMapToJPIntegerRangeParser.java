package mp.jprime.parsers.base;

import mp.jprime.json.beans.JsonIntegerRange;
import mp.jprime.json.services.JPJsonMapper;
import mp.jprime.lang.JPIntegerRange;
import mp.jprime.parsers.BaseTypeParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;

/**
 * {@link LinkedHashMap} -> {@link JPIntegerRange}
 */
@Service
public final class LinkedHashMapToJPIntegerRangeParser extends BaseTypeParser<LinkedHashMap, JPIntegerRange> {
  private static final Logger LOG = LoggerFactory.getLogger(LinkedHashMapToJPIntegerRangeParser.class);

  private final JPJsonMapper jsonMapper;

  private LinkedHashMapToJPIntegerRangeParser(
      @Autowired JPJsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  @Override
  public JPIntegerRange parse(LinkedHashMap value) {
    try {
      JsonIntegerRange json = jsonMapper.toObject(
          JsonIntegerRange.class,
          jsonMapper.toString(value)
      );
      return JPIntegerRange.create(
          json.getLower(),
          json.getUpper()
      );
    } catch (Exception e) {
      LOG.error(e.getMessage(), e);
    }
    return null;
  }

  @Override
  public Class<LinkedHashMap> getInputType() {
    return LinkedHashMap.class;
  }

  @Override
  public Class<JPIntegerRange> getOutputType() {
    return JPIntegerRange.class;
  }
}
