import { won } from "../../utils/format";
import type { BankingController } from "../../hooks/useBanking";
import Button from "../common/Button";
import SectionHeader from "../common/SectionHeader";
import EmptyState from "../common/EmptyState";

type Props = Pick<BankingController, "accounts" | "openForm" | "requestDelete" | "openCashTransaction" | "openTransfer" | "busy" | "loading">;

const statusLabels = { ACTIVE: "정상", FREEZED: "동결", DELETED: "해지" };

export default function AccountsSection({ accounts, openForm, requestDelete, openCashTransaction, openTransfer, busy, loading }: Props) {
  return (
    <section className="data-section">
      <SectionHeader
        title="내 계좌"
        count={accounts.length}
        action="계좌 등록"
        onClick={() => openForm("account")}
      />
      {accounts.length ? (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>계좌명</th>
                <th>은행명</th>
                <th>계좌번호</th>
                <th>상태</th>
                <th className="align-right">잔액</th>
                <th>입출금·송금</th>
                <th className="manage">관리</th>
              </tr>
            </thead>
            <tbody>
              {accounts.map((item) => (
                <tr key={item.id}>
                  <td>
                    <b>{item.name}</b>
                  </td>
                  <td>{item.bank}</td>
                  <td className="account-number">{item.accountNumber}</td>
                  <td>{statusLabels[item.status] ?? "상태 확인 필요"}</td>
                  <td className="amount">{won(item.balance)}</td>
                  <td>
                    <Button variant="text" disabled={busy || loading || item.status !== "ACTIVE"}
                      onClick={() => openCashTransaction("deposit", item.id)}>입금</Button>
                    <Button variant="text" disabled={busy || loading || item.status !== "ACTIVE"}
                      onClick={() => openCashTransaction("withdraw", item.id)}>출금</Button>
                    <Button variant="text" disabled={busy || loading || item.status !== "ACTIVE"}
                      onClick={() => openTransfer(item.id)}>송금</Button>
                  </td>
                  <td className="manage">
                    <Button variant="text" onClick={() => openForm("account", item.id)}>
                      수정
                    </Button>
                    <Button
                      variant="text"
                      className="delete-text"
                      onClick={() => requestDelete("account", item.id, item.name)}
                    >
                      삭제
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        <EmptyState
          label="등록된 계좌가 없습니다."
          action="계좌 등록하기"
          onClick={() => openForm("account")}
        />
      )}
    </section>
  );
}
