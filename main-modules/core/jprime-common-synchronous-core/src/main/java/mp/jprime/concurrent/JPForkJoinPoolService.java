package mp.jprime.concurrent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * {@link ForkJoinPool} для решений на базе JPrime
 * <p/>
 * Рекомендуется к использованию для запуска асинхронных операций
 */
public final class JPForkJoinPoolService {
  private static final Logger LOG = LoggerFactory.getLogger(JPForkJoinPoolService.class);

  private final static int MAX_POOL_PARALLELISM = 64;
  private final static ForkJoinPool POOL = of("JPForkJoinWorker", MAX_POOL_PARALLELISM);
  private final static ForkJoinPool ASYNC_POOL = ofAsync("JPForkAsyncWorker", MAX_POOL_PARALLELISM);

  /*
  static {
    // Запускаем периодический мониторинг в отдельном потоке
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
      Thread t = new Thread(r, "fjp-monitor");
      t.setDaemon(true); // чтобы не мешать выходу из приложения
      return t;
    });

    scheduler.scheduleAtFixedRate(() -> {
      int poolSize = ASYNC_POOL.getPoolSize();
      int activeThreads = ASYNC_POOL.getActiveThreadCount();
      int idleThreads = poolSize - activeThreads;
      long queuedTasks = ASYNC_POOL.getQueuedTaskCount();

      LOG.error("FJP Monitor -> Всего потоков: {}, Занято: {}, Свободно: {}, Задач в очереди: {}",
          poolSize, activeThreads, idleThreads, queuedTasks);

    }, 0, 500, TimeUnit.MILLISECONDS);
  }
  */

  private static ForkJoinPool of(String prefix, int parallelism) {
    return new ForkJoinPool(
        Math.min(parallelism, Runtime.getRuntime().availableProcessors()),
        new JPForkJoinWorkerThreadFactory(prefix),
        null,
        false
    );
  }

  private static ForkJoinPool ofAsync(String prefix, int parallelism) {
    return new ForkJoinPool(
        Math.min(parallelism, Runtime.getRuntime().availableProcessors()),
        new JPForkJoinWorkerThreadFactory(prefix),
        null,
        true
    );
  }

  /**
   * Возвращает {@link ForkJoinPool}
   *
   * @return {@link ForkJoinPool}
   */
  public static ForkJoinPool pool() {
    return POOL;
  }

  /**
   * Возвращает {@link ForkJoinPool}
   *
   * @return {@link ForkJoinPool}
   */
  public static ForkJoinPool asyncPool() {
    return ASYNC_POOL;
  }

  /**
   * Возвращает {@link ForkJoinPool} с указанным параллелизмом, но не более {@link Runtime#availableProcessors}
   *
   * @param name        имя группы потоков
   * @param parallelism параллелизм
   * @return {@link ForkJoinPool}
   */
  public static ForkJoinPool pool(String name, int parallelism) {
    return of(name, parallelism);
  }

  private static final class JPForkJoinWorkerThreadFactory implements ForkJoinPool.ForkJoinWorkerThreadFactory {
    private final AtomicInteger sequence = new AtomicInteger(1);
    private final String prefix;

    private JPForkJoinWorkerThreadFactory(String prefix) {
      this.prefix = prefix;
    }

    public ForkJoinWorkerThread newThread(ForkJoinPool pool) {
      return new JPForkJoinWorkerThread(prefix + '-' + sequence.getAndIncrement(), pool);
    }
  }

  private static final class JPForkJoinWorkerThread extends ForkJoinWorkerThread {
    JPForkJoinWorkerThread(String name, ForkJoinPool pool) {
      super(pool);
      this.setName(name);
      this.setContextClassLoader(this.getClass().getClassLoader());
    }
  }
}
