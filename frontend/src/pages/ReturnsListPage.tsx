import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import { DISPOSITION_ROUTES, RETURN_REASONS, type ReturnItem } from "../api/types";

const RETURN_STATUSES = [
  "Approved", "Closed", "Inspection Complete", "Received", "Recycled", "Refunded",
  "Rejected", "Repair Required", "Requested", "Resale Approved", "Restock Approved",
];

export default function ReturnsListPage() {
  const [returns, setReturns] = useState<ReturnItem[]>([]);
  const [totalElements, setTotalElements] = useState(0);
  const [page, setPage] = useState(0);
  const [status, setStatus] = useState("");
  const [reason, setReason] = useState("");
  const [approvedRoute, setApprovedRoute] = useState("");
  const [searchInput, setSearchInput] = useState("");
  const [search, setSearch] = useState("");
  const [requestDateFrom, setRequestDateFrom] = useState("");
  const [requestDateTo, setRequestDateTo] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const pageSize = 15;

  // Debounce the free-text search so it doesn't refetch on every keystroke.
  useEffect(() => {
    const timeout = setTimeout(() => {
      setSearch(searchInput);
      setPage(0);
    }, 300);
    return () => clearTimeout(timeout);
  }, [searchInput]);

  useEffect(() => {
    setLoading(true);
    setError(null);
    api
      .listReturns({ status, reason, approvedRoute, search, requestDateFrom, requestDateTo, page, size: pageSize })
      .then((result) => {
        setReturns(result.content);
        setTotalElements(result.totalElements);
      })
      .catch(() => setError("Could not load returns. Is the backend running?"))
      .finally(() => setLoading(false));
  }, [status, reason, approvedRoute, search, requestDateFrom, requestDateTo, page]);

  const totalPages = Math.max(1, Math.ceil(totalElements / pageSize));
  const exportUrl = api.exportReturnsUrl({ status, reason, approvedRoute, search, requestDateFrom, requestDateTo });

  function onFilterChange(setter: (value: string) => void) {
    return (event: React.ChangeEvent<HTMLSelectElement | HTMLInputElement>) => {
      setter(event.target.value);
      setPage(0);
    };
  }

  return (
    <section>
      <div className="page-header">
        <h1>Returns</h1>
        <a className="button-link" href={exportUrl} download>Export CSV</a>
      </div>

      <div className="filters">
        <label>
          Search
          <input
            type="search"
            placeholder="Return, order or customer code"
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
          />
        </label>
        <label>
          Status
          <select value={status} onChange={onFilterChange(setStatus)}>
            <option value="">All</option>
            {RETURN_STATUSES.map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>
        </label>
        <label>
          Reason
          <select value={reason} onChange={onFilterChange(setReason)}>
            <option value="">All</option>
            {RETURN_REASONS.map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>
        </label>
        <label>
          Approved route
          <select value={approvedRoute} onChange={onFilterChange(setApprovedRoute)}>
            <option value="">All</option>
            {DISPOSITION_ROUTES.map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>
        </label>
        <label>
          Requested from
          <input type="date" value={requestDateFrom} onChange={onFilterChange(setRequestDateFrom)} />
        </label>
        <label>
          Requested to
          <input type="date" value={requestDateTo} onChange={onFilterChange(setRequestDateTo)} />
        </label>
      </div>

      {error && <p className="error">{error}</p>}
      {loading && <p>Loading…</p>}

      {!loading && !error && (
        <>
          <table>
            <thead>
              <tr>
                <th>Return</th>
                <th>Product</th>
                <th>Reason</th>
                <th>Status</th>
                <th>Approval</th>
                <th>Requested refund</th>
                <th>Request date</th>
              </tr>
            </thead>
            <tbody>
              {returns.map((r) => (
                <tr key={r.returnCode}>
                  <td><Link to={`/returns/${r.returnCode}`}>{r.returnCode}</Link></td>
                  <td>{r.product.name}</td>
                  <td>{r.returnReason}</td>
                  <td>{r.returnStatus}</td>
                  <td className={`approval-${r.approvalStatus.toLowerCase()}`}>{r.approvalStatus}</td>
                  <td>€{r.requestedRefundEur.toFixed(2)}</td>
                  <td>{r.requestDate}</td>
                </tr>
              ))}
              {returns.length === 0 && (
                <tr>
                  <td colSpan={7}>No returns match these filters.</td>
                </tr>
              )}
            </tbody>
          </table>

          <div className="pagination">
            <button disabled={page === 0} onClick={() => setPage((p) => p - 1)}>Previous</button>
            <span>Page {page + 1} of {totalPages} ({totalElements} returns)</span>
            <button disabled={page + 1 >= totalPages} onClick={() => setPage((p) => p + 1)}>Next</button>
          </div>
        </>
      )}
    </section>
  );
}
