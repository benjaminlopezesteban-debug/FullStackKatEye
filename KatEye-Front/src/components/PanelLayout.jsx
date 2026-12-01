import { NavLink, Outlet } from "react-router-dom";
import { useSesion } from "../context/SesionContext";
import { obtenerRol, ROL_ADMINISTRADOR, ROL_VENDEDOR } from "../utils/roles";

const APARTADOS = {
  [ROL_ADMINISTRADOR]: [
    { to: "/admin/productos", etiqueta: "Productos", icono: "bi-box-seam" },
    { to: "/admin/pagos", etiqueta: "Pagos", icono: "bi-credit-card" },
    { to: "/admin/usuarios", etiqueta: "Usuarios", icono: "bi-people" },
  ],
  [ROL_VENDEDOR]: [
    { to: "/vendedor/pedidos", etiqueta: "Pedidos", icono: "bi-receipt" },
  ],
};

function PanelLayout() {
  const { usuario } = useSesion();
  const rol = obtenerRol(usuario);
  const apartados = APARTADOS[rol] ?? [];
  const titulo = rol === ROL_ADMINISTRADOR ? "Administración" : "Vendedor";

  return (
    <div className="container-fluid panel-shell">
      <div className="row g-0">
        <aside className="col-12 col-md-3 col-lg-2 panel-sidebar">
          <div className="panel-sidebar-header">
            <span className="panel-sidebar-kicker">Kateyes</span>
            <h1 className="h4 mb-1">{titulo}</h1>
            <p className="small text-muted mb-0">{usuario?.nombre}</p>
          </div>

          <nav aria-label="Secciones del panel">
            <ul className="nav flex-column gap-1">
              {apartados.map((apartado) => (
                <li className="nav-item" key={apartado.to}>
                  <NavLink
                    to={apartado.to}
                    end
                    className={({ isActive }) =>
                      `nav-link panel-nav-link${isActive ? " active" : ""}`
                    }
                  >
                    <i className={`bi ${apartado.icono} me-2`}></i>
                    {apartado.etiqueta}
                  </NavLink>
                </li>
              ))}
            </ul>
          </nav>
        </aside>

        <section className="col-12 col-md-9 col-lg-10 panel-content">
          <Outlet />
        </section>
      </div>
    </div>
  );
}

export default PanelLayout;
