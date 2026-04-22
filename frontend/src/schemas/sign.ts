import { z } from 'zod';

export const SignatureModeEnum = z.enum(['AUTO', 'MANUAL']);
export const SignaturePositionEnum = z.enum(['LEFT', 'RIGHT']);
export const SignatureSizeEnum = z.enum(['SMALL', 'MEDIUM', 'LARGE']);

export type SignatureMode = z.infer<typeof SignatureModeEnum>;
export type SignaturePosition = z.infer<typeof SignaturePositionEnum>;
export type SignatureSize = z.infer<typeof SignatureSizeEnum>;

const pdfFileSchema = z
  .instanceof(File, { message: 'Select a PDF file' })
  .refine((f) => f.type === 'application/pdf', 'Must be a PDF file')
  .refine((f) => f.size <= 10 * 1024 * 1024, 'PDF must be ≤ 10 MB');

const signatureFileSchema = z
  .instanceof(File, { message: 'Select a signature image' })
  .refine(
    (f) => ['image/png', 'image/jpeg'].includes(f.type),
    'Signature must be PNG or JPEG',
  )
  .refine((f) => f.size <= 2 * 1024 * 1024, 'Signature image must be ≤ 2 MB');

export const SignPdfRequestSchema = z
  .object({
    pdfFile: pdfFileSchema,
    signatureFile: signatureFileSchema,
    userName: z.string().min(1, 'Name is required').max(200),
    mode: SignatureModeEnum,
    position: SignaturePositionEnum.optional(),
    size: SignatureSizeEnum,
    page: z.number().int().min(0).optional(),
    x: z.number().min(0).max(1).optional(),
    y: z.number().min(0).max(1).optional(),
  })
  .superRefine((val, ctx) => {
    if (val.mode === 'MANUAL') {
      if (val.page === undefined) {
        ctx.addIssue({ code: 'custom', path: ['page'], message: 'Page required in manual mode' });
      }
      if (val.x === undefined) {
        ctx.addIssue({ code: 'custom', path: ['x'], message: 'X required in manual mode' });
      }
      if (val.y === undefined) {
        ctx.addIssue({ code: 'custom', path: ['y'], message: 'Y required in manual mode' });
      }
    } else {
      if (!val.position) {
        ctx.addIssue({
          code: 'custom',
          path: ['position'],
          message: 'Position required in auto mode',
        });
      }
    }
  });

export type SignPdfRequest = z.infer<typeof SignPdfRequestSchema>;
