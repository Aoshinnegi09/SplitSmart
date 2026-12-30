import { useState } from "react";
export function Copy({
  env,
  flag,
  visitor,
  attributes,
  output,
}: {
  env: string;
  flag: string;
  visitor: string;
  attributes: string;
  output: string;
}) {
  const [expanded, expand] = useState(false);
  const [status, say] = useState("");
  let body = "";
  try {
    body = JSON.stringify(
      { id: visitor, attributes: JSON.parse(attributes) },
      null,
      2,
    );
  } catch {
    /* Invalid drafts disable copying. */
  }
  const valid = /^[a-z][a-z0-9-]{0,79}$/.test(flag) && !!body;
  const commands: Record<string, string> = {
    Request: body,
    Response: output,
    cURL:
      'curl --fail --request POST "http://127.0.0.1:8080/api/environments/' +
      env +
      "/flags/" +
      flag +
      '/evaluate" -H "Authorization: Bearer $FLOW_ACCESS" -H "Content-Type: application/json" --data-binary @subject.json',
    Java: "client.getBoolean(" + JSON.stringify(flag) + ", subject, false);",
    JavaScript:
      "await client.get(" + JSON.stringify(flag) + ", subject, false);",
  };
  async function copy(label: string) {
    try {
      await navigator.clipboard.writeText(commands[label]);
      say(label + " copied");
    } catch {
      say("Clipboard unavailable. Select the example text instead.");
    }
  }
  return (
    <details onToggle={(e) => expand(e.currentTarget.open)}>
      <summary>Request and integration examples</summary>
      <p>
        For cURL, save the request as subject.json and provide FLOW_ACCESS in
        your process. SDK examples assume a boolean flag and a configured
        client.
      </p>
      {expanded &&
        Object.entries(commands).map(([label, value]) => (
          <div key={label}>
            <button disabled={!valid || !value} onClick={() => copy(label)}>
              Copy {label}
            </button>
            <pre>{value}</pre>
          </div>
        ))}
      <p role="status">{status}</p>
    </details>
  );
}
