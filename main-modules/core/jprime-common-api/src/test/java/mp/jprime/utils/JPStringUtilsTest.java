package mp.jprime.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = JPStringUtilsTest.Config.class)
public class JPStringUtilsTest {
  @Configuration
  @ComponentScan(
      basePackages = {"mp.jprime.parsers", "mp.jprime.json.services"},
      excludeFilters = {
          @ComponentScan.Filter(
              type = FilterType.ASSIGNABLE_TYPE,
              value = {
              }
          )
      })
  @EnableConfigurationProperties
  public static class Config {
  }

  @Test
  void replaceValuesTest() {
    String result = JPStringUtils.replaceAttrValues(
        "${ATTR_VALUE.f1} + ${ATTR_VALUE.f2} + ${ATTR_VALUE.f1} + ${ATTR_VALUE.f3}",
        s -> 1);
    assertEquals("1 + 1 + 1 + 1", result);

    result = JPStringUtils.replaceAttrValues(
        """
        {
          "cond": {
            "attr": "codes",
            "in": ["${ATTR_VALUE.f1}"]
          }
        }""",
        s -> "1,2,3");

    assertEquals("""
        {
          "cond": {
            "attr": "codes",
            "in": [1,2,3]
          }
        }""", result);

    result = JPStringUtils.replaceAttrValues(
        """
        {
          "cond": {
            "attr": "codes",
            "in": ["${ATTR_VALUE.fNull}"]
          }
        }""",
        s -> null);

    assertEquals("""
        {
          "cond": {
            "attr": "codes",
            "in": []
          }
        }""", result);

    result = JPStringUtils.replaceParamValues(
        "{PARAMS.f1} + {PARAMS.f2} + {PARAMS.f1} + {PARAMS.f3}",
        s -> 1);
    assertEquals("1 + 1 + 1 + 1", result);

    result = JPStringUtils.replaceParamValues("""
            {
              "cond": {
                "attr": "decisionDate",
                "eqMonth": "{PARAMS.year}-{PARAMS.month}-1"
              }
            }""",
        s -> 1);
    assertEquals("""
        {
          "cond": {
            "attr": "decisionDate",
            "eqMonth": "1-1-1"
          }
        }""", result);
  }

  @Test
  void applyDataTimeTemplateTest() {
    LocalDateTime dateTime = LocalDateTime.of(2025, 2, 25, 6, 13);
    String dateTimeStr = JPStringUtils.applyDataTimeTemplate("#day#/#hour#/#minute#", dateTime);
    assertEquals("25/06/13", dateTimeStr);
  }

  @Test
  void currentCodeTest() {
    assertTrue(JPStringUtils.isCurrentCode("myCode"));
    assertTrue(JPStringUtils.isCurrentCode("123"));
    assertTrue(JPStringUtils.isCurrentCode("myCode_123-abc.def"));

    assertFalse(JPStringUtils.isCurrentCode(null));
    assertFalse(JPStringUtils.isCurrentCode(""));
    assertFalse(JPStringUtils.isCurrentCode("мойКод"));
    assertFalse(JPStringUtils.isCurrentCode("%"));
  }

  @Test
  void parseFioTest() {
    assertEquals(null, JPStringUtils.parseFio("отсутствует"));
    assertEquals("Иванов", JPStringUtils.parseFio("ИВАНОВ"));
    assertEquals("Иванов", JPStringUtils.parseFio("Иванов"));
    assertEquals("Иванов", JPStringUtils.parseFio("Иванов"));
    assertEquals("д'Артаньян", JPStringUtils.parseFio("д'артаньян"));
    assertEquals("дартаньян", JPStringUtils.clearFio("д'артаньян"));
    assertEquals("Кенешбек-Уулу", JPStringUtils.parseFio("Кенешбек-Уулу"));
    assertEquals("кенешбекуулу", JPStringUtils.clearFio("Кенешбек-Уулу"));
    assertEquals("кенешбекуулу", JPStringUtils.clearFio("Кенешбек–Уулу"));
    assertEquals("Кенешбек уулу", JPStringUtils.parseFio("Кенешбек уулу"));
    assertEquals("кенешбекуулу", JPStringUtils.clearFio("Кенешбек уулу"));
    assertEquals("Али оглы", JPStringUtils.parseFio("Али оглы"));
    assertEquals("Али Нур-Султан", JPStringUtils.parseFio("Али Нур-Султан"));
    assertEquals("алинурсултан", JPStringUtils.clearFio("Али Нур-Султан"));
    assertEquals("Нур-Султан", JPStringUtils.parseFio("Нур-султан"));
  }

  @Test
  void removeNonDigitTest() {
    assertEquals("123321", JPStringUtils.removeNonDigit("123-321"));
  }

  @Test
  void bankCardNumberTest() {
    assertTrue(JPStringUtils.isValidBankCardNumber("2255 2109 7015 9748")); // верный по алг Луна
    assertTrue(JPStringUtils.isValidBankCardNumber("2200 3307 0424 5345 444")); // верный по алг Луна
    assertFalse(JPStringUtils.isValidBankCardNumber("2255 2109 7015 9747")); // не верный по алг Луна
    assertFalse(JPStringUtils.isValidBankCardNumber("2255 2109 7015 9747 1234"));
    assertFalse(JPStringUtils.isValidBankCardNumber("2255 210t 7015 9748"));
    assertFalse(JPStringUtils.isValidBankCardNumber("2255 21"));
    assertFalse(JPStringUtils.isValidBankCardNumber("5"));
    assertFalse(JPStringUtils.isValidBankCardNumber("2r"));
    assertFalse(JPStringUtils.isValidBankCardNumber(null));
  }

  @Test
  void fioCombinationsTest() {
    Collection<String> values = JPStringUtils.getFioCombinations("Романева");
    assertTrue(values.contains("Романева"));
    assertTrue(values.contains("Романёва"));

    values = JPStringUtils.getFioCombinations("Романёва");
    assertTrue(values.contains("Романева"));
    assertTrue(values.contains("Романёва"));
  }
}
