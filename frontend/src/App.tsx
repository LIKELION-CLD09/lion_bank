import { useBanking } from "./hooks/useBanking";
import AuthPage from "./pages/AuthPage";
import MyPage from "./pages/MyPage";
import FormModal from "./components/modals/FormModal";
import AppHeader from "./components/layout/AppHeader";
import DashboardPage from "./pages/DashboardPage";
import DeleteConfirmModal from "./components/modals/DeleteConfirmModal";
import CashTransactionModal from "./components/modals/CashTransactionModal";
import TransferModal from "./components/modals/TransferModal";

export default function App() {
  const banking = useBanking();
  const {
    screen,
    setScreen,
    accounts,
    subscriptions,
    installments,
    profile,
    initializing, loading, loadError, busy, refresh, authenticated, logout, saveProfile, withdraw,
    modal,
    setModal,
    deleteTarget,
    formError,
    toast,
    transactionType,
    setTransactionType,
    transactionAccount,
    setTransactionAccount,
    transactionQuery,
    setTransactionQuery,
    transactionPage,
    setTransactionPage,
    accountBalance,
    planned,
    accountName,
    filteredTransactions,
    transactionPageCount,
    visibleTransactions,
    editing,
    openForm,
    save,
    requestDelete,
    confirmDelete,
  } = banking;

  if (initializing) return <main className="auth-page" role="status">로그인 상태를 확인하고 있습니다.</main>;

  if (screen === "login")
    return (
      <><div role="alert">{loadError}</div><AuthPage
        key="login"
        mode="login"
        onNavigate={() => setScreen("signup")}
        onSuccess={authenticated}
      /></>
    );
  if (screen === "signup")
    return (
      <AuthPage
        key="signup"
        mode="signup"
        onNavigate={() => setScreen("login")}
        onSuccess={() => setScreen("login")}
      />
    );

  return (
    <div className="app-shell">
      <AppHeader screen={screen} setScreen={setScreen} profile={profile} logout={logout} busy={busy} />
      {loading && <div role="status">최신 정보를 불러오는 중입니다.</div>}
      {loadError && <div className="alert alert-error" role="alert">{loadError} <button onClick={() => void refresh()} disabled={loading}>다시 불러오기</button></div>}
      {screen === "home" && (
        <DashboardPage
          openCashTransaction={banking.openCashTransaction}
          openTransfer={banking.openTransfer}
          busy={busy}
          loading={loading}
          accounts={accounts}
          subscriptions={subscriptions}
          installments={installments}
          profile={profile}
          setModal={setModal}
          transactionType={transactionType}
          setTransactionType={setTransactionType}
          transactionAccount={transactionAccount}
          setTransactionAccount={setTransactionAccount}
          transactionQuery={transactionQuery}
          setTransactionQuery={setTransactionQuery}
          transactionPage={transactionPage}
          setTransactionPage={setTransactionPage}
          accountBalance={accountBalance}
          planned={planned}
          accountName={accountName}
          filteredTransactions={filteredTransactions}
          transactionPageCount={transactionPageCount}
          visibleTransactions={visibleTransactions}
          openForm={openForm}
          requestDelete={requestDelete}
        />
      )}
      {screen === "mypage" && (
        <MyPage
          profile={profile}
          onSave={saveProfile}
          onWithdraw={withdraw}
        />
      )}
      <footer className="site-footer">
        월말 잔고 · 직접 입력으로 간단하게 관리하는 나의 자금 계획
      </footer>

      {toast && (
        <div className="toast">
          <span>✓</span>
          {toast}
        </div>
      )}

      {(modal === "account" || modal === "subscription" || modal === "installment") && (
        <FormModal
          type={modal}
          editing={editing ?? null}
          accounts={accounts}
          error={formError}
          busy={busy}
          onClose={() => { if (!busy) setModal(null); }}
          onSubmit={save}
        />
      )}
      {modal === "delete" && deleteTarget && (
        <DeleteConfirmModal
          setModal={setModal}
          deleteTarget={deleteTarget}
          formError={formError}
          confirmDelete={confirmDelete}
          busy={busy}
        />
      )}
      {modal === "transfer" && (
        <TransferModal accounts={accounts.filter((account) => account.status === "ACTIVE")}
          initialAccountId={banking.cashAccount?.id} busy={busy}
          onTransfer={banking.transfer} onClose={() => { if (!busy) setModal(null); }} />
      )}
      {(modal === "deposit" || modal === "withdraw") && banking.cashAccount && (
        <CashTransactionModal
          key={`${modal}-${banking.cashAccount.id}`}
          type={modal} account={banking.cashAccount} busy={busy} error={formError}
          onClose={() => { if (!busy) setModal(null); }}
          onSubmit={banking.submitCashTransaction}
        />
      )}

    </div>
  );
}
