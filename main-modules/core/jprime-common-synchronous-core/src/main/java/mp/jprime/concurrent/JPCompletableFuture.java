package mp.jprime.concurrent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * Обертка над CompletableFuture с использованием JPForkJoinPoolService
 */
public final class JPCompletableFuture {
  private static final Logger LOG = LoggerFactory.getLogger(JPCompletableFuture.class);

  /**
   * Вызов runAsync на пуле JPForkJoinPoolService
   *
   * @param runnable Runnable
   * @return CompletableFuture
   */
  public static CompletableFuture<Void> runAsync(Runnable runnable) {
    return CompletableFuture.runAsync(() -> {
      try {
        runnable.run();
      } catch (Exception e) {
        LOG.error(e.getMessage(), e);
      }
    }, JPForkJoinPoolService.pool());
  }

  /**
   * Вызов supplyAsync на пуле JPForkJoinPoolService
   *
   * @param supplier Supplier
   * @return CompletableFuture
   */
  public static <U> CompletableFuture<U> supplyAsync(Supplier<U> supplier) {
    return CompletableFuture.supplyAsync(supplier, JPForkJoinPoolService.pool());
  }
}
