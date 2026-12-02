import type { BankingController } from "../../hooks/useBanking";
import Logo from "../common/Logo";
import Button from "../common/Button";

type Props = Pick<BankingController, "screen" | "setScreen" | "profile" | "logout" | "busy">;

export default function AppHeader({ screen, setScreen, profile, logout, busy }: Props) {
  return (
    <header className="topbar">
      <div className="topbar-left">
        <Logo />
        <nav className="main-nav" aria-label="주요 메뉴">
          <button className={screen === "home" ? "active" : ""} onClick={() => setScreen("home")}>
            홈
          </button>
          <button
            className={screen === "mypage" ? "active" : ""}
            onClick={() => setScreen("mypage")}
          >
            마이페이지
          </button>
        </nav>
      </div>
      <div className="user-area">
        <span className="avatar">{profile.name.slice(0, 1)}</span>
        <span>
          <b>{profile.name}</b> 님
        </span>
        <Button variant="secondary" onClick={() => void logout()} disabled={busy}>
          로그아웃
        </Button>
      </div>
    </header>
  );
}
