package mp.jprime.xml;

import mp.jprime.xml.exceptions.JPXsdValidationException;
import mp.jprime.xml.factories.JpSchemaFactory;
import mp.jprime.xml.utils.ValidationUtils;
import mp.jprime.xml.validation.ValidationEventCollector;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * Проверяет, что сообщения валидации XSD русские независимо от локали JVM
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = ValidationUtilsMessagesRuTest.Config.class)
public class ValidationUtilsMessagesRuTest {

  private static final String RU_PART = "не соответствует фасету pattern";

  @Configuration
  public static class Config {
  }

  private static Locale defaultLocale;

  @BeforeAll
  static void setNonRussianLocale() {
    defaultLocale = Locale.getDefault();
    Locale.setDefault(Locale.ENGLISH);
  }

  @AfterAll
  static void restoreLocale() {
    Locale.setDefault(defaultLocale);
  }

  @Value("classpath:xml/validation/test-validation-broken.xml")
  private Resource xml_broken;

  @Value("classpath:xml/validation/test-validation-success.xsd")
  private Resource xsd_success;

  @Value("classpath:xml/validation/test-validation-success.zip")
  private Resource zip_success;


  @Test
  void validate_BrokenXml_RussianPatternMessage() throws IOException {
    JPXsdValidationException e = null;
    try (InputStream is = xml_broken.getInputStream()) {
      e = Assertions.assertThrows(
          JPXsdValidationException.class,
          () -> ValidationUtils.validate(xsd_success, is)
      );
    }
    Assertions.assertTrue(
        hasInCauseChain(e, RU_PART),
        "Сообщение об ошибке валидации не на русском: " + causeChain(e)
    );
  }


  @Test
  void validateZip_BrokenXml_RussianPatternMessage() throws IOException {
    ValidationEventCollector vec = new ValidationEventCollector();
    try (InputStream is = xml_broken.getInputStream()) {
      ValidationUtils.validate(
          is,
          JpSchemaFactory.getSchema(JpSchemaFactory.getSchemaSources(zip_success.getInputStream())),
          vec
      );
    }
    Assertions.assertTrue(vec.hasError());
    Assertions.assertTrue(
        vec.getDescription().contains(RU_PART),
        "Сообщение об ошибке валидации не на русском: " + vec.getDescription()
    );
  }

  private boolean hasInCauseChain(Throwable e, String expectedPart) {
    for (Throwable t = e; t != null; t = t.getCause()) {
      if (t.getMessage() != null && t.getMessage().contains(expectedPart)) {
        return true;
      }
    }
    return false;
  }

  private String causeChain(Throwable e) {
    StringBuilder sb = new StringBuilder();
    for (Throwable t = e; t != null; t = t.getCause()) {
      sb.append(t.getMessage()).append("\n");
    }
    return sb.toString();
  }
}
