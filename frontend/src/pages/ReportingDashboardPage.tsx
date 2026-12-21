import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import type { ReportSummary, TopReturnedProduct } from "../api/types";

function BarList({ title, data }: { title: string; data: Record<string, number> }) {
  const entries = Object.entries(data).sort(([, a], [, b]) => b - a);
  const max = Math.max(1, ...entries.map(([, count]) => count));
  return (
    <div className="bar-list">
      <h3>{title}</h3>
      {entries.map(([label, count]) => (
        <div className="bar-row" key={label}>
          <span className="bar-label">{label}</span>
          <div className="bar-track">
            <div className="bar-fill" style={{ width: `${(count / max) * 100}%` }} />
          </div>
          <span className="bar-count">{count}</span>
        </div>
      ))}
    </div>
  );
}

export default function ReportingDashboardPage() {
  const [summary, setSummary] = useState<ReportSummary | null>(null);
  const [topProducts, setTopProducts] = useState<TopReturnedProduct[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.reportSummary().then(setSummary).catch(() => setError("Could not load report data."));
    api.topReturnedProducts(10).then(setTopProducts).catch(() => setTopProducts([]));
  }, []);

  if (error) return <p className="error">{error}</p>;
  if (!summary) return <p>Loading…</p>;

  return (
    <section>
      <h1>Reporting</h1>

      <div className="stat-tiles">
        <div className="stat-tile">
          <span className="stat-value">{summary.totalReturns}</span>
          <span className="stat-label">Total returns</span>
        </div>
        <div className="stat-tile">
          <span className="stat-value">€{summary.totalRequestedRefundEur.toFixed(2)}</span>
          <span className="stat-label">Requested refunds</span>
        </div>
        <div className="stat-tile">
          <span className="stat-value">€{summary.totalRecoveryValueEur.toFixed(2)}</span>
          <span className="stat-label">Recovered value</span>
        </div>
        <div className="stat-tile">
          <span className="stat-value">{summary.pendingOver7Days}</span>
          <span className="stat-label">Pending review, 7+ days</span>
        </div>
      </div>

      <div className="bar-lists">
        <BarList title="Returns by reason" data={summary.returnsByReason} />
        <BarList title="Returns by status" data={summary.returnsByStatus} />
        <BarList title="Returns by approved route" data={summary.returnsByApprovedRoute} />
        <BarList title="Returns by approval status" data={summary.returnsByApprovalStatus} />
      </div>

      <h2>Top returned products</h2>
      {topProducts && topProducts.length > 0 && (
        <table>
          <thead>
            <tr>
              <th>Product</th>
              <th>Code</th>
              <th>Returns</th>
              <th>Recovered value</th>
            </tr>
          </thead>
          <tbody>
            {topProducts.map((p) => (
              <tr key={p.productCode}>
                <td><Link to={`/products/${p.productCode}`}>{p.productName}</Link></td>
                <td>{p.productCode}</td>
                <td>{p.returnCount}</td>
                <td>€{p.totalRecoveryValueEur.toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {topProducts?.length === 0 && <p>No returns recorded yet.</p>}
    </section>
  );
}
