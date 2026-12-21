import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api, ApiRequestError } from "../api/client";
import { APPROVAL_STATUSES, DISPOSITION_ROUTES, type ReturnItem } from "../api/types";

export default function ReturnDetailPage() {
  const { returnCode } = useParams<{ returnCode: string }>();
  const [item, setItem] = useState<ReturnItem | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [approvedRoute, setApprovedRoute] = useState("");
  const [approvalStatus, setApprovalStatus] = useState("");
  const [recoveryValueEur, setRecoveryValueEur] = useState("");
  const [reviewNotes, setReviewNotes] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);

  function load() {
    if (!returnCode) return;
    setError(null);
    api
      .getReturn(returnCode)
      .then((result) => {
        setItem(result);
        setApprovedRoute(result.approvedRoute ?? result.recommendedRoute);
        setApprovalStatus(result.approvalStatus);
        setRecoveryValueEur(result.recoveryValueEur?.toString() ?? "");
        setReviewNotes(result.reviewNotes ?? "");
      })
      .catch(() => setError("Return not found."));
  }

  useEffect(load, [returnCode]);

  async function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    if (!returnCode) return;
    setSubmitting(true);
    setSubmitError(null);
    try {
      const updated = await api.updateDisposition(returnCode, {
        approvedRoute,
        approvalStatus,
        recoveryValueEur: recoveryValueEur ? Number(recoveryValueEur) : undefined,
        reviewNotes: reviewNotes || undefined,
      });
      setItem(updated);
    } catch (err) {
      setSubmitError(err instanceof ApiRequestError ? err.apiError.message : "Update failed.");
    } finally {
      setSubmitting(false);
    }
  }

  if (error) return <p className="error">{error}</p>;
  if (!item) return <p>Loading…</p>;

  return (
    <section>
      <p><Link to="/">&larr; Back to returns</Link></p>
      <h1>
        {item.returnCode}
        {item.daysOpen !== null && (
          <span className={`aging-badge${item.daysOpen > 7 ? " aging-badge-warning" : ""}`}>
            {item.daysOpen} day{item.daysOpen === 1 ? "" : "s"} open
          </span>
        )}
      </h1>

      <div className="detail-grid">
        <div>
          <h2>Return</h2>
          <dl>
            <dt>Order</dt><dd>{item.orderCode}</dd>
            <dt>Customer</dt><dd>{item.customerCode}</dd>
            <dt>Quantity</dt><dd>{item.quantity}</dd>
            <dt>Reason</dt><dd>{item.returnReason}</dd>
            <dt>Sales channel</dt><dd>{item.salesChannel}</dd>
            <dt>Request date</dt><dd>{item.requestDate}</dd>
            <dt>Received date</dt><dd>{item.receivedDate ?? "—"}</dd>
            <dt>Status</dt><dd>{item.returnStatus}</dd>
            <dt>Requested refund</dt><dd>€{item.requestedRefundEur.toFixed(2)}</dd>
          </dl>
        </div>

        <div>
          <h2>Product</h2>
          <dl>
            <dt>Name</dt><dd><Link to={`/products/${item.product.productCode}`}>{item.product.name}</Link></dd>
            <dt>SKU</dt><dd>{item.product.sku}</dd>
            <dt>Category</dt><dd>{item.product.category}</dd>
            <dt>Brand</dt><dd>{item.product.brand}</dd>
            <dt>Retail price</dt><dd>€{item.product.retailPriceEur.toFixed(2)}</dd>
          </dl>

          <h2>Condition</h2>
          <dl>
            <dt>Condition grade</dt><dd>{item.conditionGrade}</dd>
            <dt>Packaging</dt><dd>{item.packagingCondition}</dd>
            <dt>Functional test</dt><dd>{item.functionalTest}</dd>
            <dt>Recommended route</dt><dd>{item.recommendedRoute}</dd>
          </dl>
        </div>
      </div>

      <h2>Disposition review</h2>
      <form onSubmit={handleSubmit} className="form">
        <label>
          Approved route
          <select value={approvedRoute} onChange={(e) => setApprovedRoute(e.target.value)}>
            {DISPOSITION_ROUTES.map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>
        </label>
        <label>
          Approval status
          <select value={approvalStatus} onChange={(e) => setApprovalStatus(e.target.value)}>
            {APPROVAL_STATUSES.map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>
        </label>
        <label>
          Recovery value (EUR)
          <input
            type="number"
            step="0.01"
            min="0"
            value={recoveryValueEur}
            onChange={(e) => setRecoveryValueEur(e.target.value)}
          />
        </label>
        <label>
          Review notes
          <textarea
            rows={3}
            maxLength={2000}
            value={reviewNotes}
            onChange={(e) => setReviewNotes(e.target.value)}
            placeholder="Optional notes for this review decision"
          />
        </label>
        {submitError && <p className="error">{submitError}</p>}
        <button type="submit" disabled={submitting}>
          {submitting ? "Saving…" : "Save disposition"}
        </button>
      </form>
    </section>
  );
}
