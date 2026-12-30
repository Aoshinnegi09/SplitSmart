export async function bucket(
  ...parts: [string, string, string, string, string]
) {
  const encoder = new TextEncoder();
  const fields = parts.map((value) => {
    if (!value.trim()) throw new Error("All allocation fields are required.");
    const bytes = encoder.encode(value);
    const field = new Uint8Array(4 + bytes.length);
    new DataView(field.buffer).setUint32(0, bytes.length);
    field.set(bytes, 4);
    return field;
  });
  const input = new Uint8Array(fields.reduce((n, f) => n + f.length, 0));
  let offset = 0;
  for (const field of fields) {
    input.set(field, offset);
    offset += field.length;
  }
  const hash = await crypto.subtle.digest("SHA-256", input);
  return new DataView(hash).getUint32(0) % 10000;
}

export function included(bucket: number, basisPoints: number) {
  if (!Number.isInteger(basisPoints) || basisPoints < 0 || basisPoints > 10000)
    throw new RangeError("Invalid rollout");
  return bucket < basisPoints;
}
