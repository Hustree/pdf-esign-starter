import clsx, { type ClassValue } from 'clsx';

/** Concatenate class names; alias for clsx with a shorter name. */
export function cn(...inputs: ClassValue[]): string {
  return clsx(inputs);
}
