package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Organizador;
import daw2a.gestioneventos.exception.OrganizadorDuplicadoException;
import daw2a.gestioneventos.exception.OrganizadorNoEncontradoException;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrganizadorServicio {

    private final OrganizadorRepo organizadorRepo;

    public OrganizadorServicio(OrganizadorRepo organizadorRepo) {
        this.organizadorRepo = organizadorRepo;
    }

    public List<Organizador> listarOrganizadores() {
        return organizadorRepo.findAll();
    }

    public Organizador crearOrganizador(Organizador organizador) {
        if (!organizadorRepo.findByNombreContainingIgnoreCase(organizador.getNombre()).isEmpty()) {
            throw new OrganizadorDuplicadoException(organizador.getNombre());
        }
        return organizadorRepo.save(organizador);
    }

    public Organizador obtenerPorId(Long id) {
        return organizadorRepo.findById(id)
                .orElseThrow(() -> new OrganizadorNoEncontradoException(id));
    }
}
