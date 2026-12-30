import { Console } from "./Console";

import { useState } from "react";
type Session = { access: string; refresh: string };
type Org = {
  id: string;
  name: string;
  role: string;
  project: string | null;
  project_id: string | null;
  environment: string | null;
  environment_id: string | null;
};
type Workspace = {
  account: string;
  email: string;
  organizations: Org[];
  invitations: Org[];
};
export function WorkspacePanel() {
  const [session, save] = useState<Session>();
  const [work, setWork] = useState<Workspace>();
  const [env, setEnv] = useState("");
  const [members, setMembers] = useState<
    { account_id: string; role: string }[]
  >([]);
  const [org, select] = useState("");
  const [busy, pending] = useState(false);
  const [message, show] = useState("");
  const [register, toggle] = useState(false);
  const groups = [
    ...new Map(work?.organizations.map((o) => [o.id, o])).values(),
  ];
  const current = groups.find((g) => g.id === org) ?? groups[0];
  function clear() {
    setMembers([]);
    toggle(false);
    save(undefined);
    setWork(undefined);
    select("");
    setEnv("");
  }
  async function run(path: string, body?: object, done?: (data: any) => void) {
    pending(true);
    show("");
    let active = session;
    async function request(
      path: string,
      body?: object,
      retry = true,
    ): Promise<any> {
      const response = await fetch("/api/" + path, {
        method:
          path.endsWith("/members") && body
            ? "PUT"
            : /^organizations\/[^/]+\/projects\/[^/]+$/.test(path)
              ? "DELETE"
              : body
                ? "POST"
                : "GET",
        headers: {
          "Content-Type": "application/json",
          ...(active ? { Authorization: "Bearer " + active.access } : {}),
        },
        body: JSON.stringify(body),
        signal: AbortSignal.timeout(15000),
      });
      if (response.status === 401 && active && retry) {
        const refresh = active.refresh;
        active = undefined;
        try {
          active = await request("auth/refresh", { refresh }, false);
          save(active);
        } catch (e) {
          clear();
          throw e;
        }
        return request(path, body, false);
      }
      if (!response.ok)
        throw Error(
          (
            {
              401: "Check credentials or sign in again.",
              403: "Your role cannot perform this action.",
              409: "Conflict. Check for a duplicate or reload the latest version.",
              429: "Too many attempts. Try again in a minute.",
            } as Record<number, string>
          )[response.status] ??
            "Request failed. Check the input and API status.",
        );
      const text = await response.text();
      return text ? JSON.parse(text) : null;
    }
    try {
      const result = await request(path, body);
      if (done) {
        done(result);
        return;
      }
      if (path === "auth/logout") {
        clear();
        return;
      }
      if (!active) {
        active = result;
        save(active);
      }
      if (path.endsWith("/members")) {
        setMembers([]);
        show("Role updated.");
      }
      if (path.includes("/projects/")) {
        setEnv("");
        show("Project archived.");
      }
      if (path === "organizations") {
        setMembers([]);
        select(result.id);
        setEnv("");
      }
      setWork(await request("workspace"));
      if (path.endsWith("/invite")) show("Invitation sent.");
    } catch (e) {
      show(e instanceof Error ? e.message : "Connection error");
    } finally {
      pending(false);
    }
  }
  function creator(path: string, label: string) {
    return (
      <form
        onSubmit={(e) => {
          e.preventDefault();
          void run(path, Object.fromEntries(new FormData(e.currentTarget)));
        }}
      >
        <label>
          {label}
          <input name="name" required maxLength={100} />
        </label>
        <button>Create {label.toLowerCase()}</button>
      </form>
    );
  }
  return (
    <fieldset className="workspace" disabled={busy}>
      {session ? (
        <>
          <div className="bar">
            <h2>Workspace</h2>
            <button onClick={() => run("auth/logout", {})}>Sign out</button>
          </div>
          <details className="account" open={!env}>
            <summary>Account & team settings</summary>
            <p>Signed in as {work?.email}</p>
            <small>Account · {work?.account}</small>
            {work?.invitations.map((i) => (
              <button
                key={i.id}
                onClick={() => run("organizations/" + i.id + "/accept", {})}
              >
                Join {i.name} as {i.role}
              </button>
            ))}
            {creator("organizations", "Organization")}
            {current && (
              <>
                <label>
                  Active organization
                  <select
                    value={current.id}
                    onChange={(e) => {
                      setMembers([]);
                      select(e.target.value);
                      setEnv("");
                    }}
                  >
                    {groups.map((g) => (
                      <option key={g.id} value={g.id}>
                        {g.name} · {g.role}
                      </option>
                    ))}
                  </select>
                </label>
                {["ADMIN", "OWNER"].includes(current.role) &&
                  creator(
                    "organizations/" + current.id + "/projects",
                    "Project",
                  )}
                {current.role === "OWNER" && (
                  <form
                    onSubmit={(e) => {
                      e.preventDefault();
                      void run(
                        "organizations/" + current.id + "/invite",
                        Object.fromEntries(new FormData(e.currentTarget)),
                      ).then(() => e.currentTarget?.reset());
                    }}
                  >
                    <label>
                      Account ID
                      <input name="account" required />
                    </label>
                    <label>
                      Role
                      <select name="role">
                        {[
                          "VIEWER",
                          "DEVELOPER",
                          "RELEASE_MANAGER",
                          "ADMIN",
                        ].map((role) => (
                          <option key={role}>{role}</option>
                        ))}
                      </select>
                    </label>
                    <button>Invite</button>
                  </form>
                )}
              </>
            )}{" "}
            {current?.role === "OWNER" && (
              <>
                <button
                  onClick={() =>
                    run(
                      "organizations/" + current.id + "/members",
                      undefined,
                      setMembers,
                    )
                  }
                >
                  List organization roles
                </button>
                {members.map((m) => (
                  <form
                    key={m.account_id}
                    onSubmit={(e) => {
                      e.preventDefault();
                      void run("organizations/" + current.id + "/members", {
                        account: m.account_id,
                        role: new FormData(e.currentTarget).get("role"),
                      });
                    }}
                  >
                    <label>
                      {m.account_id}
                      <select
                        name="role"
                        disabled={m.role === "OWNER"}
                        defaultValue={m.role}
                      >
                        {[
                          "OWNER",
                          "ADMIN",
                          "DEVELOPER",
                          "RELEASE_MANAGER",
                          "VIEWER",
                        ].map((r) => (
                          <option key={r} disabled={r === "OWNER"}>
                            {r}
                          </option>
                        ))}
                      </select>
                    </label>
                    {m.role !== "OWNER" && <button>Update role</button>}
                  </form>
                ))}
              </>
            )}
            {current && ["OWNER", "ADMIN"].includes(current.role) && (
              <details>
                <summary>Project settings</summary>
                {[
                  ...new Map(
                    work?.organizations
                      .filter((o) => o.id === current.id && o.project_id)
                      .map((o) => [o.project_id, o]),
                  ).values(),
                ].map((o) => (
                  <p key={o.project_id}>
                    {o.project}{" "}
                    <button
                      onClick={() => {
                        if (
                          confirm(
                            "Archive this project and disable its SDK access?",
                          )
                        )
                          void run(
                            "organizations/" +
                              current.id +
                              "/projects/" +
                              o.project_id,
                          );
                      }}
                    >
                      Archive project
                    </button>
                  </p>
                ))}
              </details>
            )}
          </details>
          {current && (
            <>
              <label className="environment">
                Project and environment
                <select value={env} onChange={(e) => setEnv(e.target.value)}>
                  <option value="">Select an environment</option>
                  {work?.organizations
                    .filter((o) => o.id === current.id && o.environment_id)
                    .map((o) => (
                      <option key={o.environment_id} value={o.environment_id!}>
                        {o.project} · {o.environment}
                      </option>
                    ))}
                </select>
              </label>
              {env &&
                work?.organizations.some(
                  (o) => o.id === current.id && o.environment_id === env,
                ) && (
                  <>
                    <Console
                      key={env}
                      env={env}
                      access={session.access}
                      run={run}
                      context={[
                        current.name,
                        work?.organizations.find(
                          (o) => o.environment_id === env,
                        )?.project,
                        work?.organizations.find(
                          (o) => o.environment_id === env,
                        )?.environment,
                      ].join(" / ")}
                      production={
                        work?.organizations.find(
                          (o) => o.environment_id === env,
                        )?.environment === "Production"
                      }
                    />
                  </>
                )}
            </>
          )}
        </>
      ) : (
        <>
          <h2>{register ? "Create account" : "Workspace sign in"}</h2>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              void run(
                register ? "auth/register" : "auth/login",
                Object.fromEntries(new FormData(e.currentTarget)),
              );
            }}
          >
            <label>
              Email
              <input type="email" autoComplete="email" required name="email" />
            </label>
            <label>
              Password
              <input
                type="password"
                required
                name="password"
                minLength={12}
                maxLength={72}
                autoComplete={register ? "new-password" : "current-password"}
              />
            </label>
            <button>{register ? "Register" : "Sign in"}</button>
          </form>
          <button className="link" onClick={() => toggle(!register)}>
            {register ? "Use an existing account" : "Create an account"}
          </button>
        </>
      )}
      <p className="toast" role="status">
        {busy ? "Working…" : message}
      </p>
    </fieldset>
  );
}
