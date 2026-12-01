import {request} from "./client";
import type {Account, Subscription, Installment, Profile} from "../types";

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
