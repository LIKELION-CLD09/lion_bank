import { won } from "../../utils/format";
import type { BankingController } from "../../hooks/useBanking";
import Button from "../common/Button";
import SectionHeader from "../common/SectionHeader";
import EmptyState from "../common/EmptyState";

type Props = Pick<
  BankingController,
  "subscriptions" | "accountName" | "openForm" | "requestDelete"
>;

export default function SubscriptionsSection({
  subscriptions,
  accountName,
  openForm,
  requestDelete,
}: Props) {
  return (
    <section className="data-section">
      <SectionHeader
        title="정기 구독"
        count={subscriptions.length}
        action="구독 등록"
        onClick={() => openForm("subscription")}
      />
      {subscriptions.length ? (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>구독명</th>
                <th>연결 계좌</th>
                <th className="align-right">월 결제 금액</th>
                <th>매월 결제일</th>
                <th className="manage">관리</th>
              </tr>
            </thead>
            <tbody>
              {subscriptions.map((item) => (
                <tr key={item.id}>
                  <td>
                    <b>{item.name}</b>
                  </td>
                  <td>
                    <span className="account-chip">{accountName(item.accountId)}</span>
                  </td>
                  <td className="amount">{won(item.amount)}</td>
                  <td>매월 {item.day}일</td>
                  <td className="manage">
                    <Button variant="text" onClick={() => openForm("subscription", item.id)}>
                      수정
                    </Button>
                    <Button
                      variant="text"
                      className="delete-text"
                      onClick={() => requestDelete("subscription", item.id, item.name)}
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
          label="등록된 정기 구독이 없습니다."
          action="구독 등록하기"
          onClick={() => openForm("subscription")}
        />
      )}
    </section>
  );
}
