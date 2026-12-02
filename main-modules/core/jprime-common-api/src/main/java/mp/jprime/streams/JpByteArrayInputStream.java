package mp.jprime.streams;

import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * JpRereadInputStream
 */
public final class JpByteArrayInputStream implements JpRereadInputStream {
  private final String name;
  private final String extension;
  private final String nameWithoutExtension;
  private final Long bytes;
  private final byte[] array;

  public JpByteArrayInputStream(String name, byte[] array) {
    this.name = name;
    if (name != null) {
      int dotIndex = name.lastIndexOf('.');
      this.extension = (dotIndex == -1) ? StringUtils.EMPTY : name.substring(dotIndex + 1);
      this.nameWithoutExtension = (dotIndex == -1) ? name : name.substring(0, dotIndex);
    } else {
      this.extension = null;
      this.nameWithoutExtension = null;
    }
    this.bytes = (long) array.length;
    this.array = array;
  }

  @Override
  public InputStream getInputStream() {
    return new ByteArrayInputStream(array);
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

  }
}
