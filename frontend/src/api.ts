const BASE = 'http://localhost:9999/api'

async function request<T = unknown>(path: string, options: RequestInit = {}): Promise<T> {
    const res = await fetch(BASE + path, {
        headers: { 'Content-Type': 'application/json' },
        ...options,
    })
    const text = await res.text()
    let data: unknown = null
    try {
        data = text ? JSON.parse(text) : null
    } catch {
        data = text
    }
    if (!res.ok) {
        const raw = (data as { error?: string } | null)?.error ?? `Erreur ${res.status}`
        throw new Error(
            String(raw).replace(/^An exception was thrown by the remote message handling component:\s*/, ''),
        )
    }
    return data as T
}

export type BeneficiaryType = 'PHYSICAL' | 'LEGAL'

export interface Beneficiary {
    id: string
    lastName: string
    firstName: string
    rib: string
    type: BeneficiaryType
}

export type BeneficiaryInput = Omit<Beneficiary, 'id'>

export type TransferType = 'NORMAL' | 'INSTANT'
export type TransferState = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED'

export interface Transfer {
    id: string
    beneficiaryId: string
    sourceRib: string
    amount: number
    description: string
    date: string
    type: TransferType
    state: TransferState
}

export interface TransferInput {
    beneficiaryId: string
    sourceRib: string
    amount: number
    description: string
    type: TransferType
}

export const beneficiaries = {
    list: (filter = '') =>
        request<Beneficiary[]>(
            '/beneficiaries/queries/all' + (filter ? `?filter=${encodeURIComponent(filter)}` : ''),
        ),
    get: (id: string) => request<Beneficiary>(`/beneficiaries/queries/${id}`),
    create: (b: BeneficiaryInput) =>
        request<string>('/beneficiaries/commands/create', { method: 'POST', body: JSON.stringify(b) }),
    update: (id: string, b: BeneficiaryInput) =>
        request<string>(`/beneficiaries/commands/update/${id}`, {
            method: 'PUT',
            body: JSON.stringify(b),
        }),
}

export const transfers = {
    list: (params: { state?: string; beneficiaryId?: string } = {}) => {
        const p = new URLSearchParams()
        if (params.state) p.set('state', params.state)
        if (params.beneficiaryId) p.set('beneficiaryId', params.beneficiaryId)
        const q = p.toString()
        return request<Transfer[]>('/transfers/queries/all' + (q ? `?${q}` : ''))
    },
    get: (id: string) => request<Transfer>(`/transfers/queries/${id}`),
    create: (t: TransferInput) =>
        request<string>('/transfers/commands/create', { method: 'POST', body: JSON.stringify(t) }),
    changeState: (id: string, state: TransferState) =>
        request<string>(`/transfers/commands/change-state/${id}?state=${state}`, { method: 'PUT' }),
}