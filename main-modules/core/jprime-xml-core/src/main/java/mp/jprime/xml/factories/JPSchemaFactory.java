package mp.jprime.xml.factories;

import mp.jprime.xml.exceptions.JPXsdValidationException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.Resource;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.ls.LSInput;
import org.w3c.dom.ls.LSResourceResolver;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Фабрика XSD-схемы
 */
public final class JpSchemaFactory {
  /**
   * Свойство локали сообщений валидации Apache Xerces
   */
  public static final String LOCALE_PROPERTY = "http://apache.org/xml/properties/locale";

  /**
   * Локаль сообщений валидации (русские сообщения из XMLSchemaMessages_ru.properties)
   */
  public static final Locale MESSAGES_LOCALE = Locale.forLanguageTag("ru");

  private JpSchemaFactory() {
  }

  /**
   * Получить объект правил XSD
   *
   * @param scheme расположение схемы
   * @return объект правил XSD
   */
  public static Schema getSchema(Resource scheme) {
    try {
      return getSchema(scheme.getURL());
    } catch (IOException e) {
      throw new JPXsdValidationException(e);
    }
  }

  /**
   * Получить объект правил XSD
   *
   * @param schemas XSD-схемы
   * @return объект правил XSD
   */
  public static Schema getSchema(Map<String, byte[]> schemas) {
    if (schemas == null || schemas.isEmpty()) {
      return null;
    }

    try {
      Collection<Source> sources = new ArrayList<>();
      for (Map.Entry<String, byte[]> entry : schemas.entrySet()) {
        sources.add(new StreamSource(new ByteArrayInputStream(entry.getValue())));
      }

      return JpSchema.newInstance(setResourceResolver(newSecuritySchemaFactory(), schemas).newSchema(sources.toArray(new Source[0])));
    } catch (Exception e) {
      throw new JPXsdValidationException("Error parsing xsd schemas to validate. " + e.getMessage(), e);
    }
  }

  /**
   * Получить схемы из zip-архива
   *
   * @param zipStream zip-архив
   * @return схемы
   */
  public static Map<String, byte[]> getSchemaSources(InputStream zipStream) {
    Map<String, byte[]> schemas = new HashMap<>();
    try (ZipInputStream zis = new ZipInputStream(zipStream)) {
      ZipEntry entry;
      while ((entry = zis.getNextEntry()) != null) {
        if (entry.getName().endsWith("xsd")) {
          byte[] b = readContent(zis);
          schemas.put(JpSchemaFactory.getNamespace(b), b);
        }
      }
    } catch (Exception e) {
      throw new JPXsdValidationException("Error getting xsd schemas to validate request. " + e.getMessage(), e);
    }
    return schemas;
  }

  /**
   * Получить namespace из XSD
   *
   * @param schema XSD
   * @return namespace
   * @throws Exception ошибка обработки
   */
  public static String getNamespace(byte[] schema) throws Exception {
    DocumentBuilder builder = JPDocumentBuilderFactory.newInstance().newDocumentBuilder();
    Document doc = builder.parse(new ByteArrayInputStream(schema));

    Node schemaNode = doc.getDocumentElement();
    NamedNodeMap attributes = schemaNode.getAttributes();
    Node targetNamespaceAttr = attributes.getNamedItem("targetNamespace");
    String targetNamespace = targetNamespaceAttr.getNodeValue();
    if (StringUtils.isBlank(targetNamespace)) {
      throw new IllegalStateException("Don't found targetNamespace");
    }
    return targetNamespace;
  }

  private static Schema getSchema(URL schema) {
    if (schema == null) {
      return null;
    }
    try {
      return JpSchema.newInstance(newSecuritySchemaFactory().newSchema(schema));
    } catch (SAXParseException e) {
      throw new JPXsdValidationException("Ошибка получения xsd-правил{" + e.getSystemId() + "}: " + e.getMessage(), e);
    } catch (Exception e) {
      throw new JPXsdValidationException("Ошибка получения xsd-правил: " + e.getMessage(), e);
    }
  }

  private static byte[] readContent(ZipInputStream zis) {
    byte[] contents = new byte[8192];
    try (ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
      int direct;
      while ((direct = zis.read(contents, 0, contents.length)) >= 0) {
        buffer.write(contents, 0, direct);
      }
      return buffer.toByteArray();
    } catch (IOException e) {
      throw new JPXsdValidationException("Error reading content from xsd schemas to validate request. " + e.getMessage(), e);
    }
  }

  private static SchemaFactory newSecuritySchemaFactory() {
    // Apache Xerces вместо встроенного в JDK: для него доступна русская локализация сообщений валидации
    // (org/apache/xerces/impl/msg/XMLSchemaMessages_ru.properties в resources модуля)
    SchemaFactory schemaFactory = SchemaFactory.newInstance(
        XMLConstants.W3C_XML_SCHEMA_NS_URI,
        "org.apache.xerces.jaxp.validation.XMLSchemaFactory",
        JpSchemaFactory.class.getClassLoader()
    );
    try {
      schemaFactory.setProperty(LOCALE_PROPERTY, MESSAGES_LOCALE);
    } catch (Exception ignored) {
      // Свойство может быть недоступно — тогда используется локаль по умолчанию
    }
    try {
      schemaFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
    } catch (Exception ignored) {
      // Свойства могут быть недоступны для некоторых SAX-фабрик — это нормально
    }
    try {
      schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
    } catch (Exception ignored) {
      // Свойства могут быть недоступны для некоторых SAX-фабрик — это нормально
    }
    try {
      // протоколы по которым разрешена загрузка import схем (поддерживается не всеми реализациями)
      schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file,jar,nested");
    } catch (Exception ignored) {
      // Свойства могут быть недоступны для некоторых SAX-фабрик — это нормально
    }
    // Apache Xerces не поддерживает accessExternalSchema, поэтому ограничение протоколов
    // импортируемых схем реализуется резолвером: сетевые схемы (http, https и пр.) запрещены
    schemaFactory.setResourceResolver(new LocalSchemaOnlyResolver());


    try {
      schemaFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    } catch (Exception ignored) {
      // Свойства могут быть недоступны для некоторых SAX-фабрик — это нормально
    }
    // factory.setFeature("http://xml.org/sax/features/external-general-entities", false); // unsupported
    // factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false); // unsupported
    return schemaFactory;
  }

  private static SchemaFactory setResourceResolver(SchemaFactory schemaFactory, Map<String, byte[]> schemas) {
    schemaFactory.setResourceResolver(new RXLSResourceResolver(schemas));
    return schemaFactory;
  }

  /**
   * Резолвер, запрещающий загрузку импортируемых схем по сетевым протоколам (http, https и пр.).
   * Разрешены только локальные схемы (file, jar, nested), они загружаются стандартным механизмом Xerces.
   * <p/>
   * Причина: Apache Xerces не поддерживает JAXP-свойство accessExternalSchema
   */
  private static final class LocalSchemaOnlyResolver implements LSResourceResolver {
    /**
     * Разрешенные протоколы загрузки внешних схем
     */
    private static final Set<String> ALLOWED_PROTOCOLS = Set.of("file", "jar", "nested");

    @Override
    public LSInput resolveResource(String type, String namespaceURI, String publicId, String systemId, String baseURI) {
      if (systemId == null || systemId.isBlank()) {
        return null;
      }
      String scheme = resolveScheme(systemId, baseURI);
      if (scheme != null && !ALLOWED_PROTOCOLS.contains(scheme)) {
        throw new JPXsdValidationException("Загрузка xsd-схемы по протоколу \"" + scheme + "\" запрещена: " + systemId);
      }
      return null;
    }

    private String resolveScheme(String systemId, String baseURI) {
      try {
        URI uri = new URI(systemId);
        if (!uri.isAbsolute() && baseURI != null) {
          uri = URI.create(baseURI).resolve(uri);
        }
        return uri.getScheme();
      } catch (Exception e) {
        return null;
      }
    }
  }

  /**
   * Вспомогательный класс для перенаправления ссылок на внешние(относительно xsd которая в процессе парсинга) ресурсы.
   * <p/>
   * Для валидации используется архив с xsd схемами для определенного Вида сведений. В архиве может быть от 1 до N xsd схем.
   * В процессе создания Schema (класс содержащий все xsd схемы из архива), из архива по очереди выгружаются xsd и добавляются в Schema.
   * Порядок их загрузки важен и влияет на успех валидации.
   * <p/>
   * <i>
   * Но может случиться такой кейс:<br/>
   * a.xsd вложена в b.xsd.
   * Если b.xsd будет загружена раньше чем a.xsd. То валидация закончится ошибкой. Так как внутри b.xsd есть импорт a.xsd, а она еще не загружена.
   * </i>
   * <p/>
   * Именно для того, чтобы не заботится порядком загрузки схем используется данный класс.<br/>
   * Он заранее загружает все xsd схемы в мапу с ключом-namespace(соответствующим xsd схеме).
   * <p>
   * <p/><i>
   * Продолжая пример выше:<br/>
   * И если при загрузке b.xsd, a.xsd еще не будет загружена и соответственно найдена, то метод resourceResolver()
   * выдаст уже имеющийся у него a.xsd.
   * </i>
   */
  private record RXLSResourceResolver(Map<String, byte[]> schemas) implements LSResourceResolver {
    @Override
    public LSInput resolveResource(String type, String namespaceURI, String publicId, String systemId, String baseURI) {
      if (schemas.containsKey(namespaceURI)) {
        return new RXLSInput(systemId, baseURI, publicId, schemas.get(namespaceURI));
      }
      throw new JPXsdValidationException("Not found imported xsd schema with namespace={" + namespaceURI + "}.");
    }
  }

  /**
   * Объект обертка для xsd схемы
   */
  private record RXLSInput(String systemId, String baseUri, String publicId, byte[] schema) implements LSInput {
    @Override
    public Reader getCharacterStream() {
      return null;
    }

    @Override
    public void setCharacterStream(Reader characterStream) {

    }

    @Override
    public InputStream getByteStream() {
      return new ByteArrayInputStream(schema);
    }

    @Override
    public void setByteStream(InputStream byteStream) {

    }

    @Override
    public String getStringData() {
      return null;
    }

    @Override
    public void setStringData(String stringData) {

    }

    @Override
    public String getSystemId() {
      return systemId;
    }

    @Override
    public void setSystemId(String systemId) {

    }

    @Override
    public String getPublicId() {
      return publicId;
    }

    @Override
    public void setPublicId(String publicId) {

    }

    @Override
    public String getBaseURI() {
      return baseUri;
    }

    @Override
    public void setBaseURI(String baseURI) {

    }

    @Override
    public String getEncoding() {
      return StandardCharsets.UTF_8.name();
    }

    @Override
    public void setEncoding(String encoding) {

    }

    @Override
    public boolean getCertifiedText() {
      return false;
    }

    @Override
    public void setCertifiedText(boolean certifiedText) {

    }
  }
}
