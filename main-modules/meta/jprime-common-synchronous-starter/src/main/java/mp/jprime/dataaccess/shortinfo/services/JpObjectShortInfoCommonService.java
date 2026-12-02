package mp.jprime.dataaccess.shortinfo.services;

import mp.jprime.application.JPApplicationShutdownManager;
import mp.jprime.dataaccess.shortinfo.JpObjectShortInfo;
import mp.jprime.dataaccess.shortinfo.JpObjectShortInfoParams;
import mp.jprime.dataaccess.shortinfo.JpObjectShortInfoService;
import mp.jprime.dataaccess.shortinfo.JpShortInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public final class JpObjectShortInfoCommonService implements JpObjectShortInfoService {
  private static final Logger LOG = LoggerFactory.getLogger(JpObjectShortInfoCommonService.class);

  private final Map<String, JpObjectShortInfo> infos;

  private JpObjectShortInfoCommonService(
      @Autowired JPApplicationShutdownManager shutdownManager,
      @Autowired(required = false) Collection<JpObjectShortInfo> infos) {
    Map<String, JpObjectShortInfo> cache = new HashMap<>();
    if (infos != null) {
      for (JpObjectShortInfo info : infos) {
        Collection<String> jpClasses = info.getJpClasses();
        if (jpClasses == null || jpClasses.isEmpty()) {
          continue;
        }
        for (String jpClass : jpClasses) {
          if (cache.containsKey(jpClass)) {
            LOG.error("Error duplication JPObjectShortInfo for jpClass {}", jpClass);
            shutdownManager.exitWithError();
          }
          cache.put(jpClass, info);
        }
      }
    }
    this.infos = cache;
  }

  @Override
  public JpShortInfo getShortInfo(JpObjectShortInfoParams params) {
    JpObjectShortInfo info = params != null ? infos.get(params.getJpClassCode()) : null;
    return info != null ? info.getInfo(params) : null;
  }
}
