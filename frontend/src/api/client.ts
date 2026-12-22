import type {
  ApiError,
  CreateReturnRequest,
  DispositionRequest,
  Page,
  Product,
  ReportSummary,
  ReturnItem,
  TopReturnedProduct,
} from "./types";

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

export class ApiRequestError extends Error {
  constructor(public readonly apiError: ApiError) {
    super(apiError.message);
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: { "Content-Type": "application/json" },
    ...init,
  });
  if (!response.ok) {
    const apiError = (await response.json()) as ApiError;
    throw new ApiRequestError(apiError);
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}

export interface ReturnsFilter {
  status?: string;
  reason?: string;
  approvedRoute?: string;
  salesChannel?: string;
  approvalStatus?: string;
  search?: string;
  requestDateFrom?: string;
  requestDateTo?: string;
  sort?: string;
  page?: number;
  size?: number;
}

function returnsFilterParams(filter: ReturnsFilter): URLSearchParams {
  const params = new URLSearchParams();
  if (filter.status) params.set("status", filter.status);
  if (filter.reason) params.set("reason", filter.reason);
  if (filter.approvedRoute) params.set("approvedRoute", filter.approvedRoute);
  if (filter.salesChannel) params.set("salesChannel", filter.salesChannel);
  if (filter.approvalStatus) params.set("approvalStatus", filter.approvalStatus);
  if (filter.search) params.set("search", filter.search);
  if (filter.requestDateFrom) params.set("requestDateFrom", filter.requestDateFrom);
  if (filter.requestDateTo) params.set("requestDateTo", filter.requestDateTo);
  if (filter.sort) params.set("sort", filter.sort);
  return params;
}

export const api = {
  listProducts: () => request<Product[]>("/api/products"),

  getProduct: (productCode: string) => request<Product>(`/api/products/${productCode}`),

  listReturnsForProduct: (productCode: string) =>
    request<ReturnItem[]>(`/api/products/${productCode}/returns`),

  listReturns: (filter: ReturnsFilter = {}) => {
    const params = returnsFilterParams(filter);
    params.set("page", String(filter.page ?? 0));
    params.set("size", String(filter.size ?? 20));
    return request<Page<ReturnItem>>(`/api/returns?${params.toString()}`);
  },

  /** Direct download URL for the current filters; not a fetch() call. */
  exportReturnsUrl: (filter: ReturnsFilter = {}) =>
    `${BASE_URL}/api/returns/export?${returnsFilterParams(filter).toString()}`,

  getReturn: (returnCode: string) => request<ReturnItem>(`/api/returns/${returnCode}`),

  createReturn: (body: CreateReturnRequest) =>
    request<ReturnItem>("/api/returns", { method: "POST", body: JSON.stringify(body) }),

  updateDisposition: (returnCode: string, body: DispositionRequest) =>
    request<ReturnItem>(`/api/returns/${returnCode}/disposition`, {
      method: "PATCH",
      body: JSON.stringify(body),
    }),

  reportSummary: () => request<ReportSummary>("/api/reports/summary"),

  topReturnedProducts: (limit = 10) =>
    request<TopReturnedProduct[]>(`/api/reports/top-products?limit=${limit}`),
};
