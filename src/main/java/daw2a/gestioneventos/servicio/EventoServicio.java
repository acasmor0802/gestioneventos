package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Organizador;
import daw2a.gestioneventos.dominio.Participante;
import daw2a.gestioneventos.exception.EventoDuplicadoException;
import daw2a.gestioneventos.exception.EventoNoEncontradoException;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EventoServicio {

    private final EventoRepo eventoRepo;
    private final OrganizadorRepo organizadorRepo;

    public EventoServicio(EventoRepo eventoRepo, OrganizadorRepo organizadorRepo) {
        this.eventoRepo = eventoRepo;
        this.organizadorRepo = organizadorRepo;
    }

    public List<Evento> listarEventos() {
        List<Evento> eventos = eventoRepo.findAll();
        if (eventos.isEmpty()) {
            throw new EventoNoEncontradoException();
        }
        return eventos;
    }

    public Evento obtenEventoPorId(Long id) {
        return eventoRepo.findById(id)
                .orElseThrow(() -> new EventoNoEncontradoException(id));
    }

    public Evento obtenEventoPorNombre(String nombre) {
        Evento evento = eventoRepo.findByNombre(nombre);
        if (evento == null) {
            throw new EventoNoEncontradoException(nombre);
        }
        return evento;
    }

    public Evento crearEvento(Evento evento) {
        if (eventoRepo.findByNombre(evento.getNombre()) != null) {
            throw new EventoDuplicadoException(evento.getNombre());
        }
        return eventoRepo.save(evento);
    }

    public Evento actualizarEvento(Long id, Evento eventoConCambios) {
        Evento eventoExistente = eventoRepo.findById(id)
                .orElseThrow(() -> new EventoNoEncontradoException(id));

        // Actualizar campos básicos
        actualizaCamposBasicos(eventoConCambios, eventoExistente);

        // Actualizar organizador
        if (eventoConCambios.getOrganizador() != null && eventoConCambios.getOrganizador().getId() != null) {
            Organizador organizador = organizadorRepo.findById(eventoConCambios.getOrganizador().getId())
                    .orElse(null); // Opcional: manejar excepción si el organizador no se encuentra
            if (organizador != null) {
                eventoExistente.setOrganizador(organizador);
            }
        }

        // Actualizar participantes
        if (eventoConCambios.getParticipantes() != null && !eventoConCambios.getParticipantes().isEmpty()) {
            List<Participante> participantesActuales = eventoExistente.getParticipantes();
            if (participantesActuales == null) {
                participantesActuales = new ArrayList<>();
            } else {
                // Asegurar que la lista sea mutable
                participantesActuales = new ArrayList<>(participantesActuales);
            }

            for (Participante participante : eventoConCambios.getParticipantes()) {
                if (!participantesActuales.contains(participante)) {
                    participantesActuales.add(participante);
                }
            }
            eventoExistente.setParticipantes(participantesActuales);
        }

        return eventoRepo.save(eventoExistente);
    }

    private void actualizaCamposBasicos(Evento evento, Evento eventoActualizado) {
        Optional.ofNullable(evento.getNombre()).ifPresent(eventoActualizado::setNombre);
        Optional.ofNullable(evento.getDescripcion()).ifPresent(eventoActualizado::setDescripcion);
        Optional.ofNullable(evento.getFechaInicio()).ifPresent(eventoActualizado::setFechaInicio);
        Optional.ofNullable(evento.getFechaFin()).ifPresent(eventoActualizado::setFechaFin);
        Optional.ofNullable(evento.getTipo()).ifPresent(eventoActualizado::setTipo);
    }


    public void eliminarEvento(Long id) {
        Evento evento = eventoRepo.findById(id)
                .orElseThrow(() -> new EventoNoEncontradoException(id));
        eventoRepo.delete(evento);
    }
}
