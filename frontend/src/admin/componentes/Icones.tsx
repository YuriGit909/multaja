export function IconeMais() {
  return (
    <svg className="adm-icone" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
      <circle cx="12" cy="12" r="9" />
      <path d="M12 8v8M8 12h8" strokeLinecap="round" />
    </svg>
  );
}

export function IconePrancheta({ className }: { className?: string }) {
  return (
    <svg className={className} viewBox="0 0 56 56" fill="none" stroke="currentColor" strokeWidth="3"
      strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d="M20 9h-6a3 3 0 0 0-3 3v37a3 3 0 0 0 3 3h28a3 3 0 0 0 3-3V12a3 3 0 0 0-3-3h-6" />
      <path d="M21 13V8a2 2 0 0 1 2-2h2.5a2.5 2.5 0 0 1 5 0H33a2 2 0 0 1 2 2v5z" />
      <rect x="17" y="21" width="6" height="6" rx="1" />
      <path d="M27 24h12M27 33h12M27 42h12M17 33l2 2 4-4M17 42l2 2 4-4" />
    </svg>
  );
}
