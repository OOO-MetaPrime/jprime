package mp.jprime.utils;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class JPCollectionUtilsTest {
  @Test
  void shouldSplitIntoFullBatches() {
    Collection<Integer> source = List.of(1, 2, 3, 4, 5, 6);

    Collection<Collection<Integer>> batches = JPCollectionUtils.partition(source, 2);

    Assertions.assertThat(batches).containsExactly(
        List.of(1, 2),
        List.of(3, 4),
        List.of(5, 6)
    );
  }

  @Test
  void shouldCreateSmallerLastBatch() {
    Collection<Integer> source = List.of(1, 2, 3, 4, 5);

    Collection<Collection<Integer>> batches = JPCollectionUtils.partition(source, 2);

    Assertions.assertThat(batches).containsExactly(
        List.of(1, 2),
        List.of(3, 4),
        List.of(5)
    );
  }

  @Test
  void shouldReturnOneBatchWhenSizeEqualsBatchSize() {
    Collection<String> source = List.of("a", "b", "c");

    Collection<Collection<String>> batches = JPCollectionUtils.partition(source, 3);

    Assertions.assertThat(batches).containsExactly(List.of("a", "b", "c"));
  }

  @Test
  void shouldReturnOneBatchWhenSizeIsLessThanBatchSize() {
    Collection<String> source = List.of("a", "b");

    Collection<Collection<String>> batches = JPCollectionUtils.partition(source, 10);

    Assertions.assertThat(batches).containsExactly(List.of("a", "b"));
  }

  @Test
  void shouldReturnEmptyResultForEmptyCollection() {
    Collection<Integer> source = Collections.emptyList();

    Collection<Collection<Integer>> batches = JPCollectionUtils.partition(source, 3);

    Assertions.assertThat(batches).isEmpty();
  }

  @Test
  void shouldPreserveOrder() {
    Collection<Integer> source = List.of(5, 4, 3, 2, 1);

    Collection<Collection<Integer>> batches = JPCollectionUtils.partition(source, 2);

    Assertions.assertThat(batches).containsExactly(
        List.of(5, 4),
        List.of(3, 2),
        List.of(1)
    );
  }

  @Test
  void shouldSupportSetAsSource() {
    Set<Integer> source = Set.of(1, 2, 3, 4);

    Collection<Collection<Integer>> batches = JPCollectionUtils.partition(source, 2);

    Assertions.assertThat(batches).hasSize(2);
    Assertions.assertThat(batches.stream()
        .flatMap(Collection::stream))
        .containsExactlyInAnyOrder(1, 2, 3, 4);
  }

  @Test
  void shouldThrowExceptionForZeroBatchSize() {
    Collection<Integer> source = List.of(1, 2);

    Assertions.assertThatThrownBy(() -> JPCollectionUtils.partition(source, 0))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("batchSize");
  }

  @Test
  void shouldThrowExceptionForNegativeBatchSize() {
    Collection<Integer> source = List.of(1, 2);

    Assertions.assertThatThrownBy(() -> JPCollectionUtils.partition(source, -1))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("batchSize");
  }
}
