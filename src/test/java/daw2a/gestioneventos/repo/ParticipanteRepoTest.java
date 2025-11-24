package daw2a.gestioneventos.repo;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Participante;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ParticipanteRepoTest {

    @Autowired
    private EventoRepo eventoRepo;

    @Autowired
    private ParticipanteRepo participanteRepo;

    @Test
    void findByNombreContainingIgnoreCaseShouldReturnResults() {
        Evento evento = Evento.builder()
                .nombre("Test Event")
                .descripcion("Test Description")
                .build();
        eventoRepo.save(evento);

        Participante p1 = Participante.builder().nombre("Alice").usuario("alice01").contrasenia("secret").evento(evento).build();
        Participante p2 = Participante.builder().nombre("Bob002").usuario("bob002").contrasenia("secret").evento(evento).build();
        participanteRepo.save(p1);
        participanteRepo.save(p2);

        List<Participante> found = participanteRepo.findByNombreContainingIgnoreCase("ali");
        assertThat(found).isNotEmpty();
        assertThat(found.get(0).getNombre()).containsIgnoringCase("ali");
    }
}
