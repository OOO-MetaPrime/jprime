package mp.jprime.files.controllers;

import mp.jprime.concurrent.JPReactorScheduler;
import mp.jprime.dataaccess.beans.JPObject;
import mp.jprime.files.DownloadFile;
import mp.jprime.dataaccess.JPReactiveObjectRepositoryService;
import mp.jprime.dataaccess.Source;
import mp.jprime.dataaccess.params.JPCreate;
import mp.jprime.dataaccess.params.JPUpdate;
import mp.jprime.exceptions.JPClassNotFoundException;
import mp.jprime.exceptions.JPObjectNotFoundException;
import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.files.JPFileInfo;
import mp.jprime.files.JPIdFileInfo;
import mp.jprime.files.beans.FileInfo;
import mp.jprime.json.beans.JsonJPObject;
import mp.jprime.json.services.JsonJPObjectService;
import mp.jprime.json.services.QueryService;
import mp.jprime.meta.JPClass;
import mp.jprime.meta.JPMetaFilter;
import mp.jprime.parsers.ParserService;
import mp.jprime.reactor.core.publisher.JPMono;
import mp.jprime.repositories.JPFileLoader;
import mp.jprime.repositories.JPFileStorage;
import mp.jprime.repositories.JPFileUploader;
import mp.jprime.repositories.RepositoryGlobalStorage;
import mp.jprime.security.AuthInfo;
import mp.jprime.security.jwt.JWTService;
import mp.jprime.streams.JpFileChannel;
import mp.jprime.streams.JpInputStream;
import mp.jprime.streams.JpRereadInputStream;
import mp.jprime.streams.UploadInputStream;
import mp.jprime.streams.services.UploadInputStreamService;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.multipart.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Базовый класс для скачивания файлов
 */
public abstract class DownloadFileRestBaseController implements DownloadFile {
  protected static final Logger LOG = LoggerFactory.getLogger(DownloadFileRestBaseController.class);

  private final static DateTimeFormatter TS_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd.HH-mm");
  /**
   * Поле в multipart запросе, содержащее json с данными для создания/удаления
   */
  private static final String JSON_BODY_FIELD = "body";

  private QueryService queryService;
  private JPReactiveObjectRepositoryService repo;
  private JPFileUploader jpFileUploader;
  private UploadInputStreamService uploadInputStreamService;
  private RepositoryGlobalStorage repositoryStorage;
  private ParserService parserService;
  private JPFileLoader jpFileLoader;
  private JWTService jwtService;
  private JsonJPObjectService jsonJPObjectService;
  private JPMetaFilter jpMetaFilter;

  @Autowired
  private void setQueryService(QueryService queryService) {
    this.queryService = queryService;
  }

  @Autowired
  private void setRepo(JPReactiveObjectRepositoryService repo) {
    this.repo = repo;
  }

  @Autowired
  private void setJpFileUploader(JPFileUploader jpFileUploader) {
    this.jpFileUploader = jpFileUploader;
  }

  @Autowired
  private void setUploadInputStreamService(UploadInputStreamService uploadInputStreamService) {
    this.uploadInputStreamService = uploadInputStreamService;
  }

  @Autowired
  private void setRepositoryStorage(RepositoryGlobalStorage repositoryStorage) {
    this.repositoryStorage = repositoryStorage;
  }

  @Autowired
  private void setParserService(ParserService parserService) {
    this.parserService = parserService;
  }

  @Autowired
  private void setJpFileLoader(JPFileLoader jpFileLoader) {
    this.jpFileLoader = jpFileLoader;
  }

  @Autowired
  private void setJwtService(JWTService jwtService) {
    this.jwtService = jwtService;
  }

  @Autowired
  private void setJsonJPObjectService(JsonJPObjectService jsonJPObjectService) {
    this.jsonJPObjectService = jsonJPObjectService;
  }

  @Autowired
  private void setJpMetaFilter(JPMetaFilter jpMetaFilter) {
    this.jpMetaFilter = jpMetaFilter;
  }

  protected QueryService getQueryService() {
    return queryService;
  }

  protected JPReactiveObjectRepositoryService getRepo() {
    return repo;
  }

  protected JPFileUploader getFileUploader() {
    return jpFileUploader;
  }

  protected UploadInputStreamService getUploadInputStreamService() {
    return uploadInputStreamService;
  }

  protected RepositoryGlobalStorage getRepositoryStorage() {
    return repositoryStorage;
  }

  protected ParserService getParserService() {
    return parserService;
  }

  protected JPFileLoader getFileLoader() {
    return jpFileLoader;
  }

  protected JWTService getJWTService() {
    return jwtService;
  }

  protected JsonJPObjectService getJsonJPObjectService() {
    return jsonJPObjectService;
  }

  protected JPMetaFilter getMetaFilter() {
    return jpMetaFilter;
  }


  protected Mono<Void> writeTo(ServerWebExchange swe,
                               JPFileInfo<?> info,
                               String userAgent) {
    JPFileStorage storage = (JPFileStorage) getRepositoryStorage().getStorage(info.getStorageCode());
    if (storage == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    String path = info.getStorageFilePath();
    String fileName = info.getStorageFileName();
    FileInfo fileInfo = storage.getInfo(path, fileName);
    if (fileInfo == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    return writeTo(
        swe, storage.read(path, fileName), info.getFileTitle(), fileInfo.getLength(), fileInfo.getContentType(), userAgent
    );
  }

  protected Mono<Void> writeZipTo(ServerWebExchange swe,
                                  Collection<JPIdFileInfo> infoList,
                                  String userAgent) {
    AtomicReference<Path> tmpFileRef = new AtomicReference<>();
    return JPMono.fromCallable(() -> infoList)
        .flatMap(list -> getIs(list, tmpFileRef))
        .flatMap(is -> {
          String ts = LocalDateTime.now().format(TS_FORMATTER);
          return writeTo(swe, is, "Архив." + ts + ".zip", null, "application/zip", userAgent);
        })
        .doFinally(response ->
            delete(tmpFileRef.get())
        );
  }

  private Mono<InputStream> getIs(Collection<JPIdFileInfo> list,
                                  AtomicReference<Path> tmpFileRef) {
    return JPMono.create(sink -> {
      try {
        Path tmpFile = Files.createTempFile("download", "zip");
        tmpFileRef.set(tmpFile);
        try (FileOutputStream fos = new FileOutputStream(tmpFile.toFile())) {
          try (ZipOutputStream zipOut = new ZipOutputStream(fos)) {
            Map<String, Integer> fileCounter = new HashMap<>();
            for (JPIdFileInfo info : list) {
              JPFileStorage storage = (JPFileStorage) getRepositoryStorage().getStorage(info.getStorageCode());
              if (storage == null) {
                continue;
              }
              String path = info.getStorageFilePath();
              String fileName = info.getStorageFileName();
              try (InputStream is = storage.read(path, fileName)) {
                if (is == null) {
                  continue;
                }
                String title = getParserService().parseTo(String.class, info.getJPId().getId()) + "_" + info.getFileTitle();
                Integer i = fileCounter.get(title);
                if (i == null) {
                  i = 0;
                } else {
                  i = i + 1;
                }
                fileCounter.put(title, i);

                zipOut.putNextEntry(new ZipEntry((i > 0 ? i + "_" : "") + title));

                byte[] bytes = new byte[1024];
                int length;
                while ((length = is.read(bytes)) >= 0) {
                  zipOut.write(bytes, 0, length);
                }
              }
            }
          }
        }
        sink.success(Files.newInputStream(tmpFile));
        sink.onCancel(() ->
            delete(tmpFileRef.get())
        );
      } catch (Exception e) {
        LOG.error(e.getMessage(), e);
        sink.error(new JPRuntimeException(e));
      }
    });
  }

  protected Mono<JsonJPObject> createObject(ServerWebExchange swe,
                                            String code,
                                            Flux<PartEvent> partEvents) {
    return save(swe, code, partEvents,
        (jpClass, query, auth) -> {
          JPCreate.Builder jpCreateBuilder;
          try {
            jpCreateBuilder = getQueryService().getCreate(query, Source.USER, auth);
          } catch (JPRuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
          }
          if (!jpClass.getCode().equals(jpCreateBuilder.getJpClass())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
          }
          return jpCreateBuilder;
        },
        (builder, files) -> getFileUploader().upload(builder, files),
        builder -> getRepo().asyncCreateAndGet(builder.build()));
  }

  public Mono<JsonJPObject> updateObject(ServerWebExchange swe,
                                         String code,
                                         Flux<PartEvent> partEvents) {
    return save(swe, code, partEvents,
        (jpClass, query, auth) -> {
          JPUpdate.Builder jpUpdateBuilder;
          try {
            jpUpdateBuilder = getQueryService().getUpdate(query, Source.USER, auth);
          } catch (JPRuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
          }
          if (jpUpdateBuilder.getJpId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
          }
          if (!jpClass.getCode().equals(jpUpdateBuilder.getJpClass())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
          }
          return jpUpdateBuilder;
        },
        (builder, files) -> getFileUploader().upload(builder, files),
        builder -> getRepo().asyncUpdateAndGet(builder.build()));
  }

  @FunctionalInterface
  public interface Builder<T> {
    T build(JPClass jpClass, String query, AuthInfo auth);
  }

  @FunctionalInterface
  public interface AppendUpload<T> {
    T append(T builder, Map<String, JpRereadInputStream> files);
  }

  @FunctionalInterface
  public interface Executor<T> {
    Mono<JPObject> append(T builder);
  }

  protected Mono<Void> upload(FilePart file,
                              JPCreate.Builder builder,
                              String attr,
                              Consumer<JPCreate.Builder> executor) {
    return getStreamValue(file)
        .map(value -> {
          try (JpInputStream is = value) {
            getFileUploader().upload(builder, attr, is.getName(), is.getInputStream());
          }
          executor.accept(builder);
          return true;
        })
        .then();
  }


  private record FormRecord(String name, String value) {
  }

  private record FileRecord(String name,
                            String filename,
                            long contentLength,
                            Path tempFile) {
  }

  private static class Multipart {
    String body = null;
    final Map<String, FileRecord> files = new HashMap<>();
  }

  private <T> Mono<JsonJPObject> save(ServerWebExchange swe,
                                      String code,
                                      Flux<PartEvent> partEvents,
                                      Builder<T> builderFunc,
                                      AppendUpload<T> uploadFunc,
                                      Executor<T> executorFunc) {
    AuthInfo auth = getJWTService().getAuthInfo(swe);

    return JPMono.fromCallable(
            () -> getMetaFilter().get(code, auth)
        )
        .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
        .flatMap(jpClass -> partEvents
            .subscribeOn(JPReactorScheduler.reactorScheduler())
            .windowUntil(PartEvent::isLast)
            .concatMap(p -> p.switchOnFirst((signal, events) -> {
              if (signal.hasValue()) {
                PartEvent event = signal.get();
                if (event == null) {
                  return Mono.error(new RuntimeException("Unexpected event"));
                }
                Flux<DataBuffer> content = events.map(PartEvent::content);
                if (JSON_BODY_FIELD.equals(event.name())) {
                  return content.collect(
                          () -> new UploadInputStream(event.name()),
                          (t, dataBuffer) -> t.collectInputStream(dataBuffer.asInputStream(true))
                      )
                      .map(x -> {
                        String value;
                        try (InputStream v = x.getInputStream()) {
                          value = IOUtils.toString(v, StandardCharsets.UTF_8);
                        } catch (Exception e) {
                          value = "";
                        }
                        return new FormRecord(event.name(), value);
                      });
                } else if (event instanceof FilePartEvent e) {
                  try {
                    Path tempFile = Files.createTempFile("upload-", String.valueOf(UUID.randomUUID()));

                    return DataBufferUtils.write(content, tempFile, StandardOpenOption.WRITE)
                        .subscribeOn(JPReactorScheduler.reactorScheduler())
                        .then(Mono.fromCallable(() -> new FileRecord(
                            e.name(),
                            e.filename(),
                            e.headers().getContentLength(),
                            tempFile
                        )));
                  } catch (IOException e2) {
                    return Mono.error(e2);
                  }
                }
              }
              return events
                  .map(PartEvent::content)
                  .doOnNext(DataBufferUtils::release)
                  .then(Mono.empty());
            }, false))
            .collect(Multipart::new, (container, record) -> {
              if (record instanceof FormRecord x) {
                container.body = x.value();
              } else if (record instanceof FileRecord x) {
                container.files.put(x.name(), x);
              }
            })
            .flatMap(container -> JPMono.fromCallable(() -> {
                      T builder = builderFunc.build(jpClass, container.body, auth);

                      Collection<FileChannel> channelList = new ArrayList<>();
                      try {
                        Map<String, JpRereadInputStream> files = new HashMap<>(container.files.size());
                        for (var entry : container.files.entrySet()) {
                          FileRecord file = entry.getValue();

                          FileChannel channel = FileChannel.open(file.tempFile(), StandardOpenOption.READ);
                          channelList.add(channel);

                          files.put(entry.getKey(), new JpFileChannel(file.filename(), file.contentLength(), channel));
                        }
                        return uploadFunc.append(builder, files);
                      } finally {
                        for (FileChannel channel : channelList) {
                          try {
                            channel.close();
                          } catch (Exception e) {
                            LOG.error(e.getMessage(), e);
                          }
                        }
                        for (FileRecord fileRecord : container.files.values()) {
                          try {
                            delete(fileRecord.tempFile());
                          } catch (Exception e) {
                            LOG.error(e.getMessage(), e);
                          }
                        }
                      }
                    })
                    .flatMap(builder -> executorFunc.append(builder)
                        .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                        .onErrorResume(JPClassNotFoundException.class, e -> Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage())))
                        .onErrorResume(JPObjectNotFoundException.class, e -> Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage())))
                        .map(object -> getJsonJPObjectService().toJsonJPObject(object, swe))
                    )
            )
        );
  }

  private Mono<JpInputStream> getStreamValue(FilePart part) {
    return JPMono.fromCallable(() -> part)
        .flatMap(x -> uploadInputStreamService.read(x));
  }

  private void delete(Path file) {
    if (file == null) {
      return;
    }
    try {
      Files.deleteIfExists(file);
    } catch (Exception e) {
      file.toFile().deleteOnExit();
      LOG.error(e.getMessage(), e);
    }
  }
}
