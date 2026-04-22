import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import { api } from '../../utils/axios';

export interface PublicConfig {
  features: {
    manualPlot: boolean;
    auditPersist: boolean;
    watermark: boolean;
    border: boolean;
  };
  limits: {
    pdfMaxSizeMb: number;
    signatureImageMaxSizeMb: number;
  };
  signatureSizes: {
    small: { width: number; height: number };
    medium: { width: number; height: number };
    large: { width: number; height: number };
  };
}

interface FeatureFlagsState {
  config: PublicConfig | null;
  loaded: boolean;
  error: string | null;
}

const FeatureFlagsContext = createContext<FeatureFlagsState>({
  config: null,
  loaded: false,
  error: null,
});

export function FeatureFlagsProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<FeatureFlagsState>({
    config: null,
    loaded: false,
    error: null,
  });

  useEffect(() => {
    let cancelled = false;
    api
      .get<PublicConfig>('/api/config')
      .then((res) => {
        if (cancelled) return;
        setState({ config: res.data, loaded: true, error: null });
      })
      .catch((err: Error) => {
        if (cancelled) return;
        setState({ config: null, loaded: true, error: err.message });
      });
    return () => {
      cancelled = true;
    };
  }, []);

  return <FeatureFlagsContext.Provider value={state}>{children}</FeatureFlagsContext.Provider>;
}

export function useFeatureFlags() {
  return useContext(FeatureFlagsContext);
}
