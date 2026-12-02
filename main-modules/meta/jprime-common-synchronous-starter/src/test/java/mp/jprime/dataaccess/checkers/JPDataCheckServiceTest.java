package mp.jprime.dataaccess.checkers;

import mp.jprime.dataaccess.JPSubQueryService;
import mp.jprime.dataaccess.beans.JPMutableData;
import mp.jprime.dataaccess.params.query.Filter;
import mp.jprime.json.services.JPJsonMapper;
import mp.jprime.lang.JPIntegerRange;
import mp.jprime.security.services.JPResourceAccessService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
    JPJsonMapper.class,
    JPDataCheckServiceTest.Config.class})
class JPDataCheckServiceTest {
  @Configuration
  @ComponentScan(
      basePackages = {
          "mp.jprime.dataaccess.checkers",
          "mp.jprime.dataaccess.params.query",
          "mp.jprime.dataaccess.templatevalues",
          "mp.jprime.parsers",
          "mp.jprime.json.modules"
      })
  @EnableConfigurationProperties
  public static class Config {
  }

  @Autowired
  private JPDataCheckService jpDataCheckService;

  @MockitoBean
  private JPResourceAccessService resourceAccessService;
  @MockitoBean
  private JPSubQueryService subQueryService;

  @Test
  void testEmptyDataWithEmptyFilter() {
    Object out = jpDataCheckService.check(Filter.and(Collections.emptyList()), JPMutableData.empty());
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testStartWith() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", "Мама");
      put("attr2", "Папа");
    }};
    Object out = jpDataCheckService.check(
        Filter.or(
            Filter.attr("attr1").startsWith("М"),
            Filter.attr("attr2").startsWith("М")
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testNotStartWith() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", "Мама");
      put("attr2", "Папа");
    }};
    Object out = jpDataCheckService.check(
        Filter.and(
            Filter.attr("attr1").notStartsWith("А"),
            Filter.attr("attr2").notStartsWith("А")
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testSimpleEqData() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", 1);
      put("attr2", 2);
    }};
    Object out = jpDataCheckService.check(
        Filter.or(
            Filter.attr("attr1").eq(1),
            Filter.attr("attr1").eq("2")
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testSimpleEqDataFailure() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", 1);
      put("attr2", 2);
    }};
    Object out = jpDataCheckService.check(
        Filter.or(
            Filter.attr("attr1").eq(3),
            Filter.attr("attr1").eq(4)
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.FALSE, out);
  }


  @Test
  void testSimpleNeqData() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", 1);
      put("attr2", 2);
    }};
    Object out = jpDataCheckService.check(
        Filter.and(
            Filter.attr("attr1").neq(4),
            Filter.attr("attr2").neq(5)
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testSimpleInData() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", 1);
      put("attr2", 2);
    }};
    Object out = jpDataCheckService.check(
        Filter.and(
            Filter.attr("attr1").in(Collections.singletonList("1")),
            Filter.attr("attr2").in(Collections.singletonList(2))
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testListInData() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", List.of(1, 2));
      put("attr2", List.of(2, 3));
    }};
    Object out = jpDataCheckService.check(
        Filter.and(
            Filter.attr("attr1").in(List.of(0, 2)),
            Filter.attr("attr2").in(List.of(0, 2))
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testListNotInData() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", List.of(1, 2));
      put("attr2", List.of(2, 3));
    }};
    Object out = jpDataCheckService.check(
        Filter.and(
            Filter.attr("attr1").notIn(List.of(4, 5)),
            Filter.attr("attr2").notIn(List.of(6, 7))
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }


  @Test
  void testSimpleNotInData() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", 1);
      put("attr2", 2);
    }};
    Object out = jpDataCheckService.check(
        Filter.and(
            Filter.attr("attr1").notIn(Collections.singletonList("10")),
            Filter.attr("attr2").notIn(Collections.singletonList("10"))
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testLT() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", 1);
      put("attr2", 2);
    }};
    Object out = jpDataCheckService.check(
        Filter.and(
            Filter.attr("attr1").lt(2)
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testLTE() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", 1);
      put("attr2", 2);
    }};
    Object out = jpDataCheckService.check(
        Filter.attr("attr1").lte(1),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testGT() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", 1);
      put("attr2", 2);
    }};
    Object out = jpDataCheckService.check(
        Filter.attr("attr1").gt(0),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testGTE() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", 1);
      put("attr2", 2);
    }};
    Object out = jpDataCheckService.check(
        Filter.or(
            Filter.attr("attr1").gte(1),
            Filter.attr("attr2").gte(1)
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testEQRange() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", JPIntegerRange.closed(1,2));
    }};
    Object out = jpDataCheckService.check(
        Filter.or(
            Filter.attr("attr1").eqRange(JPIntegerRange.closed(1,2))
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testNEQRange() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", JPIntegerRange.closed(1,2));
    }};
    Object out = jpDataCheckService.check(
        Filter.or(
            Filter.attr("attr1").neqRange(JPIntegerRange.closed(3,4))
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }

  @Test
  void testOverlapsRange() {
    Map<String, Object> data = new HashMap<>() {{
      put("attr1", JPIntegerRange.closed(1,3));
    }};
    Object out = jpDataCheckService.check(
        Filter.or(
            Filter.attr("attr1").overlapsRange(JPIntegerRange.closed(2,4))
        ),
        JPMutableData.of(data)
    );
    assertEquals(Boolean.TRUE, out);
  }
}
