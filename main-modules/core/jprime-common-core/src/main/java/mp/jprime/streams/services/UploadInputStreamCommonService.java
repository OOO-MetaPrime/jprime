package mp.jprime.streams.services;

import mp.jprime.concurrent.JPReactorScheduler;
import mp.jprime.reactor.core.publisher.JPMono;
import mp.jprime.streams.UploadInputStream;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;

/**
 * Работа с UploadInputStream
 */
@Service
public class UploadInputStreamCommonService implements UploadInputStreamService {
  @Override
  public Mono<UploadInputStream> read(String fileName,
                                      long contentLength,
                                      Flux<DataBuffer> content) {
    return JPMono.fromCallable(() ->
        new UploadInputStream(fileName, contentLength)
            .collectInputStream(readAsInputStream(content))
    );
  }

  private InputStream readAsInputStream(Flux<DataBuffer> buffers) {
    try {
      PipedOutputStream osPipe = new PipedOutputStream();
      PipedInputStream isPipe = new PipedInputStream(osPipe);

      DataBufferUtils.write(buffers, osPipe)
          .subscribeOn(JPReactorScheduler.reactorScheduler())
          .doOnComplete(() -> {
            try {
              osPipe.close();
            } catch (IOException ignored) {
            }
          })
          .onErrorComplete(IOException.class)
          .subscribe(DataBufferUtils.releaseConsumer());

      return isPipe;
    } catch (Exception e) {
      return null;
    }
  }
}
