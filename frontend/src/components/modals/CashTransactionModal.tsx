import type { FormEvent } from "react";
import type { Account } from "../../types";
import { won } from "../../utils/format";
import Modal from "../common/Modal";
import Field from "../common/Field";
import Button from "../common/Button";

export default function CashTransactionModal({ type, account, busy, error, onClose, onSubmit }: {
  type: "deposit" | "withdraw";
  account: Account;
  busy: boolean;
  error: string;
  onClose: () => void;
  onSubmit: (event: FormEvent<HTMLFormElement>) => void;
}) {
  const label = type === "deposit" ? "입금" : "출금";
  return (
    <Modal title={`${label}하기`} onClose={onClose} footer={
      <>
        <Button variant="secondary" onClick={onClose} disabled={busy}>취소</Button>
        <Button type="submit" form="cash-transaction-form" disabled={busy}>
          {busy ? "처리 중…" : `${label}하기`}
        </Button>
      </>
    }>
      <p><b>{account.name}</b> · {account.bank}</p>
      <p className="account-number">{account.accountNumber}</p>
      <p>현재 잔액: <b>{won(account.balance)}</b></p>
      <form id="cash-transaction-form" onSubmit={onSubmit} noValidate aria-busy={busy}>
        <Field label={`${label} 금액`} required>
          <div className="input-unit">
            <input name="amount" type="number" inputMode="numeric" min="1" step="1"
              max={Number.MAX_SAFE_INTEGER} placeholder="금액을 입력해 주세요" autoFocus disabled={busy} />
            <span>원</span>
          </div>
        </Field>
        <Field label="메모 (선택)">
          <input name="memo" maxLength={255} placeholder="255자 이내로 입력해 주세요" disabled={busy} />
        </Field>
        {error && <div className="alert alert-error" role="alert">{error}</div>}
      </form>
    </Modal>
  );
}
