import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../api/client";
import type { Product, ReturnItem } from "../api/types";

export default function ProductDetailPage() {
  const { productCode } = useParams<{ productCode: string }>();
  const [product, setProduct] = useState<Product | null>(null);
  const [returns, setReturns] = useState<ReturnItem[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!productCode) return;
    setError(null);
    setProduct(null);
    setReturns(null);
    Promise.all([api.getProduct(productCode), api.listReturnsForProduct(productCode)])
      .then(([productResult, returnsResult]) => {
        setProduct(productResult);
        setReturns(returnsResult);
      })
      .catch(() => setError("Product not found."));
  }, [productCode]);

  if (error) return <p className="error">{error}</p>;
  if (!product || !returns) return <p>Loading…</p>;

  return (
    <section>
      <p><Link to="/">&larr; Back to returns</Link></p>
      <h1>{product.name}</h1>

      <dl>
        <dt>Code</dt><dd>{product.productCode}</dd>
        <dt>SKU</dt><dd>{product.sku}</dd>
        <dt>Category</dt><dd>{product.category}</dd>
        <dt>Brand</dt><dd>{product.brand}</dd>
        <dt>Supplier</dt><dd>{product.supplierCode}</dd>
        <dt>Unit cost</dt><dd>€{product.unitCostEur.toFixed(2)}</dd>
        <dt>Retail price</dt><dd>€{product.retailPriceEur.toFixed(2)}</dd>
      </dl>

      <h2>Returns for this product ({returns.length})</h2>
      {returns.length === 0 ? (
        <p>No returns recorded for this product yet.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Return</th>
              <th>Request date</th>
              <th>Reason</th>
              <th>Status</th>
              <th>Approval</th>
              <th>Requested refund</th>
            </tr>
          </thead>
          <tbody>
            {returns.map((r) => (
              <tr key={r.returnCode}>
                <td><Link to={`/returns/${r.returnCode}`}>{r.returnCode}</Link></td>
                <td>{r.requestDate}</td>
                <td>{r.returnReason}</td>
                <td>{r.returnStatus}</td>
                <td className={`approval-${r.approvalStatus.toLowerCase()}`}>{r.approvalStatus}</td>
                <td>€{r.requestedRefundEur.toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}
