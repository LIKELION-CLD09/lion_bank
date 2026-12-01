import type { ReactNode } from "react";

export default function Modal({
  title,
  onClose,
  children,
  footer,
  size = "",
}: {
  title: string;
  onClose: () => void;
  children: ReactNode;
  footer: ReactNode;
  size?: string;
}) {
  return (
    <div
      className="modal-backdrop"
      role="presentation"
      onMouseDown={(e) => e.target === e.currentTarget && onClose()}
    >
      <section className={`modal ${size}`} role="dialog" aria-modal="true" aria-label={title}>
        <header>
          <h2>{title}</h2>
          <button className="close-btn" onClick={onClose} aria-label="닫기">
            ×
          </button>
        </header>
        <div className="modal-body">{children}</div>
        <footer>{footer}</footer>
      </section>
    </div>
  );
}
