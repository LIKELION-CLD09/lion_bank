import type { ReactNode } from "react";
import { won } from "../../utils/format";

export default function SummaryCard({
  label,
  value,
  tone,
  icon,
}: {
  label: string;
  value: number;
  tone: string;
  icon: ReactNode;
}) {
  return (
    <article className={`summary-card ${tone}`}>
      <div>
        <p>{label}</p>
        <strong>{won(value)}</strong>
      </div>
      <span className="summary-icon">{icon}</span>
    </article>
  );
}
