export type Screen = "login" | "signup" | "home" | "mypage";
export type ModalType = "account" | "subscription" | "installment" | "delete" | "transfer" | "deposit" | "withdraw" | null;
export type AccountStatus = "ACTIVE" | "FREEZED" | "DELETED";
export type Account = {
  id: number;
  name: string;
  bank: string;
  accountNumber: string;
  balance: number;
  status: AccountStatus;
};
export type Subscription = {
  id: number;
  name: string;
  accountId: number;
  amount: number;
  day: number;
};
export type Installment = {
  id: number;
  name: string;
  accountId: number;
  amount: number;
  total: number;
  paid: number;
  day: number;
};
export type Transaction = {
  id: number;
  date: string;
  description: string;
  accountId: number;
  type: "입금" | "출금" | "송금";
  amount: number;
};
export type ItemType = "account" | "subscription" | "installment";
export type Profile = { name: string; userId: string; email: string };
