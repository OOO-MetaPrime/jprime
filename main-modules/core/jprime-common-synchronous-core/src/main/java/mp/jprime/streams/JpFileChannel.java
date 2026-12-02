package mp.jprime.streams;

import mp.jprime.exceptions.JPRuntimeException;
import org.apache.commons.io.input.CloseShieldInputStream;
import org.apache.commons.io.input.NullInputStream;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;

/**
 * JpFileChannel
 */
public final class JpFileChannel implements JpRereadInputStream {
  private final String name;
  private final String extension;
  private final String nameWithoutExtension;
  private final Long bytes;
  private final FileChannel channel;

  public JpFileChannel(String name, Long bytes, FileChannel channel) {
    this.name = name;
    this.bytes = bytes;
    if (name != null) {
      int dotIndex = name.lastIndexOf('.');
      this.extension = (dotIndex == -1) ? StringUtils.EMPTY : name.substring(dotIndex + 1);
      this.nameWithoutExtension = (dotIndex == -1) ? name : name.substring(0, dotIndex);
    } else {
      this.extension = null;
      this.nameWithoutExtension = null;
    }
    this.channel = channel;
  }

  @Override
  public InputStream getInputStream() {
    if (this.channel == null) {
      return new NullInputStream();
    }
    try {
      channel.position(0);
      return CloseShieldInputStream.wrap(Channels.newInputStream(channel));
    } catch (Exception e) {
      throw JPRuntimeException.wrapException(e);
    }
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public Long getBytes() {
    return bytes;
  }

  @Override
  public String getNameWithoutExtension() {
    return nameWithoutExtension;
  }

  @Override
  public String getFileExtension() {
    return extension;
  }

  @Override
  public void close() {
    try {
      if (channel != null) {
        channel.close();
      }
    } catch (Exception e) {
      throw new JPRuntimeException(e.getMessage(), e);
    }
  }
}
