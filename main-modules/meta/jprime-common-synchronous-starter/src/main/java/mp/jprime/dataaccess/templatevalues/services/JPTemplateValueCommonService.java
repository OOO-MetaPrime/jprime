package mp.jprime.dataaccess.templatevalues.services;

import mp.jprime.dataaccess.templatevalues.JPTemplateValue;
import mp.jprime.dataaccess.templatevalues.JPTemplateValueService;
import mp.jprime.security.AuthInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Сервис получения шаблонных значения
 */
@Service
public final class JPTemplateValueCommonService implements JPTemplateValueService {
  private final Map<String, JPTemplateValue> byTemplate = new HashMap<>();
  private final Map<String, JPTemplateValue> byPattern = new HashMap<>();

  private JPTemplateValueCommonService(
      @Autowired(required = false) Collection<JPTemplateValue> values
  ) {
    if (values == null) {
      return;
    }
    for (JPTemplateValue value : values) {
      byTemplate.put(value.getTemplate(), value);
      byPattern.put(value.getPattern(), value);
    }
  }

  @Override
  public Collection<String> getPatterns() {
    return byPattern.keySet();
  }

  @Override
  public Object getValue(Object value, AuthInfo auth) {
    JPTemplateValue valueTemplate = getTemplate(value);
    if (valueTemplate != null) {
      return getValue(valueTemplate, value, auth);
    } else {
      return value;
    }
  }

  @Override
  public Object getValue(JPTemplateValue templateValue, Object value, AuthInfo auth) {
    if (templateValue != null) {
      if (auth != null) {
        return auth.getProperty("templateValue." + templateValue.getTemplate(), () -> templateValue.getValue(value, auth));
      } else {
        return templateValue.getValue(value, null);
      }
    } else {
      return value;
    }
  }

  @Override
  public JPTemplateValue getTemplate(Object value) {
    return value instanceof String x && x.length() > 1 && x.charAt(0) == '{' ? byPattern.get(value) : null;
  }

  @Override
  public JPTemplateValue getTemplateByCode(String code) {
    return byTemplate.get(code);
  }
}
