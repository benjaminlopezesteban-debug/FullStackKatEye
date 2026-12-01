import { Link } from "react-router-dom";

function AccesoDenegado() {
  return (
    <div className="container my-5">
      <div className="row justify-content-center">
        <div className="col-12 col-md-8 col-lg-6">
          <div className="card panel-acceso-denegado">
            <div className="card-body text-center p-5">
              <p className="display-5 fw-bold mb-2">403</p>
              <h1 className="h3 mb-3">Acceso denegado</h1>
              <p className="text-muted mb-4">
                Tu cuenta no tiene permisos para entrar a esta sección.
              </p>
              <Link to="/" className="btn btn-primary">
                Volver al inicio
              </Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default AccesoDenegado;
