type ApiResponse<T> = { success: boolean; data: T; message?: string; errorCode?: string };

export class ApiError extends Error {
    constructor(message: string, public status: number) {
        super(message);
    }
}

export async function request<T>(path: string, method = "GET", body?: unknown): Promise<T> {
    let response: Response;
    try {
        response = await fetch(`/api${path}`, {
            method,
            credentials: "include",
            headers: body === undefined ? undefined : {"Content-Type": "application/json"},
            body: body === undefined ? undefined : JSON.stringify(body),
        });
    } catch {
        throw new ApiError("서버에 연결할 수 없습니다. 서버 실행 상태를 확인해 주세요.", 0);
    }
    if (response.status === 401 && path !== "/users/login") {
        window.dispatchEvent(new Event("session-expired"));
    }
    if (response.status === 204 && response.ok) return undefined as T;
    const result: ApiResponse<T> | null = await response.json().catch(() => null);
    if (!response.ok || !result || result.success !== true) {
        throw new ApiError(
            result?.message || (response.status === 401 ? "다시 로그인해 주세요." : `요청을 처리하지 못했습니다. (${response.status})`),
            response.status,
        );
    }
    return result.data;
}

export const errorMessage = (error: unknown) =>
    error instanceof Error ? error.message : "요청을 처리하지 못했습니다.";
