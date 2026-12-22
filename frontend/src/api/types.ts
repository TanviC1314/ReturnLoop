export interface Product {
  productCode: string;
  sku: string;
  name: string;
  category: string;
  brand: string;
  supplierCode: string;
  unitCostEur: number;
  retailPriceEur: number;
}

export interface ReturnItem {
  returnCode: string;
  orderCode: string;
  customerCode: string;
  product: Product;
  quantity: number;
  returnReason: string;
  salesChannel: string;
  requestDate: string;
  receivedDate: string | null;
  returnStatus: string;
  requestedRefundEur: number;
  currency: string;
  conditionGrade: string;
  packagingCondition: string;
  functionalTest: string;
  recommendedRoute: string;
  approvedRoute: string | null;
  approvalStatus: string;
  recoveryValueEur: number | null;
  reviewNotes: string | null;
  daysOpen: number | null;
  createdAt: string;
  updatedAt: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface ReportSummary {
  totalReturns: number;
  totalUnitsReturned: number;
  totalRequestedRefundEur: number;
  totalRecoveryValueEur: number;
  returnsByReason: Record<string, number>;
  returnsByStatus: Record<string, number>;
  returnsByApprovedRoute: Record<string, number>;
  returnsByApprovalStatus: Record<string, number>;
  returnsBySalesChannel: Record<string, number>;
  pendingOver7Days: number;
}

export interface CreateReturnRequest {
  productCode: string;
  orderCode: string;
  customerCode: string;
  quantity: number;
  returnReason: string;
  salesChannel: string;
  requestDate: string;
  requestedRefundEur: number;
  currency: string;
  conditionGrade: string;
  packagingCondition: string;
  functionalTest: string;
  recommendedRoute: string;
}

export interface DispositionRequest {
  approvedRoute: string;
  approvalStatus: string;
  recoveryValueEur?: number;
  receivedDate?: string;
  reviewNotes?: string;
}

export interface TopReturnedProduct {
  productCode: string;
  productName: string;
  returnCount: number;
  totalRecoveryValueEur: number;
}

export interface ApiError {
  status: number;
  error: string;
  message: string;
  path: string;
  details: string[];
}

export const RETURN_REASONS = [
  "Damaged on Arrival", "Faulty Product", "Incorrect Item", "Late Delivery",
  "Missing Parts", "No Longer Needed", "Not as Described", "Wrong Size",
] as const;

export const SALES_CHANNELS = ["Click & Collect", "In Store", "Marketplace", "Online"] as const;

export const CONDITION_GRADES = [
  "Damaged", "Fair", "Faulty", "Good", "Incomplete", "Like New", "Sealed",
] as const;

export const PACKAGING_CONDITIONS = ["Damaged", "Intact", "Missing", "Opened"] as const;

export const FUNCTIONAL_TESTS = ["Fail", "Not Required", "Pass", "Pending"] as const;

export const DISPOSITION_ROUTES = ["Parts Recovery", "Recycle", "Repair", "Resale", "Restock"] as const;

export const APPROVAL_STATUSES = ["Approved", "Pending", "Rejected"] as const;
