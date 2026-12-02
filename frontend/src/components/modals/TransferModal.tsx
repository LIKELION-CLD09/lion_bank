import type { FormEvent } from "react";
import { useState } from "react";
import type { Account } from "../../types/index";
import { won } from "../../utils/format";
import Button from "../common/Button";
import Field from "../common/Field";
import { errorMessage } from "../../api/client";

export default function TransferModal({
  accounts,
  onTransfer,
  onClose,
  initialAccountId,
  busy,
}: {
  accounts: Account[];
  onTransfer: (accountId: number, amount: number, recipient: string, bank: string, accountNumber: string) => Promise<boolean>;
  onClose: () => void;
  initialAccountId?: number;
  busy: boolean;
}) {
  const [error, setError] = useState("");
  const [completed, setCompleted] = useState<{ recipient: string; amount: number } | null>(null);
  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (busy) return;
    const data = new FormData(e.currentTarget);
    const accountId = Number(data.get("accountId"));
    const amount = Number(data.get("amount"));
    const bank = String(data.get("bank") ?? "").trim();
    const accountNumber = String(data.get("accountNumber") ?? "").trim();
    const recipient = String(data.get("recipient") ?? "").trim();
    if (!accountId || !bank || !accountNumber || !recipient) {
      setError("모든 필수 항목을 올바르게 입력해 주세요.");
      return;
    }
    if (!Number.isSafeInteger(amount) || amount <= 0) {
      setError("송금 금액은 1원 이상의 정수로 입력해 주세요.");
      return;
    }
    if (!/^\d+$/.test(accountNumber) || recipient.length > 255) {
      setError("계좌번호는 숫자만, 받는 분 이름은 255자 이하로 입력해 주세요.");
      return;
    }
    setError("");
    try {
      if (await onTransfer(accountId, amount, recipient, bank, accountNumber))
        setCompleted({ recipient, amount });
    } catch (error) { setError(errorMessage(error)); }
  };

  if (completed)
    return (
      <div className="modal-backdrop" role="presentation">
        <section
          className="modal transfer-modal"
          role="dialog"
          aria-modal="true"
          aria-label="송금 완료"
        >
          <div className="complete-card">
            <span className="complete-icon">✓</span>
            <p>송금 완료</p>
            <h1>
              {completed.recipient}님에게
              <br />
              <b>{won(completed.amount)}</b>을 보냈습니다.
            </h1>
            <div className="complete-info">
              <span>처리 결과</span>
              <b>정상 처리</b>
            </div>
            <Button onClick={onClose}>확인</Button>
            <Button variant="text" onClick={() => setCompleted(null)}>
              한 번 더 송금하기
            </Button>
          </div>
        </section>
      </div>
    );

  return (
    <div
      className="modal-backdrop"
      role="presentation"
      onMouseDown={(e) => e.target === e.currentTarget && onClose()}
    >
      <section
        className="modal transfer-modal"
        role="dialog"
        aria-modal="true"
        aria-label="송금하기"
      >
        <header>
          <div>
            <span className="modal-eyebrow">테스트 송금</span>
            <h2>송금하기</h2>
          </div>
          <button className="close-btn" onClick={onClose} aria-label="닫기" disabled={busy}>
            ×
          </button>
        </header>
        <div className="transfer-modal-body">
          <div className="card-title">
            <span>1</span>
            <div>
              <h2>보내는 계좌</h2>
              <p>송금할 금액이 출금될 계좌를 선택해 주세요.</p>
            </div>
          </div>
          <form id="transfer-form" onSubmit={submit} noValidate>
            <fieldset disabled={busy} style={{ border: 0, padding: 0, margin: 0, minWidth: 0 }}>
            <Field label="출금 계좌" required>
              <select name="accountId" defaultValue={initialAccountId ?? ""}>
                <option value="" disabled>
                  계좌를 선택해 주세요
                </option>
                {accounts.map((account) => (
                  <option key={account.id} value={account.id}>
                    {account.name} · {account.bank} · {won(account.balance)}
                  </option>
                ))}
              </select>
            </Field>
            <div className="form-divider" />
            <div className="card-title">
              <span>2</span>
              <div>
                <h2>받는 분 정보</h2>
                <p>받는 분의 계좌 정보를 입력해 주세요.</p>
              </div>
            </div>
            <div className="form-row">
              <Field label="은행" required>
                <input name="bank" list="transfer-banks" placeholder="받는 계좌의 은행명" />
                <datalist id="transfer-banks">
                  {[...new Set(["국민은행", "신한은행", "우리은행", "하나은행", "토스뱅크", ...accounts.map((account) => account.bank)])].map((bank) => (
                    <option key={bank}>{bank}</option>
                  ))}
                </datalist>
              </Field>
              <Field label="계좌번호" required>
                <input
                  name="accountNumber"
                  inputMode="numeric"
                  placeholder="'-' 없이 숫자만 입력"
                />
              </Field>
            </div>
            <Field label="받는 분" required>
              <input name="recipient" maxLength={255} placeholder="받는 분 이름을 입력해 주세요" />
            </Field>
            <Field label="송금 금액" required>
              <div className="input-unit transfer-input">
                <input name="amount" type="number" min="1" placeholder="0" />
                <span>원</span>
              </div>
            </Field>
            <div className="quick-amounts">
              {[10000, 50000, 100000, 500000].map((amount) => (
                <button
                  type="button"
                  key={amount}
                  onClick={(e) => {
                    const input = e.currentTarget
                      .closest("form")
                      ?.elements.namedItem("amount") as HTMLInputElement;
                    if (input) input.value = String(Number(input.value || 0) + amount);
                  }}
                >
                  +{amount / 10000}만원
                </button>
              ))}
            </div>
            </fieldset>
            {error && <div className="alert alert-error transfer-error" role="alert">{error}</div>}
          </form>
          <div className="inline-test-notice">
            <span>i</span> 서비스에 등록된 계좌로 테스트 송금합니다. 보내는 계좌와 받는 계좌의
            잔액 및 거래 내역에 반영됩니다. 받는 분 이름은 거래 메모로 사용됩니다.
          </div>
        </div>
        <footer>
          <Button variant="secondary" onClick={onClose} disabled={busy}>
            취소
          </Button>
          <Button type="submit" form="transfer-form" disabled={busy || accounts.length === 0}>
            {busy ? "송금 처리 중…" : "송금하기"}
          </Button>
        </footer>
      </section>
    </div>
  );
}
