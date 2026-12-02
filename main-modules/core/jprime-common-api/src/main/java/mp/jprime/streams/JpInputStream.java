package mp.jprime.streams;

import java.io.InputStream;

/**
 * InputStream
 */
public interface JpInputStream extends AutoCloseable {
  /**
   * Возвращает InputStream
   *
   * @return InputStream
   */
  InputStream getInputStream();

  /**
   * Возвращает имя
   *
   * @return Имя
   */
  String getName();

  /**
   * Возвращает размер
   *
   * @return размер
   */
  Long getBytes();

  /**
   * Возвращает имя без расширения
   *
   * @return Имя без расширения
   */
  String getNameWithoutExtension();

  /**
   * Возвращает расширение
   *
   * @return Расширение
   */
  String getFileExtension();

  @Override
  void close();
}
