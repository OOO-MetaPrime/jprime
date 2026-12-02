package mp.jprime.files;

import mp.jprime.exceptions.JPRuntimeException;
import org.apache.tika.Tika;
import org.apache.tika.io.TikaInputStream;
import org.springframework.http.MediaType;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.nio.file.Path;

import java.util.Collection;
import java.util.Set;

/**
 * Определение тип файла
 */
public final class FileTypeDetector {
  private static final Tika TIKA = new Tika();

  private static final Collection<String> PLAIN_TEXT_MIME_TYPES = Set.of(
      "application/json",
      "application/pgp-signature",
      "application/xml",
      "text/csv"
  );

  private FileTypeDetector() {

  }

  /**
   * Возвращает media type по имени файла
   *
   * @param name имя файла
   * @return media type
   */
  public static String mediaType(String name) {
    return TIKA.detect(name);
  }

  /**
   * Возвращает media type по Path файла
   *
   * @param path Path файла
   * @return media type
   */
  public static String mediaType(Path path) {
    try {
      return TIKA.detect(path);
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Возвращает media type по InputStream
   *
   * @param stream InputStream
   * @return media type
   */
  public static String mediaType(InputStream stream) {
    try (InputStream tikaStream = TikaInputStream.get(new BufferedInputStream(stream))) {
      return TIKA.detect(tikaStream);
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  /**
   * Проверяем соответствие имени файла и его содержимого
   *
   * @param name Имя файла
   * @param is   Содержимое файла
   * @return Да/Нет
   */
  public static boolean isMatch(String name, InputStream is) {
    String byName = mediaType(name);
    if (byName == null) {
      return false;
    }

    String byStream = mediaType(is);

    return MediaType.APPLICATION_OCTET_STREAM_VALUE.equals(byStream)
        || byStream.equals(byName)
        || byStream.startsWith(byName + ";")
        || (byStream.equals("text/plain") && PLAIN_TEXT_MIME_TYPES.contains(byName));
  }
}
