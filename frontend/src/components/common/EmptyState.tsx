import { icons } from "./icons";
import Button from "./Button";

export default function EmptyState({
  label,
  action,
  onClick,
}: {
  label: string;
  action: string;
  onClick: () => void;
}) {
  return (
    <div className="empty-state">
      <div className="empty-icon">{icons.wallet}</div>
      <b>{label}</b>
      <p>새 항목을 등록하고 자금 현황을 확인해 보세요.</p>
      <Button onClick={onClick}>{action}</Button>
    </div>
  );
}
