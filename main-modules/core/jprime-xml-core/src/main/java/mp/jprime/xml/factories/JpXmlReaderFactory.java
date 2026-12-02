package mp.jprime.xml.factories;

import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

/**
 * Фабрика безопасных namespace-aware XMLReader (Apache Xerces) для парсинга непроверенного XML.
 * Reader явно настроен против XXE: запрещены DOCTYPE, внешние сущности и загрузка внешних DTD.
 */
public final class JpXmlReaderFactory {
  private JpXmlReaderFactory() {
  }

  /**
   * Создает безопасный namespace-aware XMLReader
   *
   * @return XMLReader
   */
  public static XMLReader createSecured() throws ParserConfigurationException, SAXException {
    SAXParserFactory factory = SAXParserFactory.newInstance(
        "org.apache.xerces.jaxp.SAXParserFactoryImpl", JpXmlReaderFactory.class.getClassLoader()
    );
    // namespaceAware обязателен: без него имена элементов не сопоставляются со схемой
    factory.setNamespaceAware(true);
    XMLReader reader = factory.newSAXParser().getXMLReader();

    reader.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    reader.setFeature("http://xml.org/sax/features/external-general-entities", false);
    reader.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
    reader.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

    try {
      reader.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
    } catch (Exception ignored) {
      // Свойства могут быть недоступны для некоторых SAX-фабрик — это нормально
    }
    try {
      reader.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
    } catch (Exception ignored) {
      // Свойства могут быть недоступны для некоторых SAX-фабрик — это нормально
    }
    try {
      // протоколы по которым разрешена загрузка import схем
      reader.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file,jar,nested");
    } catch (Exception ignored) {
      // Свойства могут быть недоступны для некоторых SAX-фабрик — это нормально
    }

    try {
      reader.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    } catch (Exception ignored) {
      // Свойства могут быть недоступны для некоторых SAX-фабрик — это нормально
    }
    return reader;
  }
}
