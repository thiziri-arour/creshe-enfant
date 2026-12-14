import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, accueilPour, useAuth } from "./auth";
import { RouteProtegee } from "./components/RouteProtegee";
import { Connexion } from "./pages/Connexion";
import { EspaceEducateur } from "./pages/EspaceEducateur";
import { EspaceParent } from "./pages/EspaceParent";
import { AbsencesEducateur } from "./pages/AbsencesEducateur";
import { AbsencesParent } from "./pages/AbsencesParent";
import { Activites } from "./pages/Activites";
import { Actualites } from "./pages/Actualites";
import { Preinscriptions } from "./pages/Preinscriptions";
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
          {[
            ["/educateur/absences", <AbsencesEducateur />],
            ["/educateur/activites", <Activites />],
            ["/educateur/actualites", <Actualites />],
          ].map(([chemin, page]) => (
            <Route
              key={chemin as string}
              path={chemin as string}
              element={<RouteProtegee roles={["EDUCATEUR", "ADMIN"]}>{page}</RouteProtegee>}
            />
          ))}
          <Route
            path="/educateur/preinscriptions"
            element={
              <RouteProtegee roles={["ADMIN"]}>
                <Preinscriptions />
              </RouteProtegee>
            }
          />
          {[
            ["/parent/absences", <AbsencesParent />],
            ["/parent/activites", <Activites />],
            ["/parent/actualites", <Actualites />],
          ].map(([chemin, page]) => (
            <Route
              key={chemin as string}
              path={chemin as string}
              element={<RouteProtegee roles={["PARENT"]}>{page}</RouteProtegee>}
            />
          ))}
          <Route path="*" element={<Accueil />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  </StrictMode>,
);
