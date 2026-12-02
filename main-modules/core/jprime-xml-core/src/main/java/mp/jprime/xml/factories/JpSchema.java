package mp.jprime.xml.factories;

import org.xml.sax.SAXException;

import javax.xml.validation.Schema;
import javax.xml.validation.Validator;
import javax.xml.validation.ValidatorHandler;

/**
 * Обертка над xsd-схемой, явно задающая локаль сообщений валидации
 * для создаваемых Validator и ValidatorHandler (используется также JAXB в Unmarshaller и Marshaller)
 */
public final class JpSchema extends Schema {
  private final Schema delegate;

  private JpSchema(Schema delegate) {
    this.delegate = delegate;
  }

  public static JpSchema newInstance(Schema delegate) {
    return new JpSchema(delegate);
  }

  @Override
  public Validator newValidator() {
    return withLocale(delegate.newValidator());
  }

  @Override
  public ValidatorHandler newValidatorHandler() {
    return withLocale(delegate.newValidatorHandler());
  }

  private Validator withLocale(Validator validator) {
    try {
      validator.setProperty(JpSchemaFactory.LOCALE_PROPERTY, JpSchemaFactory.MESSAGES_LOCALE);
    } catch (SAXException ignored) {
      // Реализация схемы может не поддерживать свойство локали — тогда используется локаль по умолчанию
    }
    return validator;
  }

  private ValidatorHandler withLocale(ValidatorHandler validatorHandler) {
    try {
      validatorHandler.setProperty(JpSchemaFactory.LOCALE_PROPERTY, JpSchemaFactory.MESSAGES_LOCALE);
    } catch (SAXException ignored) {
      // Реализация схемы может не поддерживать свойство локали — тогда используется локаль по умолчанию
    }
    return validatorHandler;
  }
}
