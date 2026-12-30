type Sample = { exposed: number; converted: number; points: number };
// Two-sided normal tail, using the five-term normal CDF approximation.
export function twoSided(z: number) {
  const x = Math.abs(z);
  const t = 1 / (1 + 0.2316419 * x);
  const poly =
    t *
    (0.31938153 +
      t *
        (-0.356563782 +
          t * (1.781477937 + t * (-1.821255978 + t * 1.330274429))));
  return Math.min(
    1,
    (2 * Math.exp((-x * x) / 2) * poly) / Math.sqrt(2 * Math.PI),
  );
}
export function ratioStatus(arms: Sample[]) {
  const total = arms.reduce((n, a) => n + a.exposed, 0);
  if (arms.length < 2 || arms.reduce((n, a) => n + a.points, 0) !== 10000)
    return "Unavailable";
  let sparse = false;
  for (const a of arms) {
    const p = a.points / 10000;
    if (p === 0 && a.exposed > 0) return "Mismatch";
    if (p === 0) continue;
    if (Math.min(total * p, total * (1 - p)) < 10) {
      sparse = true;
      continue;
    }
    const z = (a.exposed - total * p) / Math.sqrt(total * p * (1 - p));
    if (twoSided(z) * arms.length < 0.01) return "Mismatch";
  }
  return sparse ? "Insufficient data" : "No mismatch detected";
}
export function compare(
  arms: Sample[],
  index: number,
  minimum: number,
  ended: boolean,
) {
  const control = arms[0],
    other = arms[index];
  if (!control.exposed || !other.exposed) return null;
  const a = control.converted / control.exposed,
    b = other.converted / other.exposed;
  const diff = b - a,
    relative = a ? diff / a : null;
  const enough = arms.every(
    (x) =>
      x.exposed >= minimum &&
      Math.min(x.converted, x.exposed - x.converted) >= 10,
  );
  let adjustedP: number | null = null;
  if (ended && enough && ratioStatus(arms) === "No mismatch detected") {
    const pooled =
      (control.converted + other.converted) / (control.exposed + other.exposed);
    const se = Math.sqrt(
      pooled * (1 - pooled) * (1 / control.exposed + 1 / other.exposed),
    );
    adjustedP = Math.min(1, twoSided(diff / se) * (arms.length - 1));
  }
  return { diff, relative, adjustedP };
}
