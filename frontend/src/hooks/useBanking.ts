import type { FormEvent } from "react";
import { useMemo, useEffect, useRef } from "react";
import { useState } from "react";
import type { Screen } from "../types/index";
import type { ModalType } from "../types/index";
import type { Account } from "../types/index";
import type { Subscription } from "../types/index";
import type { Installment } from "../types/index";
import type { ItemType } from "../types/index";
import type { Profile, Transaction } from "../types";
import { request, ApiError, errorMessage } from "../api/client";
import { loadBanking, toProfile, type UserResponse, type ProfileUpdate } from "../api/banking";

export function useBanking() {
  const [screen, setScreen] = useState<Screen>("login");
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [subscriptions, setSubscriptions] = useState<Subscription[]>([]);
  const [installments, setInstallments] = useState<Installment[]>([]);
  const transactions: Transaction[] = [];
  const [profile, setProfile] = useState<Profile>({ name: "", userId: "", email: "" });
  const [initializing, setInitializing] = useState(true);
  const [loading, setLoading] = useState(false);
  const [loadError, setLoadError] = useState("");
  const [busy, setBusy] = useState(false);
  const mutationLock = useRef(false);
  const generation = useRef(0);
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
    if (busy || loading) return;
    setEditId(id);
    setFormError("");
    setModal(type);
  };

  const notify = (message: string) => {
    setToast(message);
    window.setTimeout(() => setToast(""), 3000);
  };

  const clearSession = () => {
    generation.current += 1;
    setAccounts([]); setSubscriptions([]); setInstallments([]);
    setProfile({ name: "", userId: "", email: "" });
    setModal(null); setLoadError(""); setToast(""); setScreen("login");
    setTransactionQuery(""); setTransactionAccount("전체"); setTransactionType("전체"); setTransactionPage(1);
  };

  const refresh = async () => {
    const version = generation.current;
    setLoading(true); setLoadError("");
    try {
      const data = await loadBanking();
      if (version !== generation.current) return;
      setAccounts(data.accounts); setSubscriptions(data.subscriptions); setInstallments(data.installments);
    } catch (error) {
      if (version === generation.current) setLoadError(errorMessage(error));
    } finally { setLoading(false); }
  };

  const authenticated = async (user: UserResponse) => {
    generation.current += 1;
    setProfile(toProfile(user)); setScreen("home");
    await refresh();
  };

  useEffect(() => {
    let active = true;
    const expired = () => clearSession();
    window.addEventListener("session-expired", expired);
    request<UserResponse>("/users/info")
      .then(async (user) => { if (active) await authenticated(user); })
      .catch((error) => {
        if (active && !(error instanceof ApiError && error.status === 401)) setLoadError(errorMessage(error));
      })
      .finally(() => { if (active) setInitializing(false); });
    return () => { active = false; window.removeEventListener("session-expired", expired); };
  }, []);

  const logout = async () => {
    if (mutationLock.current) return;
    mutationLock.current = true; setBusy(true);
    try { await request("/users/logout", "POST"); clearSession(); }
    catch (error) { notify(errorMessage(error)); }
    finally { mutationLock.current = false; setBusy(false); }
  };

  const saveProfile = async (data: ProfileUpdate) => {
    const user = await request<UserResponse>("/users/info", "PATCH", data);
    setProfile(toProfile(user)); notify("회원 정보가 변경되었습니다.");
  };
  const withdraw = async (password: string) => {
    await request("/users/info", "DELETE", { password });
    clearSession();
  };

  const save = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (mutationLock.current) return;
    const data = new FormData(e.currentTarget);
    const text = (key: string) => String(data.get(key) ?? "").trim();
    const num = (key: string) => Number(data.get(key));
    if (!text("name")) return setFormError("이름을 입력해 주세요.");
    let path = "";
    let method = editId === null ? "POST" : "PATCH";
    let body: Record<string, unknown>;
    if (modal === "account") {
      path = "/accounts"; method = "POST";
      body = { accountName: text("name") };
      if (editId === null) {
        if (!text("bank") || !text("accountNumber") || !text("balance") || !Number.isSafeInteger(num("balance")) || num("balance") < 0)
          return setFormError("은행명, 계좌번호, 0 이상의 정수 잔액을 입력해 주세요.");
        body = { ...body, bankName: text("bank"), accountNumber: text("accountNumber"), balance: num("balance") };
      }
    } else if (modal === "subscription" || modal === "installment") {
      if (!num("accountId") || !Number.isInteger(num("day")) || num("day") < 1 || num("day") > 31)
        return setFormError("계좌와 결제일을 선택해 주세요.");
      body = { accountId: num("accountId"), productName: text("name"), billingAnchorDate: num("day") };
      if (modal === "subscription") {
        if (!Number.isSafeInteger(num("amount")) || num("amount") <= 0) return setFormError("결제 금액은 1원 이상의 정수로 입력해 주세요.");
        path = "/subscriptions"; body.amount = num("amount");
      } else {
        if (!Number.isInteger(num("total")) || num("total") < 2 || !text("paid") || !Number.isInteger(num("paid")) || num("paid") < 0 || num("paid") > num("total"))
          return setFormError("할부 개월은 2 이상, 납부 횟수는 0부터 전체 개월 수 사이로 입력해 주세요.");
        // The list API omits totalAmount. Never reconstruct it from truncated monthlyAmount.
        if (editId === null || text("totalAmount")) {
          if (!Number.isSafeInteger(num("totalAmount")) || num("totalAmount") <= 0) return setFormError("할부 총액을 1원 이상의 정수로 입력해 주세요.");
          body.totalAmount = num("totalAmount");
        }
        path = "/installments";
        body.installmentMonths = num("total"); body.paidInstallments = num("paid");
      }
    } else return;
    mutationLock.current = true; setBusy(true); setFormError("");
    try {
      await request(path + (editId === null ? "" : `/${editId}`), method, body);
      setModal(null); notify("저장되었습니다."); await refresh();
    } catch (error) { setFormError(errorMessage(error)); }
    finally { mutationLock.current = false; setBusy(false); }
  };

  const requestDelete = (type: ItemType, id: number, name: string) => {
    if (busy || loading) return;
    setDeleteTarget({ type, id, name });
    setFormError("");
    setModal("delete");
  };

  const confirmDelete = async () => {
    if (!deleteTarget || mutationLock.current) return;
    const paths = { account: "accounts", subscription: "subscriptions", installment: "installments" };
    mutationLock.current = true; setBusy(true); setFormError("");
    try {
      await request(`/${paths[deleteTarget.type]}/${deleteTarget.id}`, "DELETE");
      setModal(null); setDeleteTarget(null); notify("삭제되었습니다."); await refresh();
    } catch (error) { setFormError(errorMessage(error)); }
    finally { mutationLock.current = false; setBusy(false); }
  };


  return {
    initializing, loading, loadError, busy, refresh, authenticated, logout, saveProfile, withdraw,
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
  };
}

export type BankingController = ReturnType<typeof useBanking>;
