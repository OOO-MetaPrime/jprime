package mp.jprime.meta.loaders.xml.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.Arrays;

@JsonIgnoreProperties(ignoreUnknown = true)
public class XmlJpRootProps {
  @JacksonXmlProperty(localName = "rootProp")
  @JacksonXmlElementWrapper(useWrapping = false)
  private XmlJpRootProp[] rootProp;

  public XmlJpRootProp[] getRootProp() {
    return rootProp;
  }

  public void setRootProp(XmlJpRootProp[] rootProp) {
    this.rootProp = rootProp;
  }

  @Override
  public String toString() {
    return "XmlJpRootProps{" +
        "rootProps=" + Arrays.toString(rootProp) +
        '}';
  }
}
