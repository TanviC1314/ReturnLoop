import { Route, Routes } from "react-router-dom";
import NavBar from "./components/NavBar";
import IntakeFormPage from "./pages/IntakeFormPage";
import ProductDetailPage from "./pages/ProductDetailPage";
import ReportingDashboardPage from "./pages/ReportingDashboardPage";
import ReturnDetailPage from "./pages/ReturnDetailPage";
import ReturnsListPage from "./pages/ReturnsListPage";

export default function App() {
  return (
    <>
      <NavBar />
      <main className="page">
        <Routes>
          <Route path="/" element={<ReturnsListPage />} />
          <Route path="/intake" element={<IntakeFormPage />} />
          <Route path="/returns/:returnCode" element={<ReturnDetailPage />} />
          <Route path="/products/:productCode" element={<ProductDetailPage />} />
          <Route path="/reports" element={<ReportingDashboardPage />} />
        </Routes>
      </main>
    </>
  );
}
