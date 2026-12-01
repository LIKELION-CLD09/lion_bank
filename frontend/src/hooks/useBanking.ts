import type { FormEvent } from "react";
import { useMemo } from "react";
import { useState } from "react";
import type { Screen } from "../types/index";
import type { ModalType } from "../types/index";
import type { Account } from "../types/index";
import type { Subscription } from "../types/index";
import type { Installment } from "../types/index";
import type { ItemType } from "../types/index";
import { initialAccounts } from "../data/mockData";
import { initialSubscriptions } from "../data/mockData";
import { initialInstallments } from "../data/mockData";
import { initialTransactions } from "../data/mockData";
import { won } from "../utils/format";

export function useBanking() {
  const [screen, setScreen] = useState<Screen>("login");
  const [accounts, setAccounts] = useState(initialAccounts);
  const [subscriptions, setSubscriptions] = useState(initialSubscriptions);
  const [installments, setInstallments] = useState(initialInstallments);
  const [transactions, setTransactions] = useState(initialTransactions);
  const [profile, setProfile] = useState({
    name: "김민지",
    userId: "demo",
    email: "minji@example.com",
  });
  const [modal, setModal] = useState<ModalType>(null);
  const [editId, setEditId] = useState<number | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<{
    type: ItemType;
    id: number;
    name: string;
  } | null>(null);
  const [formError, setFormError] = useState("");
  const [toast, setToast] = useState("");
  const [transactionType, setTransactionType] = useState("전체");
  const [transactionAccount, setTransactionAccount] = useState("전체");
  const [transactionQuery, setTransactionQuery] = useState("");
  const [transactionPage, setTransactionPage] = useState(1);

  const accountBalance = accounts.reduce((sum, item) => sum + item.balance, 0);
  const planned =
    subscriptions.reduce((sum, item) => sum + item.amount, 0) +
    installments
      .filter((item) => item.paid < item.total)
      .reduce((sum, item) => sum + item.amount, 0);
  const accountName = (id: number) =>
    accounts.find((item) => item.id === id)?.name ?? "삭제된 계좌";
  const filteredTransactions = transactions.filter(
    (item) =>
      (transactionType === "전체" || item.type === transactionType) &&
      (transactionAccount === "전체" ||
        accounts.find((account) => account.id === item.accountId)?.accountNumber ===
          transactionAccount) &&
      (!transactionQuery || item.description.includes(transactionQuery.trim())),
  );
  const transactionPageSize = 5;
  const transactionPageCount = Math.max(
    1,
    Math.ceil(filteredTransactions.length / transactionPageSize),
  );
  const visibleTransactions = filteredTransactions.slice(
    (transactionPage - 1) * transactionPageSize,
    transactionPage * transactionPageSize,
  );

  const editing = useMemo(() => {
    if (editId === null) return null;
    if (modal === "account") return accounts.find((item) => item.id === editId);
    if (modal === "subscription") return subscriptions.find((item) => item.id === editId);
    if (modal === "installment") return installments.find((item) => item.id === editId);
    return null;
  }, [editId, modal, accounts, subscriptions, installments]);

  const openForm = (type: ItemType, id: number | null = null) => {
    setEditId(id);
    setFormError("");
    setModal(type);
  };

  const notify = (message: string) => {
    setToast(message);
    window.setTimeout(() => setToast(""), 3000);
  };

  const save = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const data = new FormData(e.currentTarget);
    const text = (key: string) => String(data.get(key) ?? "").trim();
    const num = (key: string) => Number(data.get(key));
    if (!text("name")) return setFormError("필수 항목을 입력해 주세요.");
    const id = editId ?? Date.now();
    if (modal === "account") {
      if (!text("bank") || !text("accountNumber") || num("balance") < 0)
        return setFormError("은행명, 계좌번호와 0원 이상의 잔액을 입력해 주세요.");
      const next: Account = {
        id,
        name: text("name"),
        bank: text("bank"),
        accountNumber: text("accountNumber"),
        balance: num("balance"),
      };
      setAccounts((items) =>
        editId ? items.map((item) => (item.id === editId ? next : item)) : [...items, next],
      );
    }
    if (modal === "subscription") {
      if (!num("accountId") || num("amount") <= 0 || !num("day"))
        return setFormError("계좌와 올바른 금액, 결제일을 선택해 주세요.");
      const next: Subscription = {
        id,
        name: text("name"),
        accountId: num("accountId"),
        amount: num("amount"),
        day: num("day"),
      };
      setSubscriptions((items) =>
        editId ? items.map((item) => (item.id === editId ? next : item)) : [...items, next],
      );
    }
    if (modal === "installment") {
      if (
        !num("accountId") ||
        num("amount") <= 0 ||
        num("total") <= 0 ||
        num("paid") < 0 ||
        num("paid") > num("total") ||
        !num("day")
      )
        return setFormError(
          "납부 정보를 올바르게 입력해 주세요. 완료 회차는 전체 회차보다 클 수 없습니다.",
        );
      const next: Installment = {
        id,
        name: text("name"),
        accountId: num("accountId"),
        amount: num("amount"),
        total: num("total"),
        paid: num("paid"),
        day: num("day"),
      };
      setInstallments((items) =>
        editId ? items.map((item) => (item.id === editId ? next : item)) : [...items, next],
      );
    }
    setModal(null);
    notify(editId ? "변경 내용이 저장되었습니다." : "새 항목이 등록되었습니다.");
  };

  const requestDelete = (type: ItemType, id: number, name: string) => {
    setDeleteTarget({ type, id, name });
    setFormError("");
    setModal("delete");
  };

  const confirmDelete = () => {
    if (!deleteTarget) return;
    if (
      deleteTarget.type === "account" &&
      (subscriptions.some((item) => item.accountId === deleteTarget.id) ||
        installments.some((item) => item.accountId === deleteTarget.id))
    ) {
      setFormError("연결된 정기 구독 또는 할부를 변경하거나 삭제한 후 계좌를 삭제해 주세요.");
      return;
    }
    if (deleteTarget.type === "account")
      setAccounts((items) => items.filter((item) => item.id !== deleteTarget.id));
    if (deleteTarget.type === "subscription")
      setSubscriptions((items) => items.filter((item) => item.id !== deleteTarget.id));
    if (deleteTarget.type === "installment")
      setInstallments((items) => items.filter((item) => item.id !== deleteTarget.id));
    setModal(null);
    notify("항목이 삭제되었습니다.");
  };

  const transfer = (accountId: number, amount: number, recipient: string) => {
    const account = accounts.find((item) => item.id === accountId);
    if (!account || amount > account.balance) return false;
    setAccounts((items) =>
      items.map((item) =>
        item.id === accountId ? { ...item, balance: item.balance - amount } : item,
      ),
    );
    setTransactions((items) => [
      {
        id: Date.now(),
        date: "2025. 05. 20.",
        description: `${recipient}에게 송금`,
        accountId,
        type: "송금",
        amount: -amount,
      },
      ...items,
    ]);
    notify(`${recipient}님에게 ${won(amount)}을 송금했습니다.`);
    return true;
  };

  return {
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
  };
}

export type BankingController = ReturnType<typeof useBanking>;
