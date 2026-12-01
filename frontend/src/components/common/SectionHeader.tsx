import Button from "./Button";

export default function SectionHeader({
  title,
  count,
  action,
  onClick,
}: {
  title: string;
  count: number;
  action: string;
  onClick: () => void;
}) {
  return (
    <div className="section-header">
      <div>
        <h2>{title}</h2>
        <span>{count}개</span>
      </div>
      <Button onClick={onClick}>
        <span className="plus">+</span>
        {action}
      </Button>
    </div>
  );
}
