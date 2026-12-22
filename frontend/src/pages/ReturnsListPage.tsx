import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api } from "../api/client";
import {
  APPROVAL_STATUSES, DISPOSITION_ROUTES, RETURN_REASONS, SALES_CHANNELS, type ReturnItem,
} from "../api/types";

const RETURN_STATUSES = [
  "Approved", "Closed", "Inspection Complete", "Received", "Recycled", "Refunded",
  "Rejected", "Repair Required", "Requested", "Resale Approved", "Restock Approved",
];

const SORTABLE_COLUMNS: Array<{ label: string; field: string }> = [
  { label: "Return", field: "returnCode" },
  { label: "Reason", field: "returnReason" },
  { label: "Status", field: "returnStatus" },
  { label: "Approval", field: "approvalStatus" },
  { label: "Requested refund", field: "requestedRefundEur" },
  { label: "Request date", field: "requestDate" },
];

export default function ReturnsListPage() {
  // Read once, so a bookmarked or linked URL (e.g. from the reporting
  // dashboard) can pre-filter the list; filter changes don't update the URL.
  const [searchParams] = useSearchParams();
  const [returns, setReturns] = useState<ReturnItem[]>([]);
  const [totalElements, setTotalElements] = useState(0);
  const [page, setPage] = useState(0);
  const [status, setStatus] = useState(() => searchParams.get("status") ?? "");
  const [reason, setReason] = useState(() => searchParams.get("reason") ?? "");
  const [approvedRoute, setApprovedRoute] = useState(() => searchParams.get("approvedRoute") ?? "");
  const [salesChannel, setSalesChannel] = useState(() => searchParams.get("salesChannel") ?? "");
  const [approvalStatus, setApprovalStatus] = useState(() => searchParams.get("approvalStatus") ?? "");
  const [searchInput, setSearchInput] = useState("");
  const [search, setSearch] = useState("");
  const [requestDateFrom, setRequestDateFrom] = useState(() => searchParams.get("requestDateFrom") ?? "");
  const [requestDateTo, setRequestDateTo] = useState(() => searchParams.get("requestDateTo") ?? "");
  const [sortField, setSortField] = useState("requestDate");
  const [sortDirection, setSortDirection] = useState<"asc" | "desc">("desc");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const pageSize = 15;
  const sort = `${sortField},${sortDirection}`;

  function toggleSort(field: string) {
    if (field === sortField) {
      setSortDirection((d) => (d === "asc" ? "desc" : "asc"));
    } else {
      setSortField(field);
      setSortDirection("asc");
    }
    setPage(0);
  }

  function clearFilters() {
    setStatus("");
    setReason("");
    setApprovedRoute("");
    setSalesChannel("");
    setApprovalStatus("");
    setSearchInput("");
    setSearch("");
    setRequestDateFrom("");
    setRequestDateTo("");
    setPage(0);
  }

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
      .listReturns({
        status, reason, approvedRoute, salesChannel, approvalStatus, search,
        requestDateFrom, requestDateTo, sort, page, size: pageSize,
      })
      .then((result) => {
        setReturns(result.content);
        setTotalElements(result.totalElements);
      })
      .catch(() => setError("Could not load returns. Is the backend running?"))
      .finally(() => setLoading(false));
  }, [status, reason, approvedRoute, salesChannel, approvalStatus, search, requestDateFrom, requestDateTo,
    sort, page]);

  const totalPages = Math.max(1, Math.ceil(totalElements / pageSize));
  const exportUrl = api.exportReturnsUrl({
    status, reason, approvedRoute, salesChannel, approvalStatus, search, requestDateFrom, requestDateTo,
  });
  const filtersActive =
    status || reason || approvedRoute || salesChannel || approvalStatus || searchInput
    || requestDateFrom || requestDateTo;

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
          Sales channel
          <select value={salesChannel} onChange={onFilterChange(setSalesChannel)}>
            <option value="">All</option>
            {SALES_CHANNELS.map((value) => (
              <option key={value} value={value}>{value}</option>
            ))}
          </select>
        </label>
        <label>
          Approval status
          <select value={approvalStatus} onChange={onFilterChange(setApprovalStatus)}>
            <option value="">All</option>
            {APPROVAL_STATUSES.map((value) => (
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
        {filtersActive && (
          <button type="button" className="button-link-muted" onClick={clearFilters}>
            Clear filters
          </button>
        )}
      </div>

      {error && <p className="error">{error}</p>}
      {loading && <p>Loading…</p>}

      {!loading && !error && (
        <>
          <table>
            <thead>
              <tr>
                <th>Product</th>
                {SORTABLE_COLUMNS.map(({ label, field }) => (
                  <th key={field} className="sortable" onClick={() => toggleSort(field)}>
                    {label}
                    {sortField === field && (
                      <span className="sort-arrow">{sortDirection === "asc" ? "▲" : "▼"}</span>
                    )}
                  </th>
                ))}
                <th>Days open</th>
              </tr>
            </thead>
            <tbody>
              {returns.map((r) => (
                <tr key={r.returnCode}>
                  <td><Link to={`/products/${r.product.productCode}`}>{r.product.name}</Link></td>
                  <td><Link to={`/returns/${r.returnCode}`}>{r.returnCode}</Link></td>
                  <td>{r.returnReason}</td>
                  <td>{r.returnStatus}</td>
                  <td className={`approval-${r.approvalStatus.toLowerCase()}`}>{r.approvalStatus}</td>
                  <td>€{r.requestedRefundEur.toFixed(2)}</td>
                  <td>{r.requestDate}</td>
                  <td>
                    {r.daysOpen === null ? (
                      "—"
                    ) : (
                      <span className={r.daysOpen > 7 ? "aging-badge aging-badge-warning" : "aging-badge"}>
                        {r.daysOpen}
                      </span>
                    )}
                  </td>
                </tr>
              ))}
              {returns.length === 0 && (
                <tr>
                  <td colSpan={8}>No returns match these filters.</td>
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
