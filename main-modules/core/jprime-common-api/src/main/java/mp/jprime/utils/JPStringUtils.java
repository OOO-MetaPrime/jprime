package mp.jprime.utils;

import jakarta.annotation.Nonnull;
import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.parsers.ValueParser;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.function.TriFunction;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Набор функций обработки строк
 */
public final class JPStringUtils {
  private JPStringUtils() {

  }

  private static final Pattern ARRAY_ATTR_VALUE_PATTERN = Pattern.compile("\\[\"\\$\\{ATTR_VALUE\\.([^}]+)\\}\"\\]");
  private static final Pattern PLAIN_ATTR_VALUE_PATTERN = Pattern.compile("\\$\\{ATTR_VALUE\\.([^}]+)\\}");
  private static final Pattern PARAMS_PATTERN = Pattern.compile("\\{PARAMS\\.([^}]+)\\}");
  private static final Pattern CODE_REGEXP_PATTERN = Pattern.compile("^[a-zA-Z0-9\\.\\-\\_]+$");
  private static final Pattern DIGIT_PATTERN = Pattern.compile("^\\d+$");
  private static final Pattern NOT_DIGIT_PATTERN = Pattern.compile("\\D");

  private static final int MIN_LENGTH_CARD_NUMBER_COMMON = 8;
  private static final int MAX_LENGTH_CARD_NUMBER_COMMON = 19;

  private static final Collection<String> FIO_IGNORE_LIST = Set.of(
      "-",
      "–",
      "не указано",
      "нет",
      "отсутствует"
  );

  private static final Collection<String> FIO_IMMUTABLE_TOKENS = Set.of(
      "оглы",
      "угли",
      "уулу",
      "нур",
      "ван",
      "дер",
      "ден",
      "ди",
      "дель",
      "делла",
      "де"
  );

  private static final Map<Character, String> TRANSLIT_MAP;

  static {
    // ГОСТ 7.79-2000
    Map<Character, String> tm = new HashMap<>();
    tm.put('а', "a");
    tm.put('б', "b");
    tm.put('в', "v");
    tm.put('г', "g");
    tm.put('д', "d");
    tm.put('е', "e");
    tm.put('ё', "yo");
    tm.put('ж', "zh");
    tm.put('з', "z");
    tm.put('и', "i");
    tm.put('й', "y");
    tm.put('к', "k");
    tm.put('л', "l");
    tm.put('м', "m");
    tm.put('н', "n");
    tm.put('о', "o");
    tm.put('п', "p");
    tm.put('р', "r");
    tm.put('с', "s");
    tm.put('т', "t");
    tm.put('у', "u");
    tm.put('ф', "f");
    tm.put('х', "kh");
    tm.put('ц', "ts");
    tm.put('ч', "ch");
    tm.put('ш', "sh");
    tm.put('щ', "shch");
    tm.put('ъ', "");
    tm.put('ы', "y");
    tm.put('ь', "");
    tm.put('э', "e");
    tm.put('ю', "yu");
    tm.put('я', "ya");

    tm.put('А', "A");
    tm.put('Б', "B");
    tm.put('В', "V");
    tm.put('Г', "G");
    tm.put('Д', "D");
    tm.put('Е', "E");
    tm.put('Ё', "Yo");
    tm.put('Ж', "Zh");
    tm.put('З', "Z");
    tm.put('И', "I");
    tm.put('Й', "Y");
    tm.put('К', "K");
    tm.put('Л', "L");
    tm.put('М', "M");
    tm.put('Н', "N");
    tm.put('О', "O");
    tm.put('П', "P");
    tm.put('Р', "R");
    tm.put('С', "S");
    tm.put('Т', "T");
    tm.put('У', "U");
    tm.put('Ф', "F");
    tm.put('Х', "Kh");
    tm.put('Ц', "Ts");
    tm.put('Ч', "Ch");
    tm.put('Ш', "Sh");
    tm.put('Щ', "Shch");
    tm.put('Ъ', "");
    tm.put('Ы', "Y");
    tm.put('Ь', "");
    tm.put('Э', "E");
    tm.put('Ю', "Yu");
    tm.put('Я', "Ya");

    TRANSLIT_MAP = Collections.unmodifiableMap(tm);
  }

  /**
   * Проверка на корректность строкового кода
   * Разрешены:
   * - латинские буквы
   * - цифры
   * - символы "-", "_", "."
   *
   * @param code Строковый код
   * @return Да/нет
   */
  public static boolean isCurrentCode(String code) {
    return code != null && CODE_REGEXP_PATTERN.matcher(code).matches();
  }

  /**
   * Применяет шаблон форматирования строки.
   * Заменяет следующие шаблоны данными из текущей даты и времени
   * {@link #applyDataTimeTemplate(String, LocalDateTime)}
   *
   * @param templateString шаблон
   * @return обработанная строка
   */
  public static String applyDataTimeTemplate(String templateString) {
    return applyDataTimeTemplate(templateString, LocalDateTime.now());
  }

  /**
   * Применяет шаблон форматирования строки.
   * Заменяет следующие шаблоны данными из даты и времени:
   * #year# - год
   * #month# - месяц
   * #day# - день
   * #week# - номер недели в году
   * #weekOfMonth# - номер недели в месяце
   * #hour# - час
   * #minute# - минута
   * Дополняет числа менее 10 нулем слева
   *
   * @param templateString шаблон
   * @param dt             дата и время
   * @return обработанная строка
   */
  public static String applyDataTimeTemplate(String templateString, LocalDateTime dt) {
    if (templateString == null) {
      return null;
    }
    String delim = "#";
    String[] tokens = StringUtils.substringsBetween(templateString, delim, delim);
    if (tokens == null || tokens.length == 0) {
      return templateString;
    }
    String str = templateString;
    for (String token : tokens) {
      switch (token) {
        case "year":
          str = str.replaceAll("#year#", String.valueOf(dt.getYear()));
          break;
        case "month":
          str = str.replaceAll("#month#", StringUtils.leftPad(String.valueOf(dt.getMonth().getValue()), 2, '0'));
          break;
        case "day":
          str = str.replaceAll("#day#", StringUtils.leftPad(String.valueOf(dt.getDayOfMonth()), 2, '0'));
          break;
        case "week":
          str = str.replaceAll("#week#", StringUtils.leftPad(String.valueOf(dt.get(WeekFields.of(Locale.getDefault()).weekOfYear())), 2, '0'));
          break;
        case "weekOfMonth":
          str = str.replaceAll("#weekOfMonth#", StringUtils.leftPad(String.valueOf(dt.get(WeekFields.of(Locale.getDefault()).weekOfMonth())), 2, '0'));
          break;
        case "hour":
          str = str.replaceAll("#hour#", StringUtils.leftPad(String.valueOf(dt.getHour()), 2, '0'));
          break;
        case "minute":
          str = str.replaceAll("#minute#", StringUtils.leftPad(String.valueOf(dt.getMinute()), 2, '0'));
          break;
      }
    }
    return str;
  }

  /**
   * Проверяет контрольную сумму номера банковской карты
   *
   * @param cardNumber номер банковской карты
   * @param ps         платежная система
   * @return признак валидности
   */
  public static boolean isValidBankCardNumber(String cardNumber, @Nonnull PaymentSystem ps) {
    return isValidBankCardNumber(cardNumber, ps.getMinLength(), ps.getMaxLength());
  }

  /**
   * Проверяет контрольную сумму номера банковской карты
   *
   * @param cardNumber номер банковской карты
   * @return признак валидности
   */
  public static boolean isValidBankCardNumber(String cardNumber) {
    return isValidBankCardNumber(cardNumber, MIN_LENGTH_CARD_NUMBER_COMMON, MAX_LENGTH_CARD_NUMBER_COMMON);
  }

  /**
   * Транслитерирует русский текст в английский алфавит по стандарту ГОСТ 7.79-2000
   *
   * @param text русский текст
   * @return текст в английском алфавите
   */
  public static String transliterate(String text) {
    if (text == null || text.isEmpty()) {
      return text;
    }
    StringBuilder result = new StringBuilder();
    for (char c : text.toCharArray()) {
      result.append(TRANSLIT_MAP.getOrDefault(c, String.valueOf(c)));
    }
    return result.toString();
  }

  /**
   * Заменяет в строке с фильтром значения параметров вида ${ATTR_VALUE.attr1} или коллекции ["${ATTR_VALUE.codes}"]
   *
   * @param sFilter   Строка фильтра
   * @param valueFunc Функция для параметров
   * @return Строка с добавленными значениями
   */
  public static String replaceAttrValues(String sFilter, Function<String, Object> valueFunc) {
    String s = replaceAttrValues(
        sFilter,
        ARRAY_ATTR_VALUE_PATTERN,
        (sf, code, sValue) -> sf.replace("[\"${ATTR_VALUE." + code + "}\"]", sValue != null ? "[" + sValue + "]" : "[]"),
        valueFunc
    );
    s = replaceAttrValues(
        s,
        PLAIN_ATTR_VALUE_PATTERN,
        (sf, code, sValue) -> {
          if (sValue != null) {
            return sf.replace("${ATTR_VALUE." + code + "}", sValue);
          } else {
            return sf.replace("\"${ATTR_VALUE." + code + "}\"", "null")
                .replace("${ATTR_VALUE." + code + "}", "");
          }
        },
        valueFunc
    );
    return s;
  }

  private static String replaceAttrValues(String sFilter, Pattern pattern,
                                          TriFunction<String, String, String, String> replaceFunc,
                                          Function<String, Object> valueFunc) {
    if (sFilter == null || sFilter.isEmpty()) {
      return sFilter;
    }

    Matcher matcher = pattern.matcher(sFilter);
    Collection<String> codes = new HashSet<>();
    while (matcher.find()) {
      codes.add(matcher.group(1));
    }
    for (String code : codes) {
      String sValue = ValueParser.parseTo(String.class, valueFunc.apply(code));
      sFilter = replaceFunc.apply(sFilter, code, sValue);
    }
    return sFilter;
  }

  /**
   * Заменяет в строке с фильтром значения параметров вида {PARAMS.param1}
   *
   * @param sFilter   Строка фильтра
   * @param valueFunc Функция для параметров
   * @return Строка с добавленными значениями
   */
  public static String replaceParamValues(String sFilter, Function<String, Object> valueFunc) {
    if (sFilter == null || sFilter.isEmpty()) {
      return sFilter;
    }

    Matcher matcher = PARAMS_PATTERN.matcher(sFilter);
    Collection<String> codes = new HashSet<>();
    while (matcher.find()) {
      codes.add(matcher.group(1));
    }
    for (String code : codes) {
      String sValue = ValueParser.parseTo(String.class, valueFunc.apply(code));
      sFilter = sFilter.replace("{PARAMS." + code + "}", sValue != null ? sValue : "");
    }
    return sFilter;
  }

  /**
   * Объединяет коллекции строк
   *
   * @param values коллекции строк
   * @return коллекция строк
   */
  public static Collection<String> collect(Collection<String>... values) {
    if (values == null) {
      return null;
    }
    Collection<String> result = new LinkedHashSet<>();
    for (Collection<String> value : values) {
      if (value == null) {
        continue;
      }
      result.addAll(value);
    }
    return result.isEmpty() ? null : result;
  }

  private static boolean isValidBankCardNumber(String cardNumber, int minLength, int maxLength) {
    if (StringUtils.isBlank(cardNumber)) {
      return false;
    }
    String value = cardNumber.replaceAll("\\s", "");
    Matcher matcher = DIGIT_PATTERN.matcher(value);
    boolean isFind = matcher.find();
    int length = value.length();
    if (isFind && length >= minLength && length <= maxLength) {
      // Алгоритм Luna для проверки номера банковских карт
      int result = 0;
      boolean nextSecond = false;
      for (int i = value.length() - 1; i >= 0; i--) {
        int d = Character.getNumericValue(value.charAt(i));
        if (nextSecond) {
          d *= 2;
          if (d >= 10) {
            d -= 9;
          }
        }
        nextSecond = !nextSecond;
        result += d;
      }
      return result % 10 == 0;
    }
    return false;
  }

  /**
   * Экранировать спец символы для XML строк
   *
   * @param value XML строка
   * @return XML строка с экранированными спец символами
   */
  public static String escapeXml(String value) {
    if (value == null) {
      return null;
    }
    int len = value.length();
    StringBuilder sb = new StringBuilder(len);
    for (int i = 0; i < len; i++) {
      char c = value.charAt(i);
      switch (c) {
        case '&' -> sb.append("&amp;");
        case '<' -> sb.append("&lt;");
        case '>' -> sb.append("&gt;");
        case '"' -> sb.append("&quot;");
        case '\'' -> sb.append("&apos;");
        default -> sb.append(c);
      }
    }
    return sb.toString();
  }

  /**
   * Экранировать спец символы для SQL строк
   *
   * @param value SQL строка
   * @return SQL строка с экранированными спец символами
   */
  public static String escapeSql(String value) {
    if (value == null) {
      return null;
    }
    return value.replace("'", "''");
  }

  /**
   * Очистить фамилию, имя или отчество, убрав все разделители
   *
   * @param value строка
   * @return Данные фамилии/имени/отчества
   */
  public static String clearFio(String value) {
    return value != null ? value.toLowerCase()
        .replaceAll("[\\s,\\-–']", "")
        .replace("ё", "е") : null;
  }

  /**
   * Очистить фамилию, имя или отчество
   *
   * @param value строка
   * @return Данные фамилии/имени/отчества
   */
  public static String parseFio(String value) {
    if (value == null) {
      return null;
    }
    value = value.strip();
    if (value.isEmpty() || FIO_IGNORE_LIST.contains(value.toLowerCase())) {
      return null;
    }

    String[] tokens = value.split("\\s+");
    if (tokens.length > 1) {
      for (int i = 0; i < tokens.length; i++) {
        tokens[i] = tryToUpperBySymbols(tokens[i].strip());
      }
      return String.join(" ", tokens);
    } else {
      String lowerCase = value.toLowerCase();
      if (FIO_IMMUTABLE_TOKENS.contains(lowerCase)) {
        return lowerCase;
      }
      return tryToUpperBySymbols(toUpperFirst(value));
    }
  }

  /**
   * Проверяет ФИО на соответствия ФИО
   *
   * @param fio1 ФИО-1
   * @param fio2 ФИО-2
   * @return Да/Нет
   */
  public static boolean isFioSimilar(String fio1, String fio2) {
    Collection<String> olds = JPStringUtils.getFioCombinations(
        JPStringUtils.clearFio(fio1)
    );
    return olds.contains(JPStringUtils.clearFio(fio2));
  }

  /**
   * Возвращает все варианты написания ФИО
   *
   * @param fio ФИО
   * @return Список вариантов написания
   */
  public static Collection<String> getFioCombinations(String fio) {
    Collection<String> result = new ArrayList<>();
    generateFioCombinations(fio.toCharArray(), 0, result);
    return result;
  }

  private static void generateFioCombinations(char[] chars, int index, Collection<String> result) {
    // Базовый случай: если дошли до конца строки, сохраняем комбинацию
    if (index == chars.length) {
      result.add(new String(chars));
      return;
    }
    char curChar = chars[index];
    // Проверяем, является ли текущий символ буквой 'е' или 'Е'
    if (curChar == 'е' || curChar == 'Е' || curChar == 'ё' || curChar == 'Ё') {
      // Вариант 1: Оставляем текущую букву 'е'/'Е' и идем дальше
      generateFioCombinations(chars, index + 1, result);

      // Вариант 2: Заменяем на 'ё'/'Ё' и идем дальше
      char newChar = curChar;
      if (curChar == 'е') {
        newChar = 'ё';
      } else if (curChar == 'Е') {
        newChar = 'Ё';
      } else if (curChar == 'ё') {
        newChar = 'е';
      } else if (curChar == 'Ё') {
        newChar = 'Е';
      }

      chars[index] = newChar;
      generateFioCombinations(chars, index + 1, result);

      // Возвращаем исходный символ на место (бэктрекинг)
      chars[index] = curChar;
    } else {
      // Если символ не 'е'/'Е', просто переходим к следующему
      generateFioCombinations(chars, index + 1, result);
    }
  }

  private static String tryToUpperBySymbols(String value) {
    value = tryToUpper(value, "'", "'", true);
    value = tryToUpper(value, "–", "-", false); // Длинное тире
    return tryToUpper(value, "-", "-", false); // Короткое тире
  }

  private static String tryToUpper(String value,
                                   String regex,
                                   String joining,
                                   boolean useFirstLower) {
    String[] tokens = value.split(regex);
    if (tokens.length > 1) {
      for (int i = 0; i < tokens.length; i++) {
        String lowerCase = tokens[i].strip().toLowerCase();
        if (i == 0 && useFirstLower) {
          tokens[i] = lowerCase;
        } else {
          tokens[i] = toUpperFirst(lowerCase);
        }
      }
      return String.join(joining, tokens);
    } else {
      return value;
    }
  }

  private static String toUpperFirst(String value) {
    return Character.toUpperCase(value.charAt(0)) + value.substring(1).toLowerCase();
  }

  /**
   * Оставляет в строке только числа
   *
   * @param value строка
   * @return только числа
   */
  public static String removeNonDigit(String value) {
    if (value == null) {
      return null;
    }
    return NOT_DIGIT_PATTERN.matcher(value).replaceAll("");
  }

  /**
   * Получение массива байт из Data Url
   * <a href="https://developer.mozilla.org/ru/docs/Web/URI/Reference/Schemes/data">...</a>
   *
   * @param dataUrl Data Url
   * @return Массив байт
   */
  public static DataUrl decodeDataUrlToBytes(String dataUrl) {
    String dataKey = "data:";
    String filenameKey = "filename=";
    if (dataUrl == null || !dataUrl.startsWith(dataKey)) {
      throw new JPRuntimeException("dataUrl.badFormat", "Некорректный формат Data URL");
    }

    int commaIndex = dataUrl.indexOf(',');
    if (commaIndex == -1) {
      throw new JPRuntimeException("dataUrl.commaNotExists", "В Data URL отсутствует разделитель ',");
    }

    String fileName = null;
    int endIndex = dataUrl.lastIndexOf(';');
    if (endIndex > 0) {
      for (String part : dataUrl.substring(0, endIndex).split(";")) {
        if (part.startsWith(filenameKey)) {
          fileName = part.substring(filenameKey.length());
        }
      }
    }

    String metadata = dataUrl.substring(dataKey.length(), commaIndex);
    String rawData = dataUrl.substring(commaIndex + 1);

    byte[] bytes;
    if (metadata.endsWith(";base64")) {
      bytes = Base64.getDecoder().decode(rawData);
    } else {
      String decodedText = URLDecoder.decode(rawData, StandardCharsets.UTF_8);
      bytes = decodedText.getBytes(StandardCharsets.UTF_8);
    }
    return new DataUrl(fileName, bytes);
  }

  public record DataUrl(String fileName, byte[] bytes) {

  }
}
