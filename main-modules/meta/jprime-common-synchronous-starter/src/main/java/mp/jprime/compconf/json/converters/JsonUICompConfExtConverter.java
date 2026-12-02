package mp.jprime.compconf.json.converters;

import mp.jprime.compconf.JpCompConf;
import mp.jprime.compconf.json.beans.JsonCompConfExtSettings;
import org.springframework.stereotype.Service;

/**
 * Сервис конвертации настроек конфигуратора компонент: API-бин в REST-JSON и обратно
 */
@Service
public final class JsonUICompConfExtConverter extends JsonUICompConfBaseConverter {
  /**
   * Конвертация {@link JpCompConf} -> {@link JsonCompConfExtSettings}
   */
  public JsonCompConfExtSettings toJson(JpCompConf bean) {
    if (bean == null) {
      return null;
    }
    JsonCompConfExtSettings result = new JsonCompConfExtSettings();
    fill(result, bean.getSettings());
    result.setSetValues(bean.isSetValues());
    result.setValues(bean.getValues());
    return result;
  }
}
