import { useEffect, useState } from "react";
type Change = {
  kind?: string;
  published_at?: string;
  event_id: number;
  flag_key: string;
  version: number;
};
export function Updates({ env, access }: { env: string; access: string }) {
  const [changes, show] = useState<Change[]>([]);
  const [status, say] = useState("Connecting");
  const [live, toggle] = useState(true);
  useEffect(() => {
    if (!live) return;
    const abort = new AbortController();
    let timer = 0,
      attempts = 0;
    function merge(incoming: Change[]) {
      if (abort.signal.aborted) return;
      show((old) => {
        const rows = new Map(old.map((row) => [row.event_id, row]));
        for (const item of incoming) rows.set(item.event_id, item);
        return Array.from(rows.values())
          .sort(
            (a, b) =>
              Date.parse(b.published_at ?? "") -
                Date.parse(a.published_at ?? "") || b.event_id - a.event_id,
          )
          .slice(0, 10);
      });
    }
    async function reconcile() {
      const response = await fetch("/api/environments/" + env + "/feed", {
        headers: { Authorization: "Bearer " + access },
        signal: AbortSignal.any([abort.signal, AbortSignal.timeout(5000)]),
      });
      if (response.ok) merge(await response.json());
      return response.status;
    }
    async function connect() {
      try {
        const response = await fetch("/api/environments/" + env + "/updates", {
          headers: {
            Authorization: "Bearer " + access,
            Accept: "text/event-stream",
          },
          signal: abort.signal,
        });
        if (!response.ok || !response.body) {
          if (response.status < 500) {
            say("Stream unavailable. Reload flags to renew access.");
            return;
          }
          throw Error("Server unavailable");
        }
        if (attempts > 0) await reconcile();
        say("Connected");
        const reader = response.body
          .pipeThrough(new TextDecoderStream())
          .getReader();
        let text = "";
        while (!abort.signal.aborted) {
          const part = await reader.read();
          if (part.done) break;
          text += part.value;
          const lines = text.split("\n");
          text = lines.pop() ?? "";
          for (const line of lines) {
            if (!line.startsWith("data:")) continue;
            const change = JSON.parse(line.slice(5)) as Change;
            merge([change]);
          }
        }
        attempts = 0;
      } catch {
        if (!abort.signal.aborted) say("Reconnecting");
      }
      if (abort.signal.aborted) return;
      if (++attempts > 4) {
        try {
          const http = await reconcile();
          if (http === 401 || http === 403) {
            say("Stream unavailable. Reload flags to renew access.");
            return;
          }
          say(http === 200 ? "Polling every 15 seconds" : "Connection lost");
        } catch {
          if (!abort.signal.aborted) say("Connection lost");
        }
        if (!abort.signal.aborted) timer = window.setTimeout(connect, 15000);
        return;
      }
      timer = window.setTimeout(connect, 1000 * 2 ** (attempts - 1));
    }
    void connect();
    return () => {
      abort.abort();
      window.clearTimeout(timer);
    };
  }, [access, env, live]);
  return (
    <details className="changes">
      <summary>Recent flag changes · {live ? status : "Paused"}</summary>
      <button onClick={() => toggle(!live)}>
        {live ? "Pause updates" : "Resume updates"}
      </button>
      {changes.map((row) => (
        <p key={row.event_id}>
          {row.kind && row.kind !== "FLAG"
            ? row.kind.replaceAll("_", " ") + " · " + row.flag_key
            : row.flag_key + " · v" + row.version}
        </p>
      ))}
      <p>
        Load flags to review current settings. Updates leave unsaved drafts
        untouched.
      </p>
    </details>
  );
}
