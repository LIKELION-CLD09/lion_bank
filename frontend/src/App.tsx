import { useBanking } from "./hooks/useBanking";
import AuthPage from "./pages/AuthPage";
import TransferModal from "./components/modals/TransferModal";
import MyPage from "./pages/MyPage";
import FormModal from "./components/modals/FormModal";
import AppHeader from "./components/layout/AppHeader";
import DashboardPage from "./pages/DashboardPage";
import DeleteConfirmModal from "./components/modals/DeleteConfirmModal";

export default function App() {
  const banking = useBanking();
  const {
    screen,
    setScreen,
    accounts,
    subscriptions,
    installments,
    profile,
    setProfile,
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
    notify,
    save,
    requestDelete,
    confirmDelete,
    transfer,
  } = banking;

  if (screen === "login")
    return (
      <AuthPage
        mode="login"
        onNavigate={() => setScreen("signup")}
        onSuccess={() => setScreen("home")}
      />
    );
  if (screen === "signup")
    return (
      <AuthPage
        mode="signup"
        onNavigate={() => setScreen("login")}
        onSuccess={() => setScreen("login")}
      />
    );

  return (
    <div className="app-shell">
      <AppHeader screen={screen} setScreen={setScreen} profile={profile} setModal={setModal} />
      {screen === "home" && (
        <DashboardPage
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
          onSave={(next) => {
            setProfile(next);
            notify("계정 정보가 저장되었습니다.");
          }}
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
          onClose={() => setModal(null)}
          onSubmit={save}
        />
      )}
      {modal === "delete" && deleteTarget && (
        <DeleteConfirmModal
          setModal={setModal}
          deleteTarget={deleteTarget}
          formError={formError}
          confirmDelete={confirmDelete}
        />
      )}
      {modal === "transfer" && (
        <TransferModal accounts={accounts} onTransfer={transfer} onClose={() => setModal(null)} />
      )}
    </div>
  );
}
