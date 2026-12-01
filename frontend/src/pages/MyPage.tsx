import type { Profile } from "../types";
import type { FormEvent } from "react";
import { useState } from "react";
import Button from "../components/common/Button";
import Field from "../components/common/Field";

export default function MyPage({
  profile,
  onSave,
}: {
  profile: Profile;
  onSave: (profile: Profile) => void;
}) {
  const [error, setError] = useState("");
  const submit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const data = new FormData(e.currentTarget);
    const next = {
      name: String(data.get("name") ?? "").trim(),
      userId: profile.userId,
      email: String(data.get("email") ?? "").trim(),
    };
    const password = String(data.get("password") ?? "");
    const confirm = String(data.get("confirm") ?? "");
    if (!next.name || !next.email) return setError("이름과 이메일을 입력해 주세요.");
    if (password && password !== confirm) return setError("새 비밀번호가 일치하지 않습니다.");
    setError("");
    onSave(next);
  };
  return (
    <main className="subpage">
      <div className="subpage-heading">
        <p>계정 관리</p>
        <h1>마이페이지</h1>
        <span>내 계정 정보와 비밀번호를 수정할 수 있습니다.</span>
      </div>
      <div className="mypage-layout">
        <aside className="profile-card">
          <span className="profile-avatar">{profile.name.slice(0, 1)}</span>
          <h2>{profile.name}</h2>
          <p>{profile.email}</p>
          <div>
            <span>가입일</span>
            <b>2025. 03. 12.</b>
          </div>
        </aside>
        <section className="form-card mypage-form">
          <div className="form-section-heading">
            <h2>기본 정보</h2>
            <p>회원가입 시 입력한 계정 정보입니다.</p>
          </div>
          <form id="profile-form" onSubmit={submit} noValidate>
            <Field label="아이디">
              <input value={profile.userId} disabled />
              <span className="field-help">아이디는 변경할 수 없습니다.</span>
            </Field>
            <Field label="이름" required>
              <input name="name" defaultValue={profile.name} />
            </Field>
            <Field label="이메일">
              <input name="email" type="email" defaultValue={profile.email} disabled/>
            </Field>
            <div className="form-divider" />
            <div className="form-section-heading">
              <h2>비밀번호 변경</h2>
              <p>변경할 때만 새 비밀번호를 입력해 주세요.</p>
            </div>
            <Field label="새 비밀번호">
              <input name="password" type="password" placeholder="새 비밀번호를 입력해 주세요" />
            </Field>
            <Field label="새 비밀번호 확인" error={error.includes("비밀번호") ? error : undefined}>
              <input
                name="confirm"
                type="password"
                placeholder="새 비밀번호를 다시 입력해 주세요"
              />
            </Field>
            {error && !error.includes("비밀번호") && (
              <div className="alert alert-error">{error}</div>
            )}
          </form>
          <div className="form-actions">
            <Button type="submit" form="profile-form">
              변경 내용 저장
            </Button>
          </div>
        </section>
      </div>
    </main>
  );
}
