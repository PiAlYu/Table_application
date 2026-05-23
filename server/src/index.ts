import { Hono } from "hono";
import type { Context } from "hono";
import { cors } from "hono/cors";

type Bindings = {
  DB: D1Database;
  READ_KEY: string;
  WRITE_KEY: string;
};

type ScheduleRow = {
  id: number;
  group_name: string;
  day_of_week: number;
  start_time: string;
  subject: string;
  importance: number;
  notify: number;
};

const app = new Hono<{ Bindings: Bindings }>();

app.use("*", cors());

app.get("/", (c) => {
  return c.json({ status: "ok", service: "schedule-worker" });
});

app.get("/groups", async (c) => {
  if (!checkReadKey(c)) {
    return c.json({ error: "Unauthorized" }, 401);
  }

  const { results } = await c.env.DB.prepare(
    "SELECT DISTINCT group_name FROM schedule_entries ORDER BY group_name"
  ).all<{ group_name: string }>();

  return c.json((results ?? []).map((item) => item.group_name));
});

app.get("/schedules", async (c) => {
  if (!checkReadKey(c)) {
    return c.json({ error: "Unauthorized" }, 401);
  }

  const group = c.req.query("group")?.trim();
  if (!group) {
    return c.json({ error: "Missing query parameter: group" }, 400);
  }

  const { results } = await c.env.DB.prepare(
    `SELECT id, group_name, day_of_week, start_time, subject, importance, notify
     FROM schedule_entries
     WHERE group_name = ?
     ORDER BY day_of_week, start_time`
  )
    .bind(group)
    .all<ScheduleRow>();

  return c.json(results ?? []);
});

app.post("/schedules", async (c) => {
  if (!checkWriteKey(c)) {
    return c.json({ error: "Unauthorized" }, 401);
  }

  const body = await c.req.json<Record<string, unknown>>();
  const validation = validatePayload(body, true);
  if (!validation.ok) {
    return c.json({ error: validation.error }, 400);
  }

  const payload = validation.value;

  const insertResult = await c.env.DB.prepare(
    `INSERT INTO schedule_entries (group_name, day_of_week, start_time, subject, importance, notify)
     VALUES (?, ?, ?, ?, ?, ?)`
  )
    .bind(
      payload.group_name,
      payload.day_of_week,
      payload.start_time,
      payload.subject,
      payload.importance,
      payload.notify
    )
    .run();

  const id = Number(insertResult.meta.last_row_id);
  const created = await findById(c.env.DB, id);
  return c.json(created, 201);
});

app.put("/schedules/:id", async (c) => {
  if (!checkWriteKey(c)) {
    return c.json({ error: "Unauthorized" }, 401);
  }

  const id = Number(c.req.param("id"));
  if (!Number.isInteger(id) || id <= 0) {
    return c.json({ error: "Invalid id" }, 400);
  }

  const existing = await findById(c.env.DB, id);
  if (!existing) {
    return c.json({ error: "Not found" }, 404);
  }

  const body = await c.req.json<Record<string, unknown>>();
  const merged = {
    group_name: body.group_name ?? existing.group_name,
    day_of_week: body.day_of_week ?? existing.day_of_week,
    start_time: body.start_time ?? existing.start_time,
    subject: body.subject ?? existing.subject,
    importance: body.importance ?? existing.importance,
    notify: body.notify ?? existing.notify
  };

  const validation = validatePayload(merged, false);
  if (!validation.ok) {
    return c.json({ error: validation.error }, 400);
  }

  const payload = validation.value;

  await c.env.DB.prepare(
    `UPDATE schedule_entries
     SET group_name = ?, day_of_week = ?, start_time = ?, subject = ?, importance = ?, notify = ?
     WHERE id = ?`
  )
    .bind(
      payload.group_name,
      payload.day_of_week,
      payload.start_time,
      payload.subject,
      payload.importance,
      payload.notify,
      id
    )
    .run();

  const updated = await findById(c.env.DB, id);
  return c.json(updated);
});

app.delete("/schedules/:id", async (c) => {
  if (!checkWriteKey(c)) {
    return c.json({ error: "Unauthorized" }, 401);
  }

  const id = Number(c.req.param("id"));
  if (!Number.isInteger(id) || id <= 0) {
    return c.json({ error: "Invalid id" }, 400);
  }

  const result = await c.env.DB.prepare("DELETE FROM schedule_entries WHERE id = ?")
    .bind(id)
    .run();

  if ((result.meta.changes ?? 0) === 0) {
    return c.json({ error: "Not found" }, 404);
  }

  return c.json({ success: true });
});

function checkReadKey(c: Context<{ Bindings: Bindings }>): boolean {
  const key = c.req.header("X-Read-Key");
  return key === c.env.READ_KEY;
}

function checkWriteKey(c: Context<{ Bindings: Bindings }>): boolean {
  const key = c.req.header("X-Write-Key");
  return key === c.env.WRITE_KEY;
}

async function findById(db: D1Database, id: number): Promise<ScheduleRow | null> {
  const row = await db
    .prepare(
      `SELECT id, group_name, day_of_week, start_time, subject, importance, notify
       FROM schedule_entries WHERE id = ?`
    )
    .bind(id)
    .first<ScheduleRow>();
  return row ?? null;
}

function validatePayload(
  body: Record<string, unknown>,
  useDefaults: boolean
): { ok: true; value: Omit<ScheduleRow, "id"> } | { ok: false; error: string } {
  const groupName = toStringValue(body.group_name);
  if (!groupName) {
    return { ok: false, error: "group_name is required" };
  }

  const day = toInt(body.day_of_week);
  if (day === null || day < 0 || day > 6) {
    return { ok: false, error: "day_of_week must be integer from 0 to 6" };
  }

  const startTime = toStringValue(body.start_time);
  if (!startTime || !/^([01]\d|2[0-3]):([0-5]\d)$/.test(startTime)) {
    return { ok: false, error: "start_time must be HH:MM" };
  }

  const subject = toStringValue(body.subject);
  if (!subject) {
    return { ok: false, error: "subject is required" };
  }

  const importance = toFloat(body.importance, useDefaults ? 0.5 : undefined);
  if (importance === null || importance < 0 || importance > 1) {
    return { ok: false, error: "importance must be in [0.0, 1.0]" };
  }

  const notify = toNotify(body.notify, useDefaults ? 0 : undefined);
  if (notify === null) {
    return { ok: false, error: "notify must be 0 or 1 (or boolean)" };
  }

  return {
    ok: true,
    value: {
      group_name: groupName,
      day_of_week: day,
      start_time: startTime,
      subject,
      importance,
      notify
    }
  };
}

function toStringValue(value: unknown): string | null {
  if (typeof value !== "string") return null;
  const normalized = value.trim();
  return normalized.length > 0 ? normalized : null;
}

function toInt(value: unknown): number | null {
  if (typeof value === "number" && Number.isInteger(value)) return value;
  if (typeof value === "string") {
    const parsed = Number(value);
    if (Number.isInteger(parsed)) return parsed;
  }
  return null;
}

function toFloat(value: unknown, defaultValue: number | undefined): number | null {
  if (value === undefined || value === null) {
    return defaultValue ?? null;
  }
  if (typeof value === "number") return value;
  if (typeof value === "string") {
    const parsed = Number(value);
    return Number.isNaN(parsed) ? null : parsed;
  }
  return null;
}

function toNotify(value: unknown, defaultValue: number | undefined): number | null {
  if (value === undefined || value === null) {
    return defaultValue ?? null;
  }
  if (typeof value === "boolean") return value ? 1 : 0;
  if (value === 0 || value === 1) return value;
  if (typeof value === "string") {
    if (value === "0") return 0;
    if (value === "1") return 1;
    if (value.toLowerCase() === "true") return 1;
    if (value.toLowerCase() === "false") return 0;
  }
  return null;
}

export default app;
