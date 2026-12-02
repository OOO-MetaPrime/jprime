package mp.jprime.parsers.services;

import mp.jprime.parsers.ParserService;
import mp.jprime.parsers.TypeParser;
import mp.jprime.parsers.exceptions.JPParseException;
import mp.jprime.parsers.exceptions.JPParserNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Реализация парсера типов
 */
@Service
public final class ParserCommonService implements ParserService {
  private final Map<Class<?>, Map<Class<?>, TypeParser<?, ?>>> parsers = new HashMap<>();

  private ParserCommonService(
      @Autowired(required = false) Collection<TypeParser<?, ?>> parsers) {
    if (parsers != null) {
      for (TypeParser<?, ?> parser : parsers) {
        parser.setParserService(this);

        this.parsers.computeIfAbsent(parser.getInputType(), x -> new HashMap<>()).put(parser.getOutputType(), parser);
      }
    }
  }

  @Override
  public String toString(Object value) {
    if (value == null) {
      return null;
    }
    if (value.getClass() == String.class) {
      return parseString((String) value);
    }
    return parseTo(String.class, value);
  }

  @SuppressWarnings("unchecked")
  @Override
  public <T> T parseTo(Class<T> to, Object value) {
    if (value == null) {
      return null;
    }
    if (to == null) {
      throw new IllegalArgumentException("Unset destination type <to> on call ParserService!");
    }
    if (value.getClass() == to || to.isInstance(value)) {
      if (to == String.class) {
        value = parseString((String) value);
      }
      return (T) value;
    }
    Map<Class<?>, TypeParser<?, ?>> map = parsers.get(value.getClass());
    if (map == null && value instanceof Collection) {
      map = parsers.get(Collection.class);
    }
    if (map == null) {
      throw new JPParserNotFoundException(String.format("Not found parser from {%s} to {%s} class", value.getClass(), to));
    }
    TypeParser<?, ?> parser = map.get(to);
    if (parser == null) {
      throw new JPParserNotFoundException(String.format("Not found parser from {%s} to {%s} class", value.getClass(), to));
    }
    try {
      return (T) parser.parseObject(value);
    } catch (Exception e) {
      throw new JPParseException("parser.service", String.format(
          "Error parsing from parser=[%s] for value=[%s]. ", parser.getClass().getSimpleName(), value) + e.getMessage());
    }
  }

  @Override
  public boolean isParsable(Class<?> to, Object value) {
    if (to == null) {
      throw new IllegalArgumentException("Unset destination type <to> on call ParserService!");
    }
    if (value == null || value.getClass() == to || to.isInstance(value)) {
      return true;
    }
    try {
      return parseTo(to, value) != null;
    } catch (Exception e) {
      return false;
    }
  }

  @Override
  public TypeParser<?, ?> getParser(Class<?> from, Class<?> to) {
    Map<Class<?>, TypeParser<?, ?>> map = parsers.get(from);
    return map == null ? null : map.get(to);
  }

  private String parseString(String value) {
    if (value == null) {
      return null;
    }
    String s = value.strip();
    return s.isEmpty() ? null : s;
  }
}