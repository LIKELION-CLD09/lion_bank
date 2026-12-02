import type { BankingController } from "../hooks/useBanking";
import { icons } from "../components/common/icons";
import SummaryCard from "../components/dashboard/SummaryCard";
import AccountsSection from "../components/dashboard/AccountsSection";
import SubscriptionsSection from "../components/dashboard/SubscriptionsSection";
import InstallmentsSection from "../components/dashboard/InstallmentsSection";
import TransactionsSection from "../components/dashboard/TransactionsSection";

type Props = Pick<
  BankingController,
  | "accounts"
  | "openCashTransaction"
  | "openTransfer"
  | "busy"
  | "loading"
  | "subscriptions"
  | "installments"
  | "profile"
  | "setModal"
  | "transactionType"
  | "setTransactionType"
  | "transactionAccount"
  | "setTransactionAccount"
  | "transactionQuery"
  | "setTransactionQuery"
  | "transactionPage"
  | "setTransactionPage"
  | "accountBalance"
  | "planned"
  | "accountName"
  | "filteredTransactions"
  | "transactionPageCount"
  | "visibleTransactions"
  | "openForm"
  | "requestDelete"
>;

export default function DashboardPage({
  accounts,
  openCashTransaction,
  openTransfer,
  busy,
  loading,
  subscriptions,
  installments,
  profile,
  setModal,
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
  openForm,
  requestDelete,
}: Props) {
  const today = new Date();
  return (
    <main className="dashboard">
      <div className="page-heading">
        <div>
          <p>  {today.getFullYear()}년 {String(today.getMonth() + 1).padStart(2, "0")}월</p>
          <h1>안녕하세요, {profile.name}님</h1>
          <span>이번 달 자금 현황을 한눈에 확인해 보세요.</span>
        </div>
      </div>
      <section className="summary-grid">
        <SummaryCard
          label="전체 계좌 잔액"
          value={accountBalance}
          tone="blue"
          icon={icons.wallet}
        />
        <SummaryCard
          label="향후 1개월 예정 지출"
          value={planned}
          tone="orange"
          icon={icons.calendar}
        />
        <SummaryCard
          label="예상 가용 금액"
          value={accountBalance - planned}
          tone="green"
          icon={icons.check}
        />
      </section>
      <p className="calculation-note">
        정기 구독료와 할부 납부액을 포함합니다.
      </p>

      <AccountsSection accounts={accounts} openForm={openForm} requestDelete={requestDelete}
        openCashTransaction={openCashTransaction} openTransfer={openTransfer} busy={busy} loading={loading} />

      <SubscriptionsSection
        subscriptions={subscriptions}
        accountName={accountName}
        openForm={openForm}
        requestDelete={requestDelete}
      />

      <InstallmentsSection
        installments={installments}
        accountName={accountName}
        openForm={openForm}
        requestDelete={requestDelete}
      />

      <TransactionsSection
        accounts={accounts}
        openTransfer={openTransfer}
        busy={busy}
        loading={loading}
        transactionType={transactionType}
        setTransactionType={setTransactionType}
        transactionAccount={transactionAccount}
        setTransactionAccount={setTransactionAccount}
        transactionQuery={transactionQuery}
        setTransactionQuery={setTransactionQuery}
        transactionPage={transactionPage}
        setTransactionPage={setTransactionPage}
        accountName={accountName}
        filteredTransactions={filteredTransactions}
        transactionPageCount={transactionPageCount}
        visibleTransactions={visibleTransactions}
      />

      <section className="state-samples">
        <div className="state-heading">
          <h2>기본 상태 안내</h2>
          <p>서비스에서 다음과 같이 상태를 안내합니다.</p>
        </div>
        <div className="state-grid">
          <div className="state-card">
            <span className="state-dot success">✓</span>
            <div>
              <b>저장·삭제 성공</b>
              <p>완료 알림 후 목록을 바로 갱신합니다.</p>
            </div>
          </div>
          <div className="state-card">
            <span className="state-dot error">!</span>
            <div>
              <b>입력 오류</b>
              <p>입력 필드 아래에서 원인을 안내합니다.</p>
            </div>
          </div>
          <div className="state-card">
            <span className="state-dot retry">↻</span>
            <div>
              <b>저장 실패</b>
              <p>입력 내용을 유지하고 재시도를 안내합니다.</p>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
}
