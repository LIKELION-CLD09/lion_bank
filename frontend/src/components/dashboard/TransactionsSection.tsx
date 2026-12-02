import { won } from "../../utils/format";
import type { BankingController } from "../../hooks/useBanking";
import Button from "../common/Button";

type Props = Pick<
  BankingController,
  | "accounts"
  | "openTransfer"
  | "busy"
  | "loading"
  | "transactionType"
  | "setTransactionType"
  | "transactionAccount"
  | "setTransactionAccount"
  | "transactionQuery"
  | "setTransactionQuery"
  | "transactionPage"
  | "setTransactionPage"
  | "accountName"
  | "filteredTransactions"
  | "transactionPageCount"
  | "visibleTransactions"
>;

export default function TransactionsSection({
  accounts,
  openTransfer,
  busy,
  loading,
  transactionType,
  setTransactionType,
  transactionAccount,
  setTransactionAccount,
  transactionQuery,
  setTransactionQuery,
  transactionPage,
  setTransactionPage,
  accountName,
  filteredTransactions,
  transactionPageCount,
  visibleTransactions,
}: Props) {
  return (
    <section className="data-section">
      <div className="section-header">
        <div>
          <h2>최근 거래 내역</h2>
          <span>{filteredTransactions.length}개</span>
        </div>
        <Button variant="primary" disabled={busy || loading || !accounts.some((account) => account.status === "ACTIVE")}
          onClick={() => {
            const account = accounts.find((item) => item.status === "ACTIVE");
            if (account) openTransfer(account.id);
          }}>
          송금하기
        </Button>
      </div>
      <div className="transaction-filters">
        <div className="filter-search">
          <span aria-hidden="true">⌕</span>
          <input
            value={transactionQuery}
            onChange={(e) => {
              setTransactionQuery(e.target.value);
              setTransactionPage(1);
            }}
            placeholder="거래 내용을 검색해 주세요"
          />
        </div>
        <select
          value={transactionAccount}
          onChange={(e) => {
            setTransactionAccount(e.target.value);
            setTransactionPage(1);
          }}
          aria-label="계좌 필터"
        >
          <option>전체</option>
          {accounts.map((account) => (
            <option key={account.accountNumber} value={account.accountNumber}>
              {account.accountNumber} - {account.bank}
            </option>
          ))}
        </select>
        <div className="type-filter" aria-label="거래 유형 필터">
          {["전체", "입금", "출금", "송금"].map((type) => (
            <button
              className={transactionType === type ? "active" : ""}
              key={type}
              onClick={() => {
                setTransactionType(type);
                setTransactionPage(1);
              }}
            >
              {type}
            </button>
          ))}
        </div>
      </div>
      <div className="table-wrap">
        <table className="transactions-table">
          <colgroup>
            <col className="transaction-date-column" />
            <col />
            <col className="transaction-account-column" />
            <col className="transaction-type-column" />
            <col className="transaction-amount-column" />
          </colgroup>
          <thead>
            <tr>
              <th>거래일</th>
              <th>거래 내용</th>
              <th>계좌명</th>
              <th>구분</th>
              <th className="align-right">금액</th>
            </tr>
          </thead>
          <tbody>
            {visibleTransactions.length ? (
              visibleTransactions.map((item) => (
                <tr key={item.id}>
                  <td className="date-cell">{item.date}</td>
                  <td>
                    <b>{item.description}</b>
                  </td>
                  <td>
                    <span className="account-chip">{accountName(item.accountId)}</span>
                  </td>
                  <td>
                    <span className={`transaction-type ${item.type === "입금" ? "deposit" : ""}`}>
                      {item.type}
                    </span>
                  </td>
                  <td className={`transaction-amount ${item.amount > 0 ? "positive" : ""}`}>
                    {item.amount > 0 ? "+" : "-"}
                    {won(Math.abs(item.amount))}
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan={5}>
                  <div className="no-results">표시할 거래 내역이 없습니다. 검색 조건을 확인해 주세요.</div>
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
      <div className="pagination">
        <button
          disabled={transactionPage === 1}
          onClick={() => setTransactionPage((page) => page - 1)}
          aria-label="이전 페이지"
        >
          ‹
        </button>
        {Array.from({ length: transactionPageCount }, (_, index) => index + 1).map((page) => (
          <button
            key={page}
            className={transactionPage === page ? "active" : ""}
            onClick={() => setTransactionPage(page)}
          >
            {page}
          </button>
        ))}
        <button
          disabled={transactionPage === transactionPageCount}
          onClick={() => setTransactionPage((page) => page + 1)}
          aria-label="다음 페이지"
        >
          ›
        </button>
      </div>
    </section>
  );
}
