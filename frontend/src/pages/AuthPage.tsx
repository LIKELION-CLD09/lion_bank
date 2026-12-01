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
  onSuccess: () => void;
}) {
  const [submitted, setSubmitted] = useState(false);
  const [failed, setFailed] = useState(false);
  const [passwordMismatch, setPasswordMismatch] = useState(false);

  const submit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const data = new FormData(e.currentTarget);
    setSubmitted(true);
    if (mode === "login") {
      const valid = data.get("userId") === "demo" && data.get("password") === "1234";
      setFailed(!valid);
      if (valid) onSuccess();
    } else {
      const mismatch = data.get("password") !== data.get("confirm");
      setPasswordMismatch(mismatch);
      if (!mismatch && data.get("userId") && data.get("email") && data.get("name")) onSuccess();
    }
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
        <form onSubmit={submit} noValidate>
          <Field
            label="아이디"
            required
            error={
              mode === "signup" && submitted
                ? "이미 사용 중인 아이디인지 확인해 주세요."
                : undefined
            }
          >
            <input
              name="userId"
              placeholder="아이디를 입력해 주세요"
              defaultValue={mode === "login" ? "demo" : ""}
            />
          </Field>
          {mode === "signup" && (
            <Field label="이메일" required>
              <input name="email" type="email" placeholder="name@example.com" />
            </Field>
          )}
          <Field label="비밀번호" required>
            <input
              name="password"
              type="password"
              placeholder="비밀번호를 입력해 주세요"
              defaultValue={mode === "login" ? "1234" : ""}
            />
          </Field>
          {mode === "signup" && (
            <Field
              label="비밀번호 확인"
              required
              error={passwordMismatch ? "비밀번호가 일치하지 않습니다." : undefined}
            >
              <input name="confirm" type="password" placeholder="비밀번호를 다시 입력해 주세요" />
            </Field>
          )}
          {mode === "signup" && (
            <Field label="이름" required>
              <input name="name" placeholder="이름을 입력해 주세요" />
            </Field>
          )}
          {mode === "login" && failed && (
            <div className="alert alert-error">
              아이디 또는 비밀번호가 올바르지 않습니다. 다시 확인해 주세요.
            </div>
          )}
          <Button type="submit" className="auth-submit">
            {mode === "login" ? "로그인" : "회원가입"}
          </Button>
        </form>
        {mode === "login" && (
          <p className="demo-hint">
            체험용 계정&nbsp; <b>demo</b> / <b>1234</b>
          </p>
        )}
        <div className="auth-footer">
          {mode === "login" ? "아직 계정이 없으신가요?" : "이미 계정이 있으신가요?"}
          <button onClick={onNavigate}>
            {mode === "login" ? "회원가입" : "로그인으로 돌아가기"}
          </button>
        </div>
      </section>
    </main>
  );
}
