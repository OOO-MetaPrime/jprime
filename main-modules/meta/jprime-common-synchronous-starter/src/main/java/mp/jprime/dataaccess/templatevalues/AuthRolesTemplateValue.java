package mp.jprime.dataaccess.templatevalues;

import mp.jprime.dataaccess.enums.FilterValue;
import mp.jprime.security.AuthInfo;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
 * AUTH_ROLES - Роли пользователя
 */
@Service
public class AuthRolesTemplateValue implements JPTemplateValue {

  @Override
  public String getTemplate() {
    return FilterValue.AUTH_ROLES_TEMPLATE;
  }

  @Override
  public Collection<String> getValue(Object value, AuthInfo auth) {
    return auth != null ? auth.getRoles() : null;
  }
}
