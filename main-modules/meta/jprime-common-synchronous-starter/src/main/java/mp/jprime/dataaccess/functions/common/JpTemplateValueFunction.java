package mp.jprime.dataaccess.functions.common;

import mp.jprime.dataaccess.functions.JPDataBaseFunction;
import mp.jprime.dataaccess.functions.JPDataFunctionParams;
import mp.jprime.dataaccess.functions.JPDataFunctionResult;
import mp.jprime.dataaccess.functions.beans.JPDataFunctionResultBean;
import mp.jprime.dataaccess.templatevalues.JPTemplateValue;
import mp.jprime.dataaccess.templatevalues.JPTemplateValueService;
import mp.jprime.parsers.ParserService;
import mp.jprime.security.AuthInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Функция вызова шаблонных значений
 */
@Service
public final class JpTemplateValueFunction extends JPDataBaseFunction<Object> {
  /**
   * Кодовое имя функции
   */
  private static final String CODE = "jpTemplateValue";

  /**
   * Шаблоны
   */
  public interface Template {
    // Значение функции
    String VALUE = "value";
  }

  /**
   * Аргументы
   */
  private interface Arg {
    // код шаблонного значения
    String CODE = "code";
  }

  /**
   * Шаблоны для вызова функции
   */
  private static final Collection<String> TEMPLATES = Set.of(
      Template.VALUE
  );

  /**
   * Кодовые имена аргументов функции
   */
  private static final List<String> ARG_CODES = Collections.singletonList(Arg.CODE);

  private final ParserService parserService;
  private final JPTemplateValueService templateValueService;

  private JpTemplateValueFunction(@Autowired ParserService parserService,
                                  @Autowired JPTemplateValueService templateValueService) {
    this.parserService = parserService;
    this.templateValueService = templateValueService;
  }

  @Override
  public String getCode() {
    return CODE;
  }

  @Override
  public Collection<String> getTemplates() {
    return TEMPLATES;
  }

  @Override
  protected List<String> getArgCodes() {
    return ARG_CODES;
  }

  @Override
  protected Map<JPDataFunctionParams, JPDataFunctionResult<Object>> compute(Collection<JPDataFunctionParams> args, AuthInfo auth) {
    Map<JPDataFunctionParams, JPDataFunctionResult<Object>> result = new HashMap<>(args.size());
    args.forEach(x -> {
      String code = parserService.parseTo(String.class, x.getArgs().get(0));

      JPTemplateValue templateValue = code != null ? templateValueService.getTemplateByCode(code) : null;
      Object value = templateValue != null ? templateValueService.getValue(templateValue, templateValue.getPattern(), auth) : null;
      result.put(x, JPDataFunctionResultBean.of(value));
    });
    return result;
  }
}
