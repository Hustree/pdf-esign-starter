import { LoadingProvider, useLoading } from './app/contexts/LoadingContext';
import { FeatureFlagsProvider } from './app/contexts/FeatureFlagsContext';
import { SignForm } from './components/sign/SignForm';

function LoadingBar() {
  const { loading } = useLoading();
  if (!loading) return null;
  return (
    <div className="fixed left-0 right-0 top-0 h-1 animate-pulse bg-blue-600" role="progressbar" aria-label="loading" />
  );
}

function Shell() {
  return (
    <>
      <LoadingBar />
      <main className="mx-auto max-w-3xl p-8">
        <header className="mb-8">
          <h1 className="text-3xl font-semibold tracking-tight">PDF E-Signature</h1>
          <p className="mt-1 text-slate-600">
            Upload a PDF, add your signature, download the signed document.
          </p>
        </header>
        <section className="rounded-lg border border-slate-200 bg-white p-6 shadow-sm">
          <SignForm />
        </section>
        <footer className="mt-6 text-xs text-slate-500">
          Signed by{' '}
          <a
            href="https://github.com/joshuabascos/pdf-esign-reference"
            className="underline hover:text-slate-700"
          >
            pdf-esign-reference
          </a>
          {' · '}
          <a href="/api/config" className="underline hover:text-slate-700">
            live config
          </a>
        </footer>
      </main>
    </>
  );
}

function App() {
  return (
    <FeatureFlagsProvider>
      <LoadingProvider>
        <Shell />
      </LoadingProvider>
    </FeatureFlagsProvider>
  );
}

export default App;
