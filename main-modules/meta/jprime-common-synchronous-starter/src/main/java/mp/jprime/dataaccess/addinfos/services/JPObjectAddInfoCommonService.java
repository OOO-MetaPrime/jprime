package mp.jprime.dataaccess.addinfos.services;

import mp.jprime.dataaccess.addinfos.AddInfo;
import mp.jprime.dataaccess.addinfos.JPObjectAddInfoParams;
import mp.jprime.dataaccess.addinfos.JPObjectAddInfoProvider;
import mp.jprime.dataaccess.addinfos.JPObjectAddInfoService;
import mp.jprime.meta.JPClass;
import mp.jprime.meta.services.JPMetaStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Логика работы с дополнительными сведениями об объекте
 */
@Service
public final class JpObjectAddInfoCommonService implements JPObjectAddInfoService {
  private final JPMetaStorage metaStorage;
  private final Collection<JPObjectAddInfoProvider> providers;

  private JpObjectAddInfoCommonService(
      @Autowired JPMetaStorage metaStorage,
      @Autowired(required = false) Collection<JPObjectAddInfoProvider> providers
  ) {
    this.metaStorage = metaStorage;
    this.providers = providers != null ? providers : Collections.emptyList();
  }


  @Override
  public Collection<AddInfo> getAddInfo(JPObjectAddInfoParams params) {
    String jpClassCode = params.getJpClassCode();
    JPClass jpClass = jpClassCode != null ? metaStorage.getJPClassByCode(jpClassCode) : null;
    Object id = params.getId();
    if (jpClass == null || id == null) {
      return Collections.emptyList();
    }
    return get(params);
  }

  private Collection<AddInfo> get(JPObjectAddInfoParams params) {
    return Stream.of(providers)
        .flatMap(Collection::stream)
        .map(x -> x.getAddInfo(params))
        .flatMap(Collection::stream)
        .collect(Collectors.toList());
  }
}
