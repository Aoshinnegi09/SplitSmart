export const money = (value: number, currency = "INR") =>
  new Intl.NumberFormat("en-IN", { style: "currency", currency }).format(
    value / 100,
  );
export function cents(value: string) {
  if (!/^\d{1,10}(\.\d{1,2})?$/.test(value))
    throw Error("Enter an amount with up to two decimals.");
  const [units, part = ""] = value.split(".");
  return Number(units) * 100 + Number(part.padEnd(2, "0"));
}
export const today = () => new Date().toLocaleDateString("sv-SE");
export type Edge = { from: string; to: string; amount: number };
export type Member = { id: string; name: string; role: string };
export type Plan = {
  method: string;
  before: Edge[];
  after: Edge[];
  micros: number;
};
