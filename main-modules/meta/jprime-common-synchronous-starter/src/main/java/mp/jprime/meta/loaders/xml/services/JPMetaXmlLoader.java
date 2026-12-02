package mp.jprime.meta.loaders.xml.services;

import mp.jprime.exceptions.JPRuntimeException;
import mp.jprime.formats.JPStringFormat;
import mp.jprime.meta.JPAttr;
import mp.jprime.meta.JPClass;
import mp.jprime.meta.JPMetaLoader;
import mp.jprime.meta.beans.*;
import mp.jprime.meta.loaders.xml.JPMetaXmlResources;
import mp.jprime.meta.loaders.xml.beans.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import tools.jackson.dataformat.xml.XmlMapper;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Загрузка метаинформации из xml
 */
@Service
public class JPMetaXmlLoader implements JPMetaLoader {
  private final Collection<JPMetaXmlResources> resources;

  public JPMetaXmlLoader(@Autowired(required = false) Collection<JPMetaXmlResources> resources) {
    this.resources = resources;
  }

  @Override
  public Collection<JPClass> load() {
    if (resources == null || resources.isEmpty()) {
      return Collections.emptyList();
    }
    Collection<JPClass> result = new ArrayList<>();
    for (JPMetaXmlResources resource : resources) {
      result.addAll(xmlLoad(resource.getResources()));
    }
    return result;
  }

  private Collection<JPClass> xmlLoad(Collection<Resource> resources) {
    if (resources == null || resources.isEmpty()) {
      return Collections.emptyList();
    }
    XmlMapper xmlMapper = new XmlMapper();

    Collection<JPClass> result = new ArrayList<>();

    for (Resource res : resources) {
      try (InputStream is = res.getInputStream()) {
        XmlJpClasses xmlJpClasses = xmlMapper.readValue(is, XmlJpClasses.class);
        if (xmlJpClasses == null || xmlJpClasses.getJpClasses() == null) {
          continue;
        }
        for (XmlJpClass cls : xmlJpClasses.getJpClasses()) {
          XmlJpAttrs bAttrs = cls.getJpAttrs();
          XmlJpAttr[] attrs = bAttrs != null ? bAttrs.getJpAttrs() : null;
          if (attrs == null) {
            continue;
          }
          Collection<JPAttr> newAttrs = new ArrayList<>(attrs.length);
          for (XmlJpAttr attr : attrs) {
            String code = attr.getCode();
            String name = attr.getName();
            JPType type = JPType.getType(attr.getType());

            JPStringFormat stringFormat = JPStringFormat.getType(attr.getStringFormat());
            String stringMask = attr.getStringMask();
            String descr = attr.getDescription();
            XmlJpFile jpFile = attr.getRefJpFile();
            XmlJpSimpleFraction simpleFraction = attr.getSimpleFraction();
            XmlJpMoney money = attr.getMoney();
            XmlJpGeometry geometry = attr.getGeometry();

            if (type == null) {
              continue;
            }

            newAttrs.add(JPAttrBean.newBuilder()
                .guid(attr.getGuid())
                .type(attr.getType())
                .stringFormat(stringFormat != JPStringFormat.NONE ? stringFormat : null)
                .stringMask(stringMask != null && !stringMask.isBlank() ? stringMask : null)
                .length(attr.getLength())
                .identifier(attr.isIdentifier())
                .mandatory(attr.isMandatory())
                .qName(attr.getQName())
                .jpPackage(attr.getJpPackage())
                .name(name != null ? name : descr)
                .shortName(attr.getShortName())
                .description(descr)
                .code(code)
                .jpClassCode(cls.getCode())
                // Настройка ссылки класс+атрибут
                .refJpClass(attr.getRefJpClass())
                .refJpAttr(attr.getRefJpAttr())
                // Настройка виртуальной ссылки
                .virtualReference(
                    JPVirtualPathBean.newInstance(
                        attr.getVirtualReference(), attr.getVirtualType()
                    )
                )
                // Настройка файла
                .refJpFile(
                    type != JPType.FILE || jpFile == null ||
                        jpFile.getStorageCode() == null || jpFile.getStorageFilePath() == null ||
                        jpFile.getStorageCode().isEmpty() || jpFile.getStorageFilePath().isEmpty() ? null :
                        JPFileBean.newBuilder(code)
                            .storageCode(jpFile.getStorageCode())
                            .storageFilePath(jpFile.getStorageFilePath())
                            .storageCodeAttrCode(jpFile.getStorageCodeAttrCode())
                            .storageFilePathAttrCode(jpFile.getStorageFilePathAttrCode())
                            .fileTitleAttrCode(jpFile.getFileTitleAttrCode())
                            .fileExtAttrCode(jpFile.getFileExtAttrCode())
                            .fileSizeAttrCode(jpFile.getFileSizeAttrCode())
                            .fileDateAttrCode(jpFile.getFileDateAttrCode())
                            .fileInfoAttrCode(jpFile.getFileInfoAttrCode())
                            .fileStampAttrCode(jpFile.getFileStampAttrCode())
                            .build()
                )
                // Настройка простой дроби
                .simpleFraction(
                    type != JPType.SIMPLEFRACTION || simpleFraction == null ? null :
                        JPSimpleFractionBean.newBuilder(code)
                            .integerAttrCode(simpleFraction.getIntegerAttrCode())
                            .denominatorAttrCode(simpleFraction.getDenominatorAttrCode())
                            .build()
                )
                // Настройка денежного типа
                .money(
                    type != JPType.MONEY || money == null ? null : JPMoneyBean.of(money.getCurrencyCode())
                )
                // Настройка пространственных данных
                .geometry(
                    type != JPType.GEOMETRY || geometry == null ? null :
                        JPGeometryBean.newBuilder()
                            .srid(geometry.getSrid())
                            .build()
                )
                .signAttrCode(attr.getSignAttrCode())
                .actionLog(attr.isActionLog() == null || attr.isActionLog())
                .build());
          }
          String name = cls.getName();
          String shortName = cls.getShortName();
          String descr = cls.getDescription();

          Collection<String> tags = Collections.emptyList();
          String[] xmlTags = cls.getTags() != null ? cls.getTags().getTags() : null;
          if (xmlTags != null && xmlTags.length > 0) {
            tags = Stream.of(xmlTags)
                .filter(Objects::nonNull)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
          }

          Map<String, String> rootProps = new HashMap<>();
          XmlJpRootProp[] xmlProps = cls.getRootProps() != null ? cls.getRootProps().getRootProp() : null;
          if (xmlProps != null) {
            for (XmlJpRootProp xmlProp : xmlProps) {
              String prop = xmlProp.getProp();
              String attr = xmlProp.getAttr();
              if (StringUtils.isBlank(prop) || StringUtils.isBlank(attr)) {
                continue;
              }
              rootProps.put(prop, attr);
            }
          }

          JPClass newCls = JPClassBean.newBuilder()
              .guid(cls.getGuid())
              .code(cls.getCode())
              .qName(cls.getQName())
              .tags(tags)
              .rootProps(rootProps)
              .jpPackage(cls.getJpPackage())
              .inner(cls.isInner())
              .actionLog(cls.isActionLog() == null || cls.isActionLog())
              .name(name != null ? name : descr)
              .shortName(shortName)
              .description(descr)
              .shortName(cls.getShortName())
              .description(cls.getDescription())
              .attrs(newAttrs)
              .build();

          result.add(newCls);
        }
      } catch (Exception e) {
        throw JPRuntimeException.wrapException("Unable to load xml meta resource: " + Objects.toString(res.getFilename(), "unknown"), e);
      }
    }
    return result;
  }
}