import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { registerLoadingListener } from '../../utils/axios';

interface LoadingContextValue {
  loading: boolean;
}

const LoadingContext = createContext<LoadingContextValue>({ loading: false });

export function LoadingProvider({ children }: { children: ReactNode }) {
  const [counter, setCounter] = useState(0);

  useEffect(() => {
    registerLoadingListener((delta) => {
      setCounter((c) => Math.max(0, c + delta));
    });
  }, []);

  const value = useMemo(() => ({ loading: counter > 0 }), [counter]);
  return <LoadingContext.Provider value={value}>{children}</LoadingContext.Provider>;
}

export function useLoading() {
  return useContext(LoadingContext);
}
