package smart;

import static java.lang.Math.*;
import static smart.Auth.require;

import java.math.BigInteger;
import java.util.*;

final class Money {
  enum Mode {
    EQUAL,
    EXACT,
    PERCENT,
    SHARES
  }

  record Edge(UUID from, UUID to, long amount) {
    Edge {
      require(from != null && to != null && !from.equals(to) && amount > 0);
    }

    Edge reverse() {
      return new Edge(to, from, amount);
    }
  }

  static Map<UUID, Long> split(long total, Mode mode, Map<UUID, Long> input) {
    require(
        total > 0
            && total <= 100_000_000_000L
            && mode != null
            && input != null
            && !input.isEmpty()
            && input.size() <= 200);
    var weights = new TreeMap<UUID, Long>();
    input.forEach(
        (id, w) -> {
          require(id != null && w != null && w >= 0 && (mode != Mode.SHARES || w > 0));
          weights.put(id, mode == Mode.EQUAL ? 1L : w);
        });
    long sum = weights.values().stream().reduce(0L, Math::addExact);
    require(
        sum > 0 && (mode != Mode.EXACT || sum == total) && (mode != Mode.PERCENT || sum == 10000));
    var parts = new TreeMap<UUID, Long>();
    var remainder = new TreeMap<UUID, Long>();
    weights.forEach(
        (id, w) -> {
          var qr =
              BigInteger.valueOf(total)
                  .multiply(BigInteger.valueOf(w))
                  .divideAndRemainder(BigInteger.valueOf(sum));
          parts.put(id, qr[0].longValueExact());
          remainder.put(id, qr[1].longValueExact());
        });
    long left = total - parts.values().stream().mapToLong(Long::longValue).sum();
    remainder.keySet().stream()
        .sorted(Comparator.<UUID>comparingLong(remainder::get).reversed())
        .limit(left)
        .forEach(id -> parts.merge(id, 1L, Long::sum));
    return parts;
  }

  static Map<UUID, Long> balances(List<Edge> edges) {
    var result = new TreeMap<UUID, Long>();
    for (var e : edges) {
      result.merge(e.from, -e.amount, Math::addExact);
      result.merge(e.to, e.amount, Math::addExact);
    }
    return result;
  }

  static List<Edge> net(List<Edge> edges) {
    record Pair(UUID a, UUID b) {}
    var sums = new LinkedHashMap<Pair, Long>();
    for (var e : edges) {
      boolean forward = e.from.compareTo(e.to) < 0;
      sums.merge(
          forward ? new Pair(e.from, e.to) : new Pair(e.to, e.from),
          forward ? e.amount : -e.amount,
          Math::addExact);
    }
    var result = new ArrayList<Edge>();
    sums.forEach(
        (p, v) -> {
          if (v != 0)
            result.add(v > 0 ? new Edge(p.a, p.b, v) : new Edge(p.b, p.a, negateExact(v)));
        });
    return result;
  }
}
