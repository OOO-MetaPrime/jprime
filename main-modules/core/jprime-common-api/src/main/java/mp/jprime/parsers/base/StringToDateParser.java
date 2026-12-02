package mp.jprime.parsers.base;

import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.parsers.BaseTypeParser;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

import static mp.jprime.formats.DateFormat.ISO8601;

/**
 * String -> Date
 */
@Service
public final class StringToDateParser extends BaseTypeParser<String, Date> {
  @Override
  public Date parse(String value) {
    try {
      return value == null || value.isEmpty() ? null : new SimpleDateFormat(ISO8601).parse(value.strip());
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e.getMessage(), e, JPRuntimeException.class);
    }
  }

  @Override
  public Class<String> getInputType() {
    return String.class;
  }

  @Override
  public Class<Date> getOutputType() {
    return Date.class;
  }
}
