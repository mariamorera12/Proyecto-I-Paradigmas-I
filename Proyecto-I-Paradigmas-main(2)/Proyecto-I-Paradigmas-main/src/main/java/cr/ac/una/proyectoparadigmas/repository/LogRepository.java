package cr.ac.una.proyectoparadigmas.repository;

import cr.ac.una.proyectoparadigmas.entity.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogRepository extends JpaRepository<LogEntry, Long> {
}
