package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Participante;
import daw2a.gestioneventos.exception.EventoNoEncontradoException;
import daw2a.gestioneventos.exception.ParticipanteDuplicadoException;
import daw2a.gestioneventos.exception.ParticipanteNoEncontradoException;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.ParticipanteRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParticipanteServicio {

    private final ParticipanteRepo participanteRepo;
    private final EventoRepo eventoRepo;

    public ParticipanteServicio(ParticipanteRepo participanteRepo, EventoRepo eventoRepo) {
        this.participanteRepo = participanteRepo;
        this.eventoRepo = eventoRepo;
    }

    public List<Participante> listarParticipantes() {
        return participanteRepo.findAll();
    }

    public Participante crearParticipante(Participante participante) {
        if (participante.getUsuario() != null && participanteRepo.findByUsuario(participante.getUsuario()).isPresent()) {
            throw new ParticipanteDuplicadoException(participante.getUsuario());
        }

        if (participante.getEvento() == null || participante.getEvento().getId() == null) {
            throw new IllegalArgumentException("El participante debe estar asociado a un evento con ID.");
        }

        Evento evento = eventoRepo.findById(participante.getEvento().getId())
                .orElseThrow(() -> new EventoNoEncontradoException(participante.getEvento().getId()));

        participante.setEvento(evento);

        return participanteRepo.save(participante);
    }

    public Participante obtenerPorId(Long id) {
        return participanteRepo.findById(id)
                .orElseThrow(() -> new ParticipanteNoEncontradoException(id));
    }
}
