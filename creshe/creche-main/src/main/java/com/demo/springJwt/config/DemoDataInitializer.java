package com.demo.springJwt.config;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.demo.springJwt.model.*;
import com.demo.springJwt.repository.*;

/**
 * Remplit une base vide avec une crèche de démonstration (« Les Petits Pas ») quand
 * DEMO_DATA=true : contenus du site, comptes, enfants, pointages, absences, agenda,
 * actualités, préinscriptions et un message. Ne fait rien si les infos existent déjà.
 */
@Component
@Order(2)
public class DemoDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    @Value("${application.demo-data:false}")
    private boolean actif;

    @Value("${application.demo-password:demo1234}")
    private String motDePasse;

    private final InfosCrecheRepository infos;
    private final SectionRepository sections;
    private final ThemeProgrammeRepository programme;
    private final MembreEquipeRepository equipe;
    private final UserRepository users;
    private final EducateurRepository educateurs;
    private final ParentRepository parents;
    private final EnfantRepository enfants;
    private final PointageRepository pointages;
    private final AbsenceRepository absences;
    private final ActiviteRepository activites;
    private final EvenementRepository evenements;
    private final NewsletterRepository newsletters;
    private final PreinsRepository preins;
    private final MessageContactRepository messages;
    private final PasswordEncoder encoder;

    public DemoDataInitializer(InfosCrecheRepository infos, SectionRepository sections,
                               ThemeProgrammeRepository programme, MembreEquipeRepository equipe,
                               UserRepository users, EducateurRepository educateurs, ParentRepository parents,
                               EnfantRepository enfants, PointageRepository pointages, AbsenceRepository absences,
                               ActiviteRepository activites, EvenementRepository evenements,
                               NewsletterRepository newsletters, PreinsRepository preins,
                               MessageContactRepository messages, PasswordEncoder encoder) {
        this.infos = infos;
        this.sections = sections;
        this.programme = programme;
        this.equipe = equipe;
        this.users = users;
        this.educateurs = educateurs;
        this.parents = parents;
        this.enfants = enfants;
        this.pointages = pointages;
        this.absences = absences;
        this.activites = activites;
        this.evenements = evenements;
        this.newsletters = newsletters;
        this.preins = preins;
        this.messages = messages;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!actif || infos.existsById(InfosCreche.ID)) {
            return;
        }
        site();
        comptesEtEnfants();
        agenda();
        demandes();
        log.info("Données de démonstration créées (mot de passe des comptes de démo : application.demo-password)");
    }

    private void site() {
        InfosCreche i = new InfosCreche();
        i.setNom("Les Petits Pas");
        i.setSlogan("Grandir à son rythme, entouré de douceur");
        i.setPresentation("""
                Les Petits Pas accueille 45 enfants de 3 mois à 5 ans dans une grande maison lumineuse \
                avec jardin, au pied de la colline de Fourvière. Chaque enfant a sa référente, qui le connaît, le rassure \
                et raconte sa journée aux parents le soir.

                Nous croyons qu'un tout-petit apprend en jouant, en bougeant et en étant écouté. \
                Ici, on prend le temps : de manger, de dormir, d'essayer, de recommencer.""");
        i.setJourneeType("""
                7 h 30 – Accueil des familles, jeux calmes
                9 h 00 – Rituel du matin : chansons, météo, prénoms
                9 h 30 – Ateliers d'éveil par petits groupes
                10 h 45 – Jardin ou salle de motricité
                11 h 45 – Repas préparé sur place
                12 h 45 – Sieste ou temps calme
                15 h 00 – Goûter
                15 h 30 – Lecture, musique, jeux libres
                16 h 30 – 18 h 00 – Retrouvailles et transmissions aux parents""");
        i.setAdresse("14 rue des Glycines, 69005 Lyon");
        i.setTelephone("04 78 45 67 89");
        i.setEmail("bonjour@lespetitspas.fr");
        i.setHoraires("Du lundi au vendredi, de 7 h 30 à 18 h 00");
        i.setCapacite(45);
        infos.save(i);

        Section bebes = section("Bébés", "3 à 18 mois", 12, 1,
                "Un petit groupe, des repères stables et beaucoup de câlins. Chaque bébé suit son propre rythme de sommeil et de repas.");
        Section moyens = section("Moyens", "18 mois à 3 ans", 15, 2,
                "L'âge du « moi tout seul » : on explore, on grimpe, on découvre les premiers mots et les premières règles de vie en groupe.");
        Section grands = section("Grands", "3 à 5 ans", 18, 3,
                "On prépare l'entrée à l'école en douceur : ateliers de langage, premiers graphismes, projets et sorties.");

        theme("Éveil sensoriel", "Paniers à trésors, tapis de textures, musique douce et jeux de lumière.", bebes, 1);
        theme("Motricité libre", "Les bébés bougent librement au sol, sans être installés dans des positions qu'ils ne maîtrisent pas encore.", bebes, 2);
        theme("Langage et comptines", "Imagiers, comptines signées et lecture quotidienne en petits groupes.", moyens, 3);
        theme("Autonomie au quotidien", "Se laver les mains, mettre ses chaussures, se servir à table : on encourage chaque petit progrès.", moyens, 4);
        theme("Ateliers créatifs", "Peinture, pâte à modeler, collages et jardinage dans nos bacs potagers.", grands, 5);
        theme("Vers l'école", "Graphisme, formes, couleurs, chiffres et jeux de société pour apprendre à attendre son tour.", grands, 6);

        membre("Claire", "Dubois", "Directrice", "Éducatrice de jeunes enfants depuis 15 ans, elle a fondé Les Petits Pas en 2018.", 1);
        membre("Sophie", "Martin", "Éducatrice de jeunes enfants", "Référente de la section des Grands, passionnée de contes et de théâtre d'ombres.", 2);
        membre("Lucas", "Bernard", "Éducateur de jeunes enfants", "Référent des Moyens. Il anime l'atelier musique du jeudi.", 3);
        membre("Émilie", "Laurent", "Auxiliaire de puériculture", "Veille sur les Bébés, leurs siestes et leurs biberons, avec une patience infinie.", 4);
        membre("Julie", "Moreau", "Psychologue", "Présente deux matinées par semaine pour observer, conseiller l'équipe et recevoir les parents.", 5);
        membre("Thomas", "Lefèvre", "Orthophoniste", "Intervient chaque mois pour des ateliers de langage et des repérages précoces.", 6);
    }

    private void comptesEtEnfants() {
        utilisateur(new UserApp(), "directrice", "Claire", "Dubois", Role.ADMIN);
        Educateur sophie = (Educateur) utilisateur(new Educateur(), "edu.sophie", "Sophie", "Martin", Role.EDUCATEUR);
        utilisateur(new Educateur(), "edu.lucas", "Lucas", "Bernard", Role.EDUCATEUR);
        Parent camille = (Parent) utilisateur(new Parent(), "maman.camille", "Camille", "Petit", Role.PARENT);
        camille.setEmail("camille.petit@exemple.fr");
        Parent julien = (Parent) utilisateur(new Parent(), "papa.julien", "Julien", "Roux", Role.PARENT);
        julien.setEmail("julien.roux@exemple.fr");

        Enfant hugo = enfant("Hugo", "Petit", LocalDate.now().minusYears(3).minusMonths(2), "Garçon", camille);
        Enfant chloe = enfant("Chloé", "Petit", LocalDate.now().minusMonths(14), "Fille", camille);
        Enfant louis = enfant("Louis", "Roux", LocalDate.now().minusYears(2), "Garçon", julien);
        Enfant lea = enfant("Léa", "Roux", LocalDate.now().minusYears(4), "Fille", julien);
        enfant("Manon", "Girard", LocalDate.now().minusMonths(20), "Fille", null);
        enfant("Nathan", "Fontaine", LocalDate.now().minusYears(3), "Garçon", null);

        LocalDate today = LocalDate.now();
        pointage(hugo, TypePointage.ARRIVEE, today.atTime(LocalTime.of(7, 52)), sophie);
        pointage(louis, TypePointage.ARRIVEE, today.atTime(LocalTime.of(8, 10)), sophie);
        pointage(lea, TypePointage.ARRIVEE, today.atTime(LocalTime.of(8, 25)), sophie);
        for (int j = 1; j <= 3; j++) {
            LocalDate d = today.minusDays(j);
            pointage(hugo, TypePointage.ARRIVEE, d.atTime(8, 0), sophie);
            pointage(hugo, TypePointage.DEPART, d.atTime(16, 45), sophie);
        }

        Absence a = Absence.builder().enfant(chloe).date(today).raison("Petite fièvre, elle reste avec sa grand-mère")
                .statut(StatutAbsence.SIGNALEE).signalePar("maman.camille").creeLe(LocalDateTime.now()).build();
        absences.save(a);
    }

    private void agenda() {
        LocalDate today = LocalDate.now();
        activite("Peinture aux doigts", "Couleurs primaires et grandes feuilles : on se salit et on adore ça.", today.plusDays(2), "Atelier");
        activite("Éveil musical", "Maracas, tambourins et comptines avec Lucas.", today.plusDays(4), "Musique");
        activite("Parcours de motricité", "Tunnels, coussins et poutres basses pour grimper et ramper.", today.plusDays(6), "Motricité");
        evenement("Fête de fin d'année", "Spectacle des enfants puis goûter partagé avec les familles dans le jardin.", today.plusDays(9));
        evenement("Matinée portes ouvertes", "Venez visiter la crèche et rencontrer l'équipe, avec ou sans rendez-vous.", today.plusDays(16));

        Newsletter n1 = new Newsletter();
        n1.setSubject("Bienvenue aux nouvelles familles");
        n1.setContent("Cinq enfants ont rejoint la crèche ce mois-ci. Bienvenue à eux et à leurs parents !");
        newsletters.save(n1);
        Newsletter n2 = new Newsletter();
        n2.setSubject("Pensez aux vêtements de rechange");
        n2.setContent("Avec les ateliers peinture et jardinage, merci de laisser une tenue complète dans le casier de votre enfant.");
        newsletters.save(n2);
    }

    private void demandes() {
        demande("Jade", "Lambert", LocalDate.now().minusMonths(10), "Sarah", "Lambert", "sarah.lambert@exemple.fr",
                "06 12 34 56 78", "Nous cherchons une place à partir de février, 4 jours par semaine.");
        demande("Arthur", "Mercier", LocalDate.now().minusYears(2).minusMonths(5), "Nicolas", "Mercier", "nicolas.mercier@exemple.fr",
                "06 98 76 54 32", null);

        MessageContact m = new MessageContact();
        m.setNom("Isabelle Garnier");
        m.setEmail("i.garnier@exemple.fr");
        m.setTelephone("07 11 22 33 44");
        m.setMessage("Bonjour, proposez-vous des places à mi-temps pour un bébé de 6 mois ? Merci !");
        m.setRecuLe(LocalDateTime.now().minusHours(3));
        messages.save(m);
    }

    // --- Aides ---

    private Section section(String nom, String age, int capacite, int ordre, String description) {
        Section s = new Section();
        s.setNom(nom);
        s.setTrancheAge(age);
        s.setCapacite(capacite);
        s.setOrdre(ordre);
        s.setDescription(description);
        return sections.save(s);
    }

    private void theme(String titre, String description, Section section, int ordre) {
        ThemeProgramme t = new ThemeProgramme();
        t.setTitre(titre);
        t.setDescription(description);
        t.setSection(section);
        t.setOrdre(ordre);
        programme.save(t);
    }

    private void membre(String prenom, String nom, String role, String bio, int ordre) {
        MembreEquipe m = new MembreEquipe();
        m.setPrenom(prenom);
        m.setNom(nom);
        m.setRole(role);
        m.setBio(bio);
        m.setOrdre(ordre);
        equipe.save(m);
    }

    private UserApp utilisateur(UserApp u, String username, String prenom, String nom, Role role) {
        if (users.existsByUsername(username)) {
            return users.findByUsername(username).orElseThrow();
        }
        u.setUsername(username);
        u.setFirstName(prenom);
        u.setLastName(nom);
        u.setPassword(encoder.encode(motDePasse));
        u.setRole(role);
        if (u instanceof Parent p) {
            p.setEnfant(new ArrayList<>());
        }
        return users.save(u);
    }

    private Enfant enfant(String prenom, String nom, LocalDate naissance, String genre, Parent parent) {
        return enfants.save(Enfant.builder().firstName(prenom).lastName(nom).birth(Date.valueOf(naissance))
                .gender(genre).parent(parent).build());
    }

    private void pointage(Enfant e, TypePointage type, LocalDateTime quand, UserApp par) {
        pointages.save(Pointage.builder().enfant(e).type(type).horodatage(quand).pointePar(par.getUsername()).build());
    }

    private void activite(String nom, String description, LocalDate date, String type) {
        Activite a = new Activite();
        a.setName(nom);
        a.setDescription(description);
        a.setDate(Date.valueOf(date));
        a.setType(type);
        activites.save(a);
    }

    private void evenement(String nom, String description, LocalDate date) {
        Evenement e = new Evenement();
        e.setName(nom);
        e.setDescription(description);
        e.setDate(Date.valueOf(date));
        evenements.save(e);
    }

    private void demande(String prenom, String nom, LocalDate naissance, String prenomP, String nomP, String email,
                         String tel, String message) {
        Preins p = new Preins();
        p.setFirstName(prenom);
        p.setLastName(nom);
        p.setBirth(naissance);
        p.setFirstNameP(prenomP);
        p.setLastNameP(nomP);
        p.setEmail(email);
        p.setTelephone(tel);
        p.setMessage(message);
        p.setSectionId(sections.findAllByOrderByOrdreAscIdAsc().get(0).getId());
        p.setStatut(StatutPreinscription.EN_ATTENTE);
        p.setDemandeLe(LocalDateTime.now().minusDays(2));
        preins.save(p);
    }
}
