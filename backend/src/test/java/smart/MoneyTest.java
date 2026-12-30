package smart;

import static org.junit.jupiter.api.Assertions.*;
import static smart.Money.*;

import java.util.*;
import org.junit.jupiter.api.Test;

class MoneyTest {
  UUID id(long i) {
    return new UUID(0, i);
  }

  @Test
  void rounding() {
    var parts = split(10000, Mode.EQUAL, Map.of(id(1), 1L, id(2), 1L, id(3), 1L));
    assertEquals(3334L, parts.get(id(1)));
    assertEquals(3333L, parts.get(id(2)));
    assertEquals(750L, split(1000, Mode.PERCENT, Map.of(id(1), 2500L, id(2), 7500L)).get(id(2)));
    assertEquals(1L, split(3, Mode.EXACT, Map.of(id(1), 1L, id(2), 2L)).get(id(1)));
    assertThrows(IllegalArgumentException.class, () -> split(4, Mode.EXACT, Map.of(id(1), 2L)));
    assertThrows(
        IllegalArgumentException.class, () -> split(4, Mode.PERCENT, Map.of(id(1), 9999L)));
    assertThrows(IllegalArgumentException.class, () -> split(0, Mode.SHARES, Map.of(id(1), 1L)));
  }

  @Test
  void chain() {
    var edges =
        List.of(
            new Edge(id(1), id(2), 500), new Edge(id(2), id(3), 500), new Edge(id(1), id(3), 200));
    assertEquals(List.of(new Edge(id(1), id(3), 700)), Optimizer.plan(edges, true).after());
    assertTrue(Optimizer.plan(List.of(), true).after().isEmpty());
  }

  @Test
  void beatsGreedy() {
    var edges =
        List.of(new Edge(id(1), id(4), 6), new Edge(id(2), id(5), 4), new Edge(id(3), id(5), 3));
    assertEquals(4, Optimizer.plan(edges, false).after().size());
    assertEquals(3, Optimizer.plan(edges, true).after().size());
  }

  @Test
  void randomConservation() {
    Random random = new Random(25);
    for (int i = 0; i < 1000; i++) {
      long amount = random.nextLong(1, 100000000000L);
      var weights = new TreeMap<UUID, Long>();
      for (int j = 0; j < 20; j++) weights.put(id(j), random.nextLong(1, 10000000000L));
      assertEquals(
          amount, split(amount, Mode.SHARES, weights).values().stream().reduce(0L, Long::sum));
      var edges = new ArrayList<Edge>();
      for (int j = 0; j < 50; j++)
        edges.add(
            new Edge(
                id(random.nextInt(10)), id(10 + random.nextInt(10)), random.nextLong(1, 100000)));
      var plan = Optimizer.plan(edges, true);
      assertEquals(balances(edges), balances(plan.after()));
      assertTrue(plan.after().size() < balances(edges).size());
    }
  }

  @Test
  void benchmark() {
    for (int n : new int[] {6, 10, 50, 100, 500, 1000, 10000}) {
      var inputs = new ArrayList<Edge>();
      for (int j = 1; j < n; j++) inputs.add(new Edge(id(j - 1), id(j), 101));
      var fast = Optimizer.plan(inputs, false);
      System.out.printf(
          "Chain n=%d before=%d after=%d volume=%d/%d%n",
          n,
          fast.before().size(),
          fast.after().size(),
          fast.before().stream().mapToLong(Edge::amount).sum(),
          fast.after().stream().mapToLong(Edge::amount).sum());
      assertEquals(1, fast.after().size());
      if (n == 6) {
        var demo =
            List.of(
                new Edge(id(1), id(4), 6), new Edge(id(2), id(5), 4), new Edge(id(3), id(5), 3));
        for (boolean exact : List.of(false, true)) {
          for (int j = 0; j < 5; j++) Optimizer.plan(demo, exact);
          long[] samples = new long[25];
          for (int j = 0; j < 25; j++) samples[j] = Optimizer.plan(demo, exact).micros();
          Arrays.sort(samples);
          System.out.printf(
              "Comparison exact=%s count=%d median=%d p96=%d%n",
              exact, Optimizer.plan(demo, exact).after().size(), samples[12], samples[23]);
        }
      }
      inputs.clear();
      for (int j = 1; j < n; j++) inputs.add(new Edge(id(j - 1), id(j), j));
      for (int j = 0; j < 5; j++) Optimizer.plan(inputs, false);
      long[] times = new long[25];
      for (int j = 0; j < 25; j++) times[j] = Optimizer.plan(inputs, false).micros();
      Arrays.sort(times);
      System.out.printf("Greedy n=%d median=%d us p96=%d us%n", n, times[12], times[23]);
    }
  }
}
