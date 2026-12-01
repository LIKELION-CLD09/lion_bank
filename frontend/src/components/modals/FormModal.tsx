import type { FormEvent } from "react";
import { useState } from "react";
import type { Account, Subscription, Installment, ItemType } from "../../types/index";
import Button from "../common/Button";
import Field from "../common/Field";
import Modal from "../common/Modal";

export default function FormModal({
  type,
  editing,
  accounts,
  error,
  busy,
  onClose,
  onSubmit,
}: {
  type: ItemType;
  editing: Account | Subscription | Installment | null;
  accounts: Account[];
  error: string;
  busy: boolean;
  onClose: () => void;
  onSubmit: (e: FormEvent<HTMLFormElement>) => void;
}) {
  const names = { account: "계좌", subscription: "정기 구독", installment: "할부" };
  const item: Partial<Account & Subscription & Installment> | null = editing;
  const [totalMonths, setTotalMonths] = useState(String(item?.total ?? ""));
  const [paidCount, setPaidCount] = useState(String(item?.paid ?? 0));
  const exceedsTotal = type === "installment" && totalMonths !== "" && paidCount !== ""
    && Number(paidCount) > Number(totalMonths);
  const dayOptions = Array.from({ length: 31 }, (_, i) => i + 1);
  return (
    <Modal
      title={`${names[type]} ${editing ? "수정" : "등록"}`}
      onClose={onClose}
      size={type === "installment" ? "modal-wide" : ""}
      footer={
        <>
          <Button variant="secondary" onClick={onClose} disabled={busy}>
            취소
          </Button>
          <Button type="submit" form="item-form" disabled={busy || exceedsTotal || (type !== "account" && !accounts.length)}>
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
                placeholder="13자리 번호 임의 생성"
                disabled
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
            <Field label={type === "subscription" ? "월 결제 금액" : "할부 총액"} required={type === "subscription" || !editing}>
              <div className="input-unit">
                <input
                  name={type === "subscription" ? "amount" : "totalAmount"}
                  type="number"
                  min="1"
                  defaultValue={type === "subscription" ? item?.amount ?? "" : ""}
                  placeholder={type === "installment" && editing ? "변경할 경우에만 입력" : "0"}
                />
                <span>원</span>
              </div>
            </Field>
            {type === "installment" && editing && <p className="field-help">총액을 비워 두면 기존 총액을 유지합니다. 현재 월 납부액: {item?.amount?.toLocaleString()}원</p>}
            {type === "installment" && (
              <div className="form-row">
                <Field label="전체 할부 개월 수" required>
                  <div className="input-unit">
                    <input
                      name="total"
                      type="number"
                      min="2"
                      value={totalMonths}
                      onChange={(e) => setTotalMonths(e.target.value)}
                      placeholder="12"
                    />
                    <span>개월</span>
                  </div>
                </Field>
                <Field label="납부 완료 회차" required>
                  <div className="input-unit">
                    <input name="paid" type="number" min="0" max={totalMonths === "" ? undefined : Number(totalMonths)}
                      value={paidCount} onChange={(e) => setPaidCount(e.target.value)}
                      aria-invalid={exceedsTotal} aria-describedby={exceedsTotal ? "installment-count-error" : undefined} />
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
        {exceedsTotal && <div id="installment-count-error" className="alert alert-error" role="alert">납부 완료 회차는 전체 할부 개월 수를 초과할 수 없습니다.</div>}
        {!exceedsTotal && error && <div className="alert alert-error">{error}</div>}
        <div className="form-note">
          <span>i</span> <b>*</b> 표시는 필수 입력 항목입니다. 입력한 금액은 언제든 수정할 수
          있습니다.
        </div>
      </form>
    </Modal>
  );
}
