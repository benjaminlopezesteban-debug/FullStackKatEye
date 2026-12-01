import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useSesion } from "../context/SesionContext";
import { normalizarRol } from "../utils/roles";
import AccesoDenegado from "../views/AccesoDenegado";

function RutaProtegida({ roles = [], children }) {
  const { usuario, cargando } = useSesion();
  const ubicacion = useLocation();

  if (cargando) {
    return (
      <div className="container my-5" role="status">
        <p className="lead mb-0">Cargando sesión...</p>
      </div>
    );
  }

  if (!usuario) {
    return (
      <Navigate
        to="/iniciar-sesion"
        replace
        state={{ desde: `${ubicacion.pathname}${ubicacion.search}` }}
      />
    );
  }

  const rol = normalizarRol(usuario.rol);
  if (roles.length > 0 && !roles.includes(rol)) {
    return <AccesoDenegado />;
  }

  return children ?? <Outlet />;
}

export default RutaProtegida;
