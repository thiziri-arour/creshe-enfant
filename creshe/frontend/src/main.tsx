import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./auth";
import { RouteProtegee } from "./components/RouteProtegee";
import { Connexion } from "./pages/Connexion";
import { EspaceEducateur } from "./pages/EspaceEducateur";
import { EspaceParent } from "./pages/EspaceParent";
import { AbsencesEducateur } from "./pages/AbsencesEducateur";
import { AbsencesParent } from "./pages/AbsencesParent";
import { Activites } from "./pages/Activites";
import { Actualites } from "./pages/Actualites";
import { Preinscriptions } from "./pages/Preinscriptions";
import { GabaritPublic } from "./public/GabaritPublic";
import { Accueil } from "./public/Accueil";
import { Programme } from "./public/Programme";
import { Equipe } from "./public/Equipe";
import { Agenda } from "./public/Agenda";
import { ActualitesPubliques } from "./public/ActualitesPubliques";
import { Preinscription } from "./public/Preinscription";
import { Contact } from "./public/Contact";
import { SitePublic } from "./pages/admin/SitePublic";
import { Messages } from "./pages/admin/Messages";
import "./styles.css";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route element={<GabaritPublic />}>
            <Route index element={<Accueil />} />
            <Route path="/programme" element={<Programme />} />
            <Route path="/equipe" element={<Equipe />} />
            <Route path="/agenda" element={<Agenda />} />
            <Route path="/actualites" element={<ActualitesPubliques />} />
            <Route path="/preinscription" element={<Preinscription />} />
            <Route path="/contact" element={<Contact />} />
          </Route>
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
          {[
            ["/educateur/preinscriptions", <Preinscriptions />],
            ["/educateur/site", <SitePublic />],
            ["/educateur/messages", <Messages />],
          ].map(([chemin, page]) => (
            <Route
              key={chemin as string}
              path={chemin as string}
              element={<RouteProtegee roles={["ADMIN"]}>{page}</RouteProtegee>}
            />
          ))}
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
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  </StrictMode>,
);
