package cr.ac.una.proyectoparadigmas.controller;

import cr.ac.una.proyectoparadigmas.entity.LogEntry;
import cr.ac.una.proyectoparadigmas.service.LogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final LogService service;

    public LogController(LogService service) {
        this.service = service;
    }

    // ============================
    // Reporte de Errores
    // ============================

    @GetMapping("/errores")
    public Map<Integer, Long> getErrores() {
        return service.countErrorsByType();
    }

    @GetMapping("/errores/frecuentes")
    public List<Map.Entry<Integer, Long>> getErroresFrecuentes() {
        return service.topFrequentErrors();
    }

    @GetMapping("/errores/horas-pico")
    public Map<Integer, Long> getHorasPicoErrores() {
        return service.errorPeakHours();
    }

    // ============================
    // Reporte de Tiempos de Respuesta
    // ============================

    @GetMapping("/tiempos/promedio")
    public double getTiempoPromedio() {
        return service.averageResponseTime().orElse(0.0);
    }

    @GetMapping("/tiempos/estadisticas")
    public Map<String, Double> getStatsTiempos() {
        return service.responseTimeStats();
    }

    @GetMapping("/tiempos/endpoints")
    public Map<String, Long> getTiemposPorEndpoint() {
        return service.responseTimeByEndpoint();
    }

    // ============================
    // Reporte de Uso de Endpoints
    // ============================

    @GetMapping("/endpoints/uso")
    public Map<String, Long> getUsoEndpoints() {
        return service.countByEndpoint();
    }

    @GetMapping("/endpoints/metodos")
    public Map<String, Map<String, Long>> getUsoPorMetodo() {
        return service.countByHttpMethodAndEndpoint();
    }

    @GetMapping("/endpoints/top")
    public Map<String, List<Map.Entry<String, Long>>> getTopEndpoints() {
        return service.topEndpoints();
    }

    // ============================
    // Reporte de Alertas y Eventos Críticos
    // ============================

    @GetMapping("/alertas/criticos")
    public List<LogEntry> getEventosCriticos() {
        return service.criticalEvents();
    }

    @GetMapping("/alertas/criticos/cantidad")
    public long getCantidadEventosCriticos() {
        return service.criticalEventsCount();
    }

    // ============================
    // Reporte de Estado de la Aplicación
    // ============================

    @GetMapping("/estado")
    public Map<String, Object> getEstadoAplicacion() {
        return service.appStatus();
    }

    @GetMapping("/test/error")
    public String forceError() {
        throw new RuntimeException("Error provocado para pruebas");
    }

}
