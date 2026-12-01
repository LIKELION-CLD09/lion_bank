export default function Logo() {
  return (
    <div className="brand">
      <span className="brand-mark" aria-hidden="true">
        <svg viewBox="0 0 24 24">
          <path d="M5 16.5V9.8c0-.8.4-1.5 1.1-1.9l5-2.8c.6-.3 1.3-.3 1.9 0l5 2.8c.6.4 1 1.1 1 1.9v6.7c0 1.1-.9 2-2 2H7c-1.1 0-2-.9-2-2Z" />
          <path d="M8.5 13.5h7M8.5 10.5h4" />
        </svg>
      </span>
      <span>월말 잔고</span>
    </div>
  );
}
