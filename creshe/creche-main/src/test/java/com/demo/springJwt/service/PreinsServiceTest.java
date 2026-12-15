package com.demo.springJwt.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.model.AcceptationPreinscription;
import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.Parent;
import com.demo.springJwt.model.Preins;
import com.demo.springJwt.model.PreinscriptionRequest;
import com.demo.springJwt.model.Role;
import com.demo.springJwt.model.StatutPreinscription;
import com.demo.springJwt.repository.EnfantRepository;
import com.demo.springJwt.repository.ParentRepository;
import com.demo.springJwt.repository.PreinsRepository;
import com.demo.springJwt.repository.UserRepository;

class PreinsServiceTest {

    PreinsRepository preinsRepo = mock(PreinsRepository.class);
    ParentRepository parentRepo = mock(ParentRepository.class);
    EnfantRepository enfantRepo = mock(EnfantRepository.class);
    UserRepository userRepo = mock(UserRepository.class);
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    PreinsService service;

    @BeforeEach
    void setUp() {
        service = new PreinsService(preinsRepo, parentRepo, enfantRepo, userRepo, encoder);
        when(preinsRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(parentRepo.save(any())).thenAnswer(i -> {
            Parent p = i.getArgument(0);
            p.setIdU(10L);
            return p;
        });
        when(enfantRepo.save(any())).thenAnswer(i -> {
            Enfant e = i.getArgument(0);
            e.setIdEn(20L);
            return e;
        });
    }

    private PreinscriptionRequest demande(String email, String piege) {
        return new PreinscriptionRequest("Adam", "Benali", LocalDate.of(2024, 3, 1), "Garçon", 1L,
                "Lina", "Benali", email, "0550123456", "Alger", null, piege);
    }

    private Preins enAttente(String email) {
        Preins p = new Preins();
        p.setIdU(1L);
        p.setFirstName("Adam");
        p.setLastName("Benali");
        p.setBirth(LocalDate.of(2024, 3, 1));
        p.setFirstNameP("Lina");
        p.setLastNameP("Benali");
        p.setEmail(email);
        p.setStatut(StatutPreinscription.EN_ATTENTE);
        when(preinsRepo.findById(1L)).thenReturn(Optional.of(p));
        return p;
    }

    @Test
    void deposer_enregistreEnAttente() {
        Preins p = service.deposer(demande("Lina@Exemple.dz", null)).orElseThrow();
        assertThat(p.getStatut()).isEqualTo(StatutPreinscription.EN_ATTENTE);
        assertThat(p.getDemandeLe()).isNotNull();
        assertThat(p.getEmail()).isEqualTo("lina@exemple.dz");
        assertThat(p.getTelephone()).isEqualTo("0550123456");
    }

    @Test
    void deposer_champPiegeRempli_nEnregistreRien() {
        assertThat(service.deposer(demande("lina@exemple.dz", "http://spam"))).isEmpty();
        verify(preinsRepo, never()).save(any());
    }

    @Test
    void deposer_champObligatoireManquant_400() {
        assertThatThrownBy(() -> service.deposer(demande(null, null)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");
    }

    @Test
    void accepter_creeParentEtEnfant() {
        Preins p = enAttente("lina@exemple.dz");
        AcceptationPreinscription r = service.accepter(1L);

        assertThat(r.compteExistant()).isFalse();
        assertThat(r.username()).isEqualTo("lina");
        assertThat(r.motDePasseProvisoire()).hasSize(10);
        assertThat(r.enfantId()).isEqualTo(20L);
        assertThat(p.getStatut()).isEqualTo(StatutPreinscription.ACCEPTEE);
        verify(parentRepo).save(org.mockito.ArgumentMatchers.argThat(parent ->
                parent.getRole() == Role.PARENT
                        && !parent.getPassword().equals(r.motDePasseProvisoire())
                        && encoder.matches(r.motDePasseProvisoire(), parent.getPassword())));
    }

    @Test
    void accepter_deuxFois_409() {
        enAttente("lina@exemple.dz").setStatut(StatutPreinscription.ACCEPTEE);
        assertThatThrownBy(() -> service.accepter(1L)).hasMessageContaining("409");
        verify(parentRepo, never()).save(any());
        verify(enfantRepo, never()).save(any());
    }

    @Test
    void accepter_emailParentExistant_rattacheEnfant() {
        enAttente("lina@exemple.dz");
        Parent existant = new Parent();
        existant.setIdU(5L);
        existant.setUsername("maman.lina");
        existant.setFirstName("lina");
        existant.setLastName("BENALI");
        when(parentRepo.findByEmail("lina@exemple.dz")).thenReturn(Optional.of(existant));

        AcceptationPreinscription r = service.accepter(1L);

        assertThat(r.compteExistant()).isTrue();
        assertThat(r.motDePasseProvisoire()).isNull();
        assertThat(r.username()).isEqualTo("maman.lina");
        verify(parentRepo, never()).save(any());
    }

    @Test
    void accepter_emailExistantMaisAutreNom_creeUnNouveauCompte() {
        enAttente("lina@exemple.dz");
        Parent autre = new Parent();
        autre.setIdU(5L);
        autre.setFirstName("Sonia");
        autre.setLastName("Haddad");
        when(parentRepo.findByEmail("lina@exemple.dz")).thenReturn(Optional.of(autre));

        AcceptationPreinscription r = service.accepter(1L);

        assertThat(r.compteExistant()).isFalse();
        assertThat(r.parentId()).isEqualTo(10L);
        verify(parentRepo).save(any());
    }

    @Test
    void accepter_usernamePris_ajouteSuffixe() {
        enAttente("lina@exemple.dz");
        when(userRepo.existsByUsername("lina")).thenReturn(true);
        assertThat(service.accepter(1L).username()).isEqualTo("lina2");
    }

    @Test
    void refuser_passeARefusee() {
        Preins p = enAttente("lina@exemple.dz");
        service.refuser(1L);
        assertThat(p.getStatut()).isEqualTo(StatutPreinscription.REFUSEE);
    }

    @Test
    void refuser_dejaAcceptee_409() {
        enAttente("lina@exemple.dz").setStatut(StatutPreinscription.ACCEPTEE);
        assertThatThrownBy(() -> service.refuser(1L)).hasMessageContaining("409");
    }
}
