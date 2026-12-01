import { won } from "../../utils/format";
import type { BankingController } from "../../hooks/useBanking";
import Button from "../common/Button";
import SectionHeader from "../common/SectionHeader";
import EmptyState from "../common/EmptyState";

type Props = Pick<BankingController, "installments" | "accountName" | "openForm" | "requestDelete">;

export default function InstallmentsSection({
  installments,
  accountName,
  openForm,
  requestDelete,
}: Props) {
  return (
    <section className="data-section">
      <SectionHeader
        title="할부"
        count={installments.length}
        action="할부 등록"
        onClick={() => openForm("installment")}
      />
      {installments.length ? (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>항목명</th>
                <th>연결 계좌</th>
                <th className="align-right">월 납부액</th>
                <th>납부 진행 상태</th>
                <th>매월 납부일</th>
                <th className="manage">관리</th>
              </tr>
            </thead>
            <tbody>
              {installments.map((item) => (
                <tr key={item.id}>
                  <td>
                    <b>{item.name}</b>
                  </td>
                  <td>
                    <span className="account-chip">{accountName(item.accountId)}</span>
                  </td>
                  <td className="amount">{won(item.amount)}</td>
                  <td>
                    <span className={`status ${item.paid >= item.total ? "complete" : ""}`}>
                      {item.paid >= item.total
                        ? "납부 완료"
                        : `${item.paid} / ${item.total}회 납부`}
                    </span>
                  </td>
                  <td>매월 {item.day}일</td>
                  <td className="manage">
                    <Button variant="text" onClick={() => openForm("installment", item.id)}>
                      수정
                    </Button>
                    <Button
                      variant="text"
                      className="delete-text"
                      onClick={() => requestDelete("installment", item.id, item.name)}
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
          label="등록된 할부가 없습니다."
          action="할부 등록하기"
          onClick={() => openForm("installment")}
        />
      )}
    </section>
  );
}
