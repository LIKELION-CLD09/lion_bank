import type { Account, Subscription, Installment, Transaction } from "../types";

export const initialAccounts: Account[] = [
  {
    id: 1,
    name: "생활비 통장",
    bank: "국민은행",
    accountNumber: "123-456-789012",
    balance: 3200000,
    status: "ACTIVE",
  },
  { id: 2, name: "급여 통장", bank: "신한은행", accountNumber: "110-485-293741", balance: 1850000, status: "ACTIVE" },
  {
    id: 3,
    name: "비상금 통장",
    bank: "토스뱅크",
    accountNumber: "1000-2456-8891",
    balance: 750000,
    status: "ACTIVE",
  },
];

export const initialSubscriptions: Subscription[] = [
  { id: 1, name: "넷플릭스", accountId: 1, amount: 17000, day: 8 },
  { id: 2, name: "노션 플러스", accountId: 2, amount: 14000, day: 15 },
  { id: 3, name: "클라우드 저장공간", accountId: 1, amount: 11000, day: 22 },
];

export const initialInstallments: Installment[] = [
  { id: 1, name: "노트북", accountId: 2, amount: 185000, total: 12, paid: 3, day: 25 },
  { id: 2, name: "휴대폰", accountId: 1, amount: 72000, total: 24, paid: 8, day: 12 },
  { id: 3, name: "거실 소파", accountId: 1, amount: 125000, total: 6, paid: 2, day: 5 },
];

export const initialTransactions: Transaction[] = [
  {
    id: 1,
    date: "2025. 05. 20.",
    description: "스타벅스 강남점",
    accountId: 1,
    type: "출금",
    amount: -6200,
  },
  {
    id: 2,
    date: "2025. 05. 19.",
    description: "5월 급여",
    accountId: 2,
    type: "입금",
    amount: 2850000,
  },
  {
    id: 3,
    date: "2025. 05. 18.",
    description: "넷플릭스",
    accountId: 1,
    type: "출금",
    amount: -17000,
  },
  {
    id: 4,
    date: "2025. 05. 17.",
    description: "이마트 역삼점",
    accountId: 1,
    type: "출금",
    amount: -84300,
  },
  {
    id: 5,
    date: "2025. 05. 15.",
    description: "비상금 저축",
    accountId: 3,
    type: "송금",
    amount: 200000,
  },
];
