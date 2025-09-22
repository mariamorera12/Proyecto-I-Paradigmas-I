package cr.ac.una.proyectoparadigmas.repository;
import cr.ac.una.proyectoparadigmas.entity.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonaRepository extends JpaRepository<Persona, Long> {

}
