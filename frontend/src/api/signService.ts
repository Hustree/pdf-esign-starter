import { api } from '../utils/axios';
import type { SignPdfRequest } from '../schemas/sign';

/** POST /api/sign — returns the signed PDF as a Blob. */
export async function signPdf(
  req: SignPdfRequest,
  specificPages?: number[],
): Promise<Blob> {
  const form = new FormData();
  form.append('pdfFile', req.pdfFile);
  form.append('signatureFile', req.signatureFile);
  form.append('userName', req.userName);
  form.append('mode', req.mode);
  if (req.position) form.append('position', req.position);
  form.append('size', req.size);
  if (req.page !== undefined) form.append('page', String(req.page));
  if (req.x !== undefined) form.append('x', String(req.x));
  if (req.y !== undefined) form.append('y', String(req.y));
  if (specificPages && specificPages.length > 0) {
    form.append('specificPages', specificPages.join(','));
  }

  const response = await api.post<Blob>('/api/sign', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
    responseType: 'blob',
  });
  return response.data;
}
