package mp.jprime.web;

/**
 * Заголовки, характерные для JPrime
 */
public final class JPHttpHeaders {
  private JPHttpHeaders() {

  }

  public interface Prefix {
    /**
     * Префикс для свойств корневого объекта
     */
    String X_JPRIME_ROOT_OBJECT_PROPERTY = "X-JPrime-RootObjectProperty-";
  }

  /**
   * Заголовок X-Forwarded-For
   */
  public static final String X_FORWARDED_FOR = "X-Forwarded-For";
  /**
   * Заголовок для передачи разрешенных системой ролей
   */
  public static final String X_JPRIME_ALLOWROLES = "X-JPrime-AllowRoles";
  /**
   * Заголовок для передачи имени клиента авторизации
   */
  public static final String X_JPRIME_AUTH_CLIENT = "X-JPrime-Auth-Client";
  /**
   * Заголовок для передачи кода авторизации
   */
  public static final String X_JPRIME_AUTH_CODE = "X-JPrime-Auth-Code";
  /**
   * Заголовок для передачи имени файла
   */
  public static final String X_JPRIME_FILE_TITLE = "X-JPrime-File-Title";
  /**
   * Заголовок для передачи кода подсистемы для кросс-системных запросов
   */
  public static final String X_JPRIME_SYSTEM_CODE = "X-JPrime-System-Code";
  /**
   * Заголовок для запрета сохранения истории запросов
   */
  public static final String X_JPRIME_WEB_QUERY_HISTORY_DISABLED = "X-JPrime-WebQuery-History-Disabled";
}
