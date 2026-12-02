package mp.jprime.events;

import mp.jprime.concurrent.JPForkJoinPoolService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ApplicationEventMulticaster;
import org.springframework.context.event.SimpleApplicationEventMulticaster;

/**
 * Переопределение стандартного механизма Spring для рассылки событий, чтобы слушатели @EventListener
 * выполнялись асинхронно в отдельном пуле потоков.
 */
@Configuration
public class AsynchronousEventsConfig {
  @Bean(name = "applicationEventMulticaster")
  public ApplicationEventMulticaster simpleApplicationEventMulticaster() {
    SimpleApplicationEventMulticaster eventMulticaster = new SimpleApplicationEventMulticaster();
    eventMulticaster.setTaskExecutor(JPForkJoinPoolService.asyncPool());
    return eventMulticaster;
  }
}
