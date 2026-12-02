import type { Profile } from "../types";
import type { ProfileUpdate } from "../api/banking";
import { errorMessage } from "../api/client";
import type { FormEvent } from "react";
import { useState } from "react";
import Button from "../components/common/Button";
import Field from "../components/common/Field";
import Modal from "../components/common/Modal";

export default function MyPage({ profile, onSave, onWithdraw }: {
  profile: Profile;
  onSave: (data: ProfileUpdate) => Promise<void>;
  onWithdraw: (password: string) => Promise<void>;
}) {
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [withdrawing, setWithdrawing] = useState(false);
  const closeWithdraw = () => {
    if (busy) return;
    setWithdrawing(false);
    setError("");
  };
  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (busy) return;
    const form = e.currentTarget;
    const data = new FormData(form);
    const text = (key: string) => String(data.get(key) ?? "");
    if (!text("currentPassword")) return setError("현재 비밀번호를 입력해 주세요.");
    if (text("password") !== text("confirm")) return setError("새 비밀번호가 일치하지 않습니다.");
    setBusy(true); setError("");
    try {
      await onSave({
        name: text("name").trim(), email: text("email").trim(), currentPassword: text("currentPassword"),
        ...(text("password") ? { newPassword: text("password"), newPasswordConfirm: text("confirm") } : {}),
      });
      for (const key of ["currentPassword", "password", "confirm"]) (form.elements.namedItem(key) as HTMLInputElement).value = "";
    } catch (error) { setError(errorMessage(error)); }
    finally { setBusy(false); }
  };
  const withdraw = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (busy) return;
    const password = String(new FormData(e.currentTarget).get("withdrawPassword") ?? "");
    setBusy(true); setError("");
    try { await onWithdraw(password); setWithdrawing(false); }
    catch (error) { setError(errorMessage(error)); }
    finally { setBusy(false); }
  };
  return (
    <main className="subpage">
      <div className="subpage-heading"><p>계정 관리</p><h1>마이페이지</h1><span>회원 정보와 비밀번호를 변경할 수 있습니다.</span></div>
      <div className="mypage-layout">
        <aside className="profile-card"><span className="profile-avatar">{profile.name.slice(0, 1)}</span><h2>{profile.name}</h2><p>{profile.email}</p></aside>
        <section className="form-card mypage-form">
          <div className="form-section-heading"><h2>기본 정보</h2><p>정보 변경 시 현재 비밀번호가 필요합니다.</p></div>
          <form id="profile-form" onSubmit={submit}>
            <Field label="아이디"><input value={profile.userId} disabled /></Field>
            <Field label="이름" required><input name="name" defaultValue={profile.name} required maxLength={50} /></Field>
            <Field label="이메일" required><input name="email" type="email" defaultValue={profile.email} required maxLength={255} /></Field>
            <Field label="현재 비밀번호" required><input name="currentPassword" type="password" autoComplete="current-password" required /></Field>
            <div className="form-divider" />
            <div className="form-section-heading"><h2>비밀번호 변경</h2><p>변경할 경우에만 영문과 숫자를 포함한 8~64자로 입력해 주세요.</p></div>
            <Field label="새 비밀번호"><input name="password" type="password" autoComplete="new-password" minLength={8} maxLength={64} /></Field>
            <Field label="새 비밀번호 확인"><input name="confirm" type="password" autoComplete="new-password" /></Field>
            {!withdrawing && error && <div className="alert alert-error" role="alert">{error}</div>}
            <div className="form-actions"><Button type="submit" disabled={busy}>변경 사항 저장</Button></div>
          </form>
          <div className="form-divider" />
          <Button variant="danger" disabled={busy} onClick={() => { setWithdrawing(true); setError(""); }}>회원 탈퇴</Button>
        </section>
      </div>
      {withdrawing && (
        <Modal
          title="회원 탈퇴"
          onClose={closeWithdraw}
          footer={
            <>
              <Button type="button" variant="secondary" disabled={busy} onClick={closeWithdraw}>취소</Button>
              <Button type="submit" form="withdraw-form" variant="danger" disabled={busy}>
                {busy ? "탈퇴 처리 중..." : "탈퇴 확정"}
              </Button>
            </>
          }
        >
          <form id="withdraw-form" onSubmit={withdraw}>
            <div className="form-section-heading">
              <p>탈퇴하면 이 계정으로 로그인할 수 없습니다.<br />탈퇴하려면 비밀번호를 입력하고 확인해 주세요.</p>
            </div>
            <Field label="탈퇴 확인 비밀번호" required>
              <input name="withdrawPassword" type="password" autoComplete="current-password" required autoFocus disabled={busy} />
            </Field>
            {error && <div className="alert alert-error" role="alert">{error}</div>}
          </form>
        </Modal>
      )}
    </main>
  );
}
