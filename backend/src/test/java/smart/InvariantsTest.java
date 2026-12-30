package smart;

import static org.junit.jupiter.api.Assertions.*;
import static smart.Money.*;

import java.util.*;
import org.junit.jupiter.api.Test;

class InvariantsTest {
  UUID id(int x) {
    return new UUID(0, x);
  }

  Edge edge(int a, int b, long x) {
    return new Edge(id(a), id(b), x);
  }

  Map<UUID, Long> positions(List<Edge> edges) {
    var net = balances(edges);
    assertEquals(0L, net.values().stream().reduce(0L, Math::addExact));
    net.values().removeIf(x -> x == 0);
    return net;
  }

  @Test
  void fractionalCycle() {
    var history = List.of(edge(1, 2, 1), edge(2, 3, 1), edge(3, 1, 1));
    for (boolean exact : List.of(false, true)) {
      var plan = Optimizer.plan(history, exact);
      assertEquals(3, plan.before().size());
      assertTrue(plan.after().isEmpty());
    }
  }

  @Test
  void baselineOffsetsOppositeEdgesAndCombinesRepeatedPairs() {
    var p =
        Optimizer.plan(
            List.of(edge(1, 2, 40), edge(2, 1, 11), edge(1, 2, 5), edge(2, 3, 34)), false);
    assertEquals(List.of(edge(1, 2, 34), edge(2, 3, 34)), p.before());
    assertEquals(List.of(edge(1, 3, 34)), p.after());
  }

  @Test
  void timeoutIsLabelled() {
    var h = List.of(edge(1, 3, 6), edge(2, 4, 4), edge(5, 4, 3));
    var timed = Optimizer.plan(h, true, 0);
    assertTrue(timed.method().contains("time limit"));
    assertEquals(Optimizer.plan(h, false).after(), timed.after());
  }

  @Test
  void sizeFallback() {
    var h = new ArrayList<Edge>();
    for (int i = 1; i <= 10000; i++) h.add(edge(i, 0, i));
    var p = Optimizer.plan(h, true);
    assertTrue(p.method().contains("size limit"));
    assertEquals(positions(h), positions(p.after()));
  }

  @Test
  void splitOrderDoesNotChangeRemainder() {
    var map = new LinkedHashMap<UUID, Long>();
    for (int i = 4; i > 0; i--) map.put(id(i), 1L);
    assertEquals(split(3, Mode.EQUAL, map), split(3, Mode.EQUAL, map.reversed()));
    assertEquals(0L, split(3, Mode.EQUAL, map).get(id(4)));
  }

  @Test
  void rejectsUnsafeArithmetic() {
    assertThrows(
        ArithmeticException.class,
        () -> split(100, Mode.SHARES, Map.of(id(1), Long.MAX_VALUE, id(2), 1L)));
    assertThrows(IllegalArgumentException.class, () -> split(10, Mode.SHARES, Map.of(id(1), 0L)));
    assertThrows(
        IllegalArgumentException.class,
        () -> split(10, Mode.EXACT, Map.of(id(1), -1L, id(2), 11L)));
  }

  @Test
  void bothSolversConserveEachPosition() {
    var random = new Random(20261228);
    for (int run = 0; run < 400; run++) {
      var history = new ArrayList<Edge>();
      for (int i = 0; i < 14; i++) {
        int a = random.nextInt(6);
        history.add(edge(a, (a + 1 + random.nextInt(5)) % 6, 1 + random.nextInt(10000)));
      }
      var fast = Optimizer.plan(history, false);
      var exact = Optimizer.plan(history, true);
      assertEquals(positions(history), positions(fast.after()));
      assertEquals(positions(history), positions(exact.after()));
      assertTrue(exact.after().size() <= fast.after().size());
    }
  }
}
