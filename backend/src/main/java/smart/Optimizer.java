package smart;

import static smart.Money.*;

import java.util.*;

final class Optimizer {
  record Plan(String method, List<Edge> before, List<Edge> after, long micros) {}

  record Node(UUID id, long amount) {}

  static List<Edge> greedy(Map<UUID, Long> balances) {
    var order = Comparator.comparingLong(Node::amount).reversed().thenComparing(Node::id);
    var creditors = new PriorityQueue<>(order);
    var debtors = new PriorityQueue<>(order);
    balances.forEach(
        (id, v) -> {
          if (v != 0) (v > 0 ? creditors : debtors).add(new Node(id, Math.absExact(v)));
        });
    var result = new ArrayList<Edge>();
    while (!debtors.isEmpty()) {
      var d = debtors.remove();
      var c = creditors.remove();
      long amount = Math.min(d.amount, c.amount);
      result.add(new Edge(d.id, c.id, amount));
      if (d.amount > amount) debtors.add(new Node(d.id, d.amount - amount));
      if (c.amount > amount) creditors.add(new Node(c.id, c.amount - amount));
    }
    if (!creditors.isEmpty()) throw new IllegalArgumentException();
    return result;
  }

  static Plan plan(List<Edge> history, boolean exact) {
    return plan(history, exact, 50_000_000L);
  }

  static Plan plan(List<Edge> history, boolean exact, long budgetNanos) {
    long start = System.nanoTime();
    var before = net(history);
    var b = balances(before);
    b.values().removeIf(v -> v == 0);
    var result = greedy(b);
    String method = "Greedy";
    if (exact) {
      method = "Greedy · size limit";
      if (b.size() <= Math.min(12, Integer.getInteger("smart.limit", 9))) {
        try {
          result = new Optimizer(budgetNanos).search(b);
          method = "Exact";
        } catch (Budget elapsed) {
          method = "Greedy · time limit";
        }
      }
    }
    return new Plan(method, before, result, (System.nanoTime() - start) / 1000);
  }

  private final long budget;

  private Optimizer(long nanos) {
    budget = nanos;
  }

  private final long start = System.nanoTime();
  private final Map<Map<UUID, Long>, List<Edge>> memo = new HashMap<>();

  static class Budget extends RuntimeException {}

  // An optimal acyclic flow has a leaf. Trying every pair includes its full payoff.
  private List<Edge> search(Map<UUID, Long> b) {
    if (System.nanoTime() - start >= budget) throw new Budget();
    if (memo.containsKey(b)) return memo.get(b);
    var best = greedy(b);
    long positive = b.values().stream().filter(v -> v > 0).count();
    long lower = Math.max(positive, b.size() - positive);
    for (var d : b.keySet())
      for (var c : b.keySet()) {
        if (best.size() == lower) return best;
        if (b.get(d) >= 0 || b.get(c) <= 0) continue;
        long amount = Math.min(-b.get(d), b.get(c));
        var next = new TreeMap<>(b);
        next.merge(d, amount, Long::sum);
        next.merge(c, -amount, Long::sum);
        next.values().removeIf(v -> v == 0);
        var tail = search(next);
        if (tail.size() + 1 < best.size()) {
          best = new ArrayList<>(tail);
          best.add(new Edge(d, c, amount));
        }
      }
    memo.put(b, best);
    return best;
  }
}
