package mp.jprime.dataaccess.templatevalues;

import mp.jprime.dataaccess.enums.FilterValue;
import mp.jprime.security.AuthInfo;
import org.springframework.stereotype.Service;

/**
 * AUTH_MAIN_OKTMO - Основное ОКТМО пользователя
 */
@Service
public class AuthMainOktmoTemplateValue implements JPTemplateValue {

  @Override
  public String getTemplate() {
    return FilterValue.AUTH_MAIN_OKTMO_TEMPLATE;
  }

  @Override
  public String getValue(Object value, AuthInfo auth) {
    return auth != null ? auth.getOktmo() : null;
  }
}
