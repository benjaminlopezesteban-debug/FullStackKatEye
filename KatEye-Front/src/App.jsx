import { Navigate, Routes, Route } from "react-router-dom";
import Header from "./components/Header";
import Footer from "./components/Footer";
import PanelCarrito from "./components/PanelCarrito";
import CarritoFlotante from "./components/CarritoFlotante";
import PanelLayout from "./components/PanelLayout";
import RutaProtegida from "./components/RutaProtegida";
import { useCarrito } from "./context/CarritoContext";
import { useSesion } from "./context/SesionContext";
import { ROL_ADMINISTRADOR, ROL_VENDEDOR } from "./utils/roles";

import Inicio from "./views/Inicio";
import Productos from "./views/Productos";
import DetalleProducto from "./views/DetalleProducto";
import Checkout from "./views/Checkout";
import Blogs from "./views/Blogs";
import Blog from "./views/Blog";
import Nosotros from "./views/Nosotros";
import Contacto from "./views/Contacto";
import IniciarSesion from "./views/IniciarSesion";
import Registro from "./views/Registro";
import PedidosVendedor from "./views/vendedor/PedidosVendedor";
import AdminProductos from "./views/admin/AdminProductos";
import AdminPagos from "./views/admin/AdminPagos";
import AdminUsuarios from "./views/admin/AdminUsuarios";

/* Rutas inexistentes. */
function EnConstruccion() {
  return (
    <div className="container my-5">
      <p className="lead">Esta página aún no se ha migrado.</p>
    </div>
  );
}

function App() {
  const { cantidadTotal } = useCarrito();
  const { usuario, cerrarSesion } = useSesion();

  return (
    <>
      {/* Header y Footer quedan fuera de <Routes>: se ven en todas las páginas.
                Es lo que antes lograbas cargándolos con fetch() en cada HTML. */}
      <Header
        cantidadCarrito={cantidadTotal}
        usuario={usuario}
        onCerrarSesion={cerrarSesion}
      />

      <main>
        <Routes>
          <Route path="/" element={<Inicio />} />
          <Route path="/productos" element={<Productos />} />
          <Route path="/productos/:id" element={<DetalleProducto />} />
          <Route path="/checkout" element={<Checkout />} />
          <Route path="/blogs" element={<Blogs />} />
          <Route path="/blogs/:slug" element={<Blog />} />
          <Route path="/nosotros" element={<Nosotros />} />
          <Route path="/contacto" element={<Contacto />} />
          <Route path="/iniciar-sesion" element={<IniciarSesion />} />
          <Route path="/registro" element={<Registro />} />

          <Route element={<RutaProtegida roles={[ROL_ADMINISTRADOR]} />}>
            <Route path="/admin" element={<PanelLayout />}>
              <Route index element={<Navigate to="productos" replace />} />
              <Route path="productos" element={<AdminProductos />} />
              <Route path="pagos" element={<AdminPagos />} />
              <Route path="usuarios" element={<AdminUsuarios />} />
            </Route>
          </Route>

          <Route element={<RutaProtegida roles={[ROL_VENDEDOR]} />}>
            <Route path="/vendedor" element={<PanelLayout />}>
              <Route index element={<Navigate to="pedidos" replace />} />
              <Route path="pedidos" element={<PedidosVendedor />} />
            </Route>
          </Route>

          <Route path="*" element={<EnConstruccion />} />
        </Routes>
      </main>

      <Footer />

      {/* Una sola vez para toda la app (antes se copiaban en cada HTML) */}
      <PanelCarrito />
      <CarritoFlotante />
    </>
  );
}

export default App;
