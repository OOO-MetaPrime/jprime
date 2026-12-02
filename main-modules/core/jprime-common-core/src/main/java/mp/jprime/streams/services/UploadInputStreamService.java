package mp.jprime.streams.services;

import mp.jprime.streams.UploadInputStream;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Работа с UploadInputStream
 */
public interface UploadInputStreamService {
  /**
   * Читаем файл
   *
   * @param filePart Файл
   * @return Читаем UploadInputStream
   */
  default Mono<UploadInputStream> read(FilePart filePart) {
    return read(filePart.filename(), filePart.headers().getContentLength(), filePart.content());
  }

  /**
   * Читаем файл
   *
   * @param fileName      Имя файла
   * @param contentLength Размер файла
   * @param content       Тело
   * @return Читаем UploadInputStream
   */
  Mono<UploadInputStream> read(String fileName,
                               long contentLength,
                               Flux<DataBuffer> content);
}
