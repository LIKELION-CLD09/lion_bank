import type { FormEvent } from "react";
import type { Account, Subscription, Installment, ItemType } from "../../types/index";
import Button from "../common/Button";
import Field from "../common/Field";
import Modal from "../common/Modal";

export default function FormModal({
  type,
  editing,
  accounts,
  error,
  onClose,
  onSubmit,
}: {
  type: ItemType;
  editing: Account | Subscription | Installment | null;
  accounts: Account[];
  error: string;
  onClose: () => void;
  onSubmit: (e: FormEvent<HTMLFormElement>) => void;
}) {
  const names = { account: "계좌", subscription: "정기 구독", installment: "할부" };
  const item: Partial<Account & Subscription & Installment> | null = editing;
  const dayOptions = Array.from({ length: 31 }, (_, i) => i + 1);
  return (
    <Modal
      title={`${names[type]} ${editing ? "수정" : "등록"}`}
      onClose={onClose}
      size={type === "installment" ? "modal-wide" : ""}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>
            취소
          </Button>
          <Button type="submit" form="item-form">
            {editing ? "저장" : "등록"}
          </Button>
        </>
      }
    >
      <form id="item-form" onSubmit={onSubmit} noValidate>
        <Field
          label={type === "account" ? "계좌명" : type === "subscription" ? "구독명" : "항목명"}
          required
        >
          <input
            name="name"
            defaultValue={item?.name ?? ""}
            placeholder={
              type === "account"
                ? "예: 생활비 통장"
                : type === "subscription"
                  ? "예: 넷플릭스"
                  : "예: 노트북"
            }
          />
        </Field>
        {type === "account" ? (
          <>
            <Field label="은행명" required>
              <input name="bank" defaultValue={item?.bank ?? ""} placeholder="예: 국민은행" disabled={!!editing}/>
            </Field>
            <Field label="계좌번호" required>
              <input
                name="accountNumber"
                inputMode="numeric"
                defaultValue={item?.accountNumber ?? ""}
                placeholder="예: 123-456-789012"
                disabled={!!editing}
              />
            </Field>
            <Field label="잔액" required>
              <div className="input-unit">
                <input
                  name="balance"
                  type="number"
                  min="0"
                  defaultValue={item?.balance ?? ""}
                  placeholder="0"
                  disabled={!!editing}
                />
                <span>원</span>
              </div>
            </Field>
          </>
        ) : accounts.length === 0 ? (
          <div className="no-account">먼저 계좌를 등록해 주세요.</div>
        ) : (
          <>
            <Field label="연결 계좌" required>
              <select name="accountId" defaultValue={item?.accountId ?? ""}>
                <option value="" disabled>
                  계좌를 선택해 주세요
                </option>
                {accounts.map((account) => (
                  <option value={account.id} key={account.id}>
                    {account.accountNumber} · {account.bank} · {account.name}
                  </option>
                ))}
              </select>
            </Field>
            <Field label={type === "subscription" ? "월 결제 금액" : "월 납부액"} required>
              <div className="input-unit">
                <input
                  name="amount"
                  type="number"
                  min="1"
                  defaultValue={item?.amount ?? ""}
                  placeholder="0"
                />
                <span>원</span>
              </div>
            </Field>
            {type === "installment" && (
              <div className="form-row">
                <Field label="전체 할부 개월 수" required>
                  <div className="input-unit">
                    <input
                      name="total"
                      type="number"
                      min="1"
                      defaultValue={item?.total ?? ""}
                      placeholder="12"
                    />
                    <span>개월</span>
                  </div>
                </Field>
                <Field label="납부 완료 회차" required>
                  <div className="input-unit">
                    <input name="paid" type="number" min="0" defaultValue={item?.paid ?? 0} />
                    <span>회</span>
                  </div>
                </Field>
              </div>
            )}
            <Field label={type === "subscription" ? "매월 결제일" : "매월 납부일"} required>
              <select name="day" defaultValue={item?.day ?? ""}>
                <option value="" disabled>
                  날짜를 선택해 주세요
                </option>
                {dayOptions.map((day) => (
                  <option value={day} key={day}>
                    매월 {day}일
                  </option>
                ))}
              </select>
            </Field>
          </>
        )}
        {error && <div className="alert alert-error">{error}</div>}
        <div className="form-note">
          <span>i</span> <b>*</b> 표시는 필수 입력 항목입니다. 입력한 금액은 언제든 수정할 수
          있습니다.
        </div>
      </form>
    </Modal>
  );
}
