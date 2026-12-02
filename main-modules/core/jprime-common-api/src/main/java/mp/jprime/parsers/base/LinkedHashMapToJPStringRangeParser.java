package mp.jprime.parsers.base;

import mp.jprime.json.beans.JsonStringRange;
import mp.jprime.json.services.JPJsonMapper;
import mp.jprime.lang.JPStringRange;
import mp.jprime.parsers.BaseTypeParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;

/**
 * {@link LinkedHashMap} -> {@link JPStringRange}
 */
@Service
public final class LinkedHashMapToJPStringRangeParser extends BaseTypeParser<LinkedHashMap, JPStringRange> {
  private static final Logger LOG = LoggerFactory.getLogger(LinkedHashMapToJPStringRangeParser.class);

  private final JPJsonMapper jsonMapper;

  private LinkedHashMapToJPStringRangeParser(
      @Autowired JPJsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  @Override
  public JPStringRange parse(LinkedHashMap value) {
    try {
      JsonStringRange json = jsonMapper.toObject(
          JsonStringRange.class,
          jsonMapper.toString(value)
      );
      return JPStringRange.create(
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
  public Class<JPStringRange> getOutputType() {
    return JPStringRange.class;
  }
}
