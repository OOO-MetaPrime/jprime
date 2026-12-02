package mp.jprime.imex.csvwriter.services;

import mp.jprime.concurrent.JPCompletableFuture;
import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.security.AuthInfo;
import mp.jprime.streams.JpPipedInputStream;
import mp.jprime.streams.JpPipedOutputStream;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.Collection;

/**
 * Выгрузка строк в CSV
 */
public class JPStringCsvWriter extends JPCsvBaseWriter<String[]> {
  private static final Logger LOG = LoggerFactory.getLogger(JPStringCsvWriter.class);

  private JPStringCsvWriter(OutputStream os, JPCsvBaseWriterSettings settings) {
    super(os, settings);
  }

  public static InputStream writeCsv(Collection<String[]> values) {
    return writeCsv(values, null);
  }

  public static InputStream writeCsv(Collection<String[]> values, JPCsvBaseWriterSettings settings) {
    try {
      JpPipedOutputStream os = new JpPipedOutputStream();
      JpPipedInputStream is = new JpPipedInputStream(os);
      JPCompletableFuture.runAsync(() -> {
        try (JPStringCsvWriter writer = new JPStringCsvWriter(os, settings)) {
          writer.write(values);
        } catch (Exception e) {
          LOG.error("CSV write error", e);
          throw new JPRuntimeException(e);
        } finally {
          IOUtils.closeQuietly(os);
        }
      });
      return is;
    } catch (Exception e) {
      throw new JPRuntimeException(e);
    }
  }

  @Override
  protected Collection<String[]> toBatch(Collection<String[]> values, AuthInfo authInfo) {
    return values;
  }

}
