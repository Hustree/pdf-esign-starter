import type { SignatureSize } from '../../schemas/sign';
import { cn } from '../../utils/clsx';

interface Props {
  value: SignatureSize;
  onChange: (v: SignatureSize) => void;
}

const sizes: Array<{ value: SignatureSize; label: string }> = [
  { value: 'SMALL', label: 'Small' },
  { value: 'MEDIUM', label: 'Medium' },
  { value: 'LARGE', label: 'Large' },
];

export function SignatureSizeSelector({ value, onChange }: Props) {
  return (
    <div className="flex flex-col gap-1">
      <span className="text-sm font-medium text-slate-700">Size</span>
      <div className="inline-flex rounded-md border border-slate-300 bg-white p-0.5 shadow-sm">
        {sizes.map((s) => (
          <button
            key={s.value}
            type="button"
            onClick={() => onChange(s.value)}
            className={cn(
              'rounded px-4 py-1.5 text-sm font-medium transition',
              value === s.value ? 'bg-blue-600 text-white' : 'text-slate-700 hover:bg-slate-100',
            )}
          >
            {s.label}
          </button>
        ))}
      </div>
    </div>
  );
}
