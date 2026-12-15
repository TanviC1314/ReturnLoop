import { NavLink } from "react-router-dom";

const linkClass = ({ isActive }: { isActive: boolean }) =>
  isActive ? "nav-link nav-link-active" : "nav-link";

export default function NavBar() {
  return (
    <nav className="navbar">
      <span className="navbar-brand">ReturnLoop</span>
      <NavLink to="/" end className={linkClass}>
        Returns
      </NavLink>
      <NavLink to="/intake" className={linkClass}>
        New return
      </NavLink>
      <NavLink to="/reports" className={linkClass}>
        Reporting
      </NavLink>
    </nav>
  );
}
