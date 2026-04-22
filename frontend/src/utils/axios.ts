import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios';
import { v4 as uuid } from 'uuid';
import { ApiRequestError, type ApiResponse } from '../types/api';

const baseURL = import.meta.env.VITE_API_URL ?? 'http://localhost:8081';

export const api = axios.create({
  baseURL,
  timeout: 30_000,
});

let loadingListener: ((delta: number) => void) | null = null;

/** Registered from LoadingContext to receive +1/-1 deltas from the interceptor. */
export function registerLoadingListener(listener: (delta: number) => void) {
  loadingListener = listener;
}

api.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  config.headers.set('X-Request-Id', uuid());
  loadingListener?.(+1);
  return config;
});

api.interceptors.response.use(
  (response) => {
    loadingListener?.(-1);
    // JSON envelopes: unwrap .data; binary responses (blob/arraybuffer) pass through.
    const ct = String(response.headers['content-type'] ?? '');
    if (ct.includes('application/json') && response.data && typeof response.data === 'object') {
      const body = response.data as ApiResponse<unknown>;
      if (body.error) {
        throw new ApiRequestError(body.error.code, body.error.message);
      }
      response.data = body.data;
    }
    return response;
  },
  (error: AxiosError<ApiResponse<unknown>>) => {
    loadingListener?.(-1);
    const envelope = error.response?.data;
    if (envelope && envelope.error) {
      return Promise.reject(new ApiRequestError(envelope.error.code, envelope.error.message));
    }
    if (error.code === 'ERR_NETWORK') {
      return Promise.reject(new ApiRequestError('NETWORK_ERROR', 'Cannot reach server'));
    }
    return Promise.reject(new ApiRequestError('UNKNOWN_ERROR', error.message));
  },
);
