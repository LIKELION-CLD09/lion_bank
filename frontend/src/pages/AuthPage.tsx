import { request, errorMessage } from "../api/client";
import type { UserResponse } from "../api/banking";
import type { FormEvent } from "react";
import { useState } from "react";
import Logo from "../components/common/Logo";
import Button from "../components/common/Button";
import Field from "../components/common/Field";

export default function AuthPage({
  mode,
  onNavigate,
  onSuccess,
}: {
  mode: "login" | "signup";
  onNavigate: () => void;
  onSuccess: (user: UserResponse) => void | Promise<void>;
}) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (busy) return;
    const data = new FormData(e.currentTarget);
    const text = (key: string) => String(data.get(key) ?? "");
    if (mode === "signup" && text("password") !== text("confirm")) return setError("비밀번호가 일치하지 않습니다.");
    setBusy(true); setError("");
    try {
      const user = await request<UserResponse>(mode === "login" ? "/users/login" : "/users", "POST", {
        loginId: text("userId").trim(), password: text("password"),
        ...(mode === "signup" ? { email: text("email").trim(), name: text("name").trim(), passwordConfirm: text("confirm") } : {}),
      });
      await onSuccess(user);
    } catch (error) { setError(errorMessage(error)); }
    finally { setBusy(false); }
  };

  return (
    <main className="auth-page">
      <div className="auth-glow glow-one" />
      <div className="auth-glow glow-two" />
      <section className="auth-card">
        <div className="auth-heading">
          <Logo />
          <h1>{mode === "login" ? "다시 만나서 반가워요" : "월말 잔고 시작하기"}</h1>
          <p>
            {mode === "login"
              ? "예정된 지출까지 확인하는 나의 자금 관리"
              : "간단한 정보로 나만의 자금 관리를 시작해 보세요"}
          </p>
        </div>
        <form onSubmit={submit}>
          <Field
            label="아이디"
            required
          >
            <input
              name="userId"
              placeholder="아이디를 입력해 주세요"
              pattern={mode === "signup" ? "[a-z0-9]{4,20}" : undefined}
              title="영문 소문자와 숫자 4~20자"
              autoComplete="username" required
            />
          </Field>
          {mode === "signup" && (
            <Field label="이메일" required>
              <input name="email" type="email" required placeholder="name@example.com" />
            </Field>
          )}
          <Field label="비밀번호" required>
            <input
              name="password"
              type="password"
              placeholder="비밀번호를 입력해 주세요"
              minLength={mode === "signup" ? 8 : undefined}
              maxLength={mode === "signup" ? 64 : undefined}
              autoComplete={mode === "login" ? "current-password" : "new-password"} required
            />
          </Field>
          {mode === "signup" && (
            <Field
              label="비밀번호 확인"
              required
            >
              <input name="confirm" type="password" required placeholder="비밀번호를 다시 입력해 주세요" />
            </Field>
          )}
          {mode === "signup" && (
            <Field label="이름" required>
              <input name="name" required maxLength={50} placeholder="이름을 입력해 주세요" />
            </Field>
          )}
          {error && <div className="alert alert-error" role="alert">{error}</div>}
          <Button type="submit" className="auth-submit" disabled={busy}>
            {mode === "login" ? "로그인" : "회원가입"}
          </Button>
        </form>
        <div className="auth-footer">
          {mode === "login" ? "아직 계정이 없으신가요?" : "이미 계정이 있으신가요?"}
          <button onClick={onNavigate} disabled={busy}>
            {mode === "login" ? "회원가입" : "로그인으로 돌아가기"}
          </button>
        </div>
      </section>
    </main>
  );
}
