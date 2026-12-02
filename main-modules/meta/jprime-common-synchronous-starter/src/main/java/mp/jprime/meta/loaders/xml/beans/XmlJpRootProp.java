package mp.jprime.meta.loaders.xml.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class XmlJpRootProp {
  private String prop;
  private String attr;

  public String getProp() {
    return prop;
  }

  public void setProp(String prop) {
    this.prop = prop;
  }

  public String getAttr() {
    return attr;
  }

  public void setAttr(String attr) {
    this.attr = attr;
  }

  @Override
  public String toString() {
    return "XmlJpRootProp{" +
        "prop='" + prop + '\'' +
        ",attr='" + attr + '\'' +
        '}';
  }
}
