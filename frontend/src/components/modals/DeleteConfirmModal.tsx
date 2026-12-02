import type { BankingController } from "../../hooks/useBanking";
import Button from "../common/Button";
import Modal from "../common/Modal";

type Props = Pick<BankingController, "setModal" | "deleteTarget" | "formError" | "confirmDelete" | "busy">;

export default function DeleteConfirmModal({
  setModal,
  deleteTarget,
  formError,
  confirmDelete,
  busy,
}: Props) {
  return (
    <Modal
      title="삭제 확인"
      onClose={() => { if (!busy) setModal(null); }}
      footer={
        <>
          <Button disabled={busy} variant="secondary" onClick={() => setModal(null)}>
            취소
          </Button>
          <Button disabled={busy} variant="danger" onClick={confirmDelete}>
            삭제
          </Button>
        </>
      }
    >
      <div className="delete-confirm">
        <span className="warning-icon">!</span>
        <h3>이 항목을 삭제하시겠습니까?</h3>
        <p>
          <b>‘{deleteTarget?.name}’</b> 항목이 목록에서 삭제됩니다.
          <br />
          삭제한 정보는 다시 복구할 수 없습니다.
        </p>
        {formError && <div className="alert alert-error">{formError}</div>}
      </div>
    </Modal>
  );
}
