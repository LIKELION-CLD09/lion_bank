import {request} from "./client";
import type {Account, Subscription, Installment, Profile, Transaction} from "../types";

type TransactionResponse = {
    id: number; accountId: number; amount: number; memo: string | null; createdAt: string;
    transactionType: "DEPOSIT" | "WITHDRAWAL" | "TRANSFER_IN" | "TRANSFER_OUT" | "PAYMENT" | "INSTALLMENT_PAYMENT";
};

export async function loadTransactions(): Promise<Transaction[]> {
    const result: Transaction[] = [];
    // 전체 페이지를 조회한 뒤 검색·유형 필터와 화면 페이지 분할을 적용한다.
    for (let page = 0; ; page++) {
        const response = await request<{ content: TransactionResponse[]; totalPages: number }>(
            `/account_transactions?page=${page}&size=100&sort=createdAt,desc&sort=id,desc`);
        result.push(...response.content.map((item): Transaction => {
            const incoming = item.transactionType === "DEPOSIT" || item.transactionType === "TRANSFER_IN";
            const type = item.transactionType.startsWith("TRANSFER") ? "송금" : incoming ? "입금" : "출금";
            return {
                id: item.id, accountId: item.accountId,
                date: item.createdAt.replace("T", " ").slice(0, 19),
                description: item.memo || (item.transactionType === "INSTALLMENT_PAYMENT" ? "할부 결제" : item.transactionType === "PAYMENT" ? "결제" : type),
                type, amount: incoming ? item.amount : -item.amount,
            };
        }));
        if (page + 1 >= response.totalPages) return result;
    }
}

export type UserResponse = { id: number; loginId: string; name: string; email: string };
export type ProfileUpdate = {
    name: string; email: string; currentPassword: string;
    newPassword?: string; newPasswordConfirm?: string;
};
type AccountResponse = { id: number; accountName: string; bankName: string; accountNumber: string; balance: number; status: Account["status"] };
type SubscriptionResponse = {
    id: number;
    accountId: number;
    productName: string;
    amount: number;
    billingAnchorDate: number
};
type InstallmentResponse = {
    id: number; accountId: number; productName: string; monthlyAmount: number;
    installmentMonths: number; paidInstallments: number; billingAnchorDate: number;
};
export const toProfile = (user: UserResponse): Profile => ({name: user.name, userId: user.loginId, email: user.email});

export async function loadBanking() {
    const [accounts, subscriptions, installments] = await Promise.all([
        request<AccountResponse[]>("/accounts"),
        request<SubscriptionResponse[]>("/subscriptions"),
        request<InstallmentResponse[]>("/installments"),
    ]);
    return {
        accounts: accounts.map((a): Account => ({
            id: a.id,
            name: a.accountName,
            bank: a.bankName,
            accountNumber: a.accountNumber,
            balance: a.balance,
            status: a.status
        })),
        subscriptions: subscriptions.map((s): Subscription => ({
            id: s.id,
            name: s.productName,
            accountId: s.accountId,
            amount: s.amount,
            day: s.billingAnchorDate
        })),
        installments: installments.map((i): Installment => ({
            id: i.id,
            name: i.productName,
            accountId: i.accountId,
            amount: i.monthlyAmount,
            total: i.installmentMonths,
            paid: i.paidInstallments,
            day: i.billingAnchorDate
        })),
    };
}
