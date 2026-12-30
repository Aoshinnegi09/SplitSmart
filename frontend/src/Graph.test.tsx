import { renderToStaticMarkup } from "react-dom/server";
import { Graph } from "./Graph";
import { it, expect } from "vitest";
function draw(me: string, empty = false) {
  return renderToStaticMarkup(
    <Graph
      me={me}
      currency="EUR"
      plan={{
        after: empty ? [] : [{ from: "a", to: "b", amount: 2500 }],
        before: [],
        micros: 1,
        method: "Greedy",
      }}
      members={[
        { id: "a", name: "Ada", role: "OWNER" },
        { id: "b", name: "Ben", role: "MEMBER" },
      ]}
      request={() => {}}
    />,
  );
}
it("provides a payment control only to the debtor", () => {
  expect(draw("a")).toContain("Record payment");
  expect(draw("b")).not.toContain("Record payment");
  expect(draw("a")).toContain("€25.00");
});
it("shows a settled state with no payment action", () => {
  expect(draw("a", true)).toContain("No outstanding transfers");
  expect(draw("a", true)).not.toContain("Record payment");
});
