import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, accueilPour, useAuth } from "./auth";
import { RouteProtegee } from "./components/RouteProtegee";
import { Connexion } from "./pages/Connexion";
import { EspaceEducateur } from "./pages/EspaceEducateur";
import { EspaceParent } from "./pages/EspaceParent";
import "./styles.css";

function Accueil() {
  const { session } = useAuth();
  return <Navigate to={session ? accueilPour(session.role) : "/connexion"} replace />;
}

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/connexion" element={<Connexion />} />
          <Route
            path="/educateur"
            element={
              <RouteProtegee roles={["EDUCATEUR", "ADMIN"]}>
                <EspaceEducateur />
              </RouteProtegee>
            }
          />
          <Route
            path="/parent"
            element={
              <RouteProtegee roles={["PARENT"]}>
                <EspaceParent />
              </RouteProtegee>
            }
          />
          <Route path="*" element={<Accueil />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  </StrictMode>,
);
