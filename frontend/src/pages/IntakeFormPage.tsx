import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { api, ApiRequestError } from "../api/client";
import {
  CONDITION_GRADES,
  DISPOSITION_ROUTES,
  FUNCTIONAL_TESTS,
  PACKAGING_CONDITIONS,
  RETURN_REASONS,
  SALES_CHANNELS,
  type CreateReturnRequest,
} from "../api/types";

const EMPTY: CreateReturnRequest = {
  productCode: "",
  orderCode: "",
  customerCode: "",
  quantity: 1,
  returnReason: RETURN_REASONS[0],
  salesChannel: SALES_CHANNELS[0],
  requestDate: new Date().toISOString().slice(0, 10),
  requestedRefundEur: 0,
  currency: "EUR",
  conditionGrade: CONDITION_GRADES[0],
  packagingCondition: PACKAGING_CONDITIONS[0],
  functionalTest: FUNCTIONAL_TESTS[0],
  recommendedRoute: DISPOSITION_ROUTES[0],
};

export default function IntakeFormPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState<CreateReturnRequest>(EMPTY);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  function update<K extends keyof CreateReturnRequest>(key: K, value: CreateReturnRequest[K]) {
    setForm((prev) => ({ ...prev, [key]: value }));
  }

  async function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      const created = await api.createReturn(form);
      navigate(`/returns/${created.returnCode}`);
    } catch (err) {
      setError(err instanceof ApiRequestError
        ? [err.apiError.message, ...err.apiError.details].join(" — ")
        : "Could not create the return.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section>
      <h1>Log a new return</h1>
      <form onSubmit={handleSubmit} className="form">
        <label>
          Product code
          <input
            value={form.productCode}
            onChange={(e) => update("productCode", e.target.value)}
            placeholder="e.g. PRD-00001"
            required
          />
        </label>
        <label>
          Order code
          <input value={form.orderCode} onChange={(e) => update("orderCode", e.target.value)} required />
        </label>
        <label>
          Customer code
          <input value={form.customerCode} onChange={(e) => update("customerCode", e.target.value)} required />
        </label>
        <label>
          Quantity
          <input
            type="number"
            min="1"
            value={form.quantity}
            onChange={(e) => update("quantity", Number(e.target.value))}
            required
          />
        </label>
        <label>
          Return reason
          <select value={form.returnReason} onChange={(e) => update("returnReason", e.target.value)}>
            {RETURN_REASONS.map((value) => <option key={value} value={value}>{value}</option>)}
          </select>
        </label>
        <label>
          Sales channel
          <select value={form.salesChannel} onChange={(e) => update("salesChannel", e.target.value)}>
            {SALES_CHANNELS.map((value) => <option key={value} value={value}>{value}</option>)}
          </select>
        </label>
        <label>
          Request date
          <input
            type="date"
            value={form.requestDate}
            onChange={(e) => update("requestDate", e.target.value)}
            required
          />
        </label>
        <label>
          Requested refund (EUR)
          <input
            type="number"
            step="0.01"
            min="0"
            value={form.requestedRefundEur}
            onChange={(e) => update("requestedRefundEur", Number(e.target.value))}
            required
          />
        </label>
        <label>
          Condition grade
          <select value={form.conditionGrade} onChange={(e) => update("conditionGrade", e.target.value)}>
            {CONDITION_GRADES.map((value) => <option key={value} value={value}>{value}</option>)}
          </select>
        </label>
        <label>
          Packaging condition
          <select value={form.packagingCondition} onChange={(e) => update("packagingCondition", e.target.value)}>
            {PACKAGING_CONDITIONS.map((value) => <option key={value} value={value}>{value}</option>)}
          </select>
        </label>
        <label>
          Functional test
          <select value={form.functionalTest} onChange={(e) => update("functionalTest", e.target.value)}>
            {FUNCTIONAL_TESTS.map((value) => <option key={value} value={value}>{value}</option>)}
          </select>
        </label>
        <label>
          Recommended route
          <select value={form.recommendedRoute} onChange={(e) => update("recommendedRoute", e.target.value)}>
            {DISPOSITION_ROUTES.map((value) => <option key={value} value={value}>{value}</option>)}
          </select>
        </label>

        {error && <p className="error">{error}</p>}
        <button type="submit" disabled={submitting}>
          {submitting ? "Saving…" : "Log return"}
        </button>
      </form>
    </section>
  );
}
