/** Read a boolean feature flag from Vite env. Defaults to `false`. */
export function envFlag(key: `VITE_FEATURE_${string}`, fallback = false): boolean {
  const raw = import.meta.env[key];
  if (raw === undefined) return fallback;
  return raw === 'true' || raw === '1';
}
