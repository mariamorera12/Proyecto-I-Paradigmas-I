package cr.ac.una.proyectoparadigmas.service;

import cr.ac.una.proyectoparadigmas.entity.LogEntry;
import cr.ac.una.proyectoparadigmas.repository.LogRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class LogService {

    private final LogRepository repository;

    public LogService(LogRepository repository) {
        this.repository = repository;
    }

    // ============================
    // Reporte de Errores
    // ============================

    // Total de errores por código HTTP (404, 500, etc.)
    public Map<Integer, Long> countErrorsByType() {
        return repository.findAll().stream()
                .filter(log -> log.getStatusCode() >= 300)
                .collect(Collectors.groupingBy(LogEntry::getStatusCode, Collectors.counting()));
    }

    // Errores agrupados por mensaje (ej. NullPointerException, IllegalArgumentException)
    public Map<String, Long> countErrorsByMessage() {
        return repository.findAll().stream()
                .filter(log -> log.getErrorMessage() != null)
                .collect(Collectors.groupingBy(LogEntry::getErrorMessage, Collectors.counting()));
    }

    // Los 3 códigos de error más frecuentes
    public List<Map.Entry<Integer, Long>> topFrequentErrors() {
        return countErrorsByType().entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .limit(3)
                .toList();
    }

    // Horas pico de errores
    public Map<Integer, Long> errorPeakHours() {
        return repository.findAll().stream()
                .filter(log -> log.getStatusCode() >= 400)
                .collect(Collectors.groupingBy(log -> log.getTimestamp().getHour(), Collectors.counting()));
    }

    // ============================
    // Reporte de Tiempos de Respuesta
    // ============================

    // Promedio de tiempos de respuesta
    public OptionalDouble averageResponseTime() {
        return repository.findAll().stream()
                .mapToLong(LogEntry::getResponseTimeMs)
                .average();
    }

    // Tiempo mínimo, máximo y mediana
    public Map<String, Double> responseTimeStats() {
        List<Long> tiempos = repository.findAll().stream()
                .map(LogEntry::getResponseTimeMs)
                .sorted()
                .toList();

        if (tiempos.isEmpty()) {
            return Map.of("min", 0.0, "max", 0.0, "mediana", 0.0);
        }

        double min = tiempos.get(0);
        double max = tiempos.get(tiempos.size() - 1);

        double mediana;
        int n = tiempos.size();
        if (n % 2 == 0) {
            mediana = (tiempos.get(n / 2 - 1) + tiempos.get(n / 2)) / 2.0;
        } else {
            mediana = tiempos.get(n / 2);
        }

        return Map.of("min", min, "max", max, "mediana", mediana);
    }


    // Distribución de tiempos de respuesta por endpoint
    public Map<String, Long> responseTimeByEndpoint() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(LogEntry::getEndpoint,
                        Collectors.summingLong(LogEntry::getResponseTimeMs)));
    }

    // ============================
    // Reporte de Uso de Endpoints
    // ============================

    // Conteo de peticiones por endpoint
    public Map<String, Long> countByEndpoint() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(LogEntry::getEndpoint, Collectors.counting()));
    }

    // Conteo por método HTTP y endpoint
    public Map<String, Map<String, Long>> countByHttpMethodAndEndpoint() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(LogEntry::getHttpMethod,
                        Collectors.groupingBy(LogEntry::getEndpoint, Collectors.counting())));
    }

    // Top 3 endpoints más y menos utilizados
    public Map<String, List<Map.Entry<String, Long>>> topEndpoints() {
        Map<String, Long> counts = countByEndpoint();
        List<Map.Entry<String, Long>> sorted = counts.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .toList();

        List<Map.Entry<String, Long>> top3 = sorted.stream().limit(3).toList();
        List<Map.Entry<String, Long>> bottom3 = sorted.stream()
                .skip(Math.max(sorted.size() - 3, 0))
                .toList();

        return Map.of("mas_utilizados", top3, "menos_utilizados", bottom3);
    }

    // ============================
    // Reporte de Alertas y Eventos Críticos
    // ============================

    // Eventos críticos (ejemplo: errores 500)
    public List<LogEntry> criticalEvents() {
        return repository.findAll().stream()
                .filter(log -> log.getStatusCode() == 500)
                .toList();
    }

    // Cantidad de eventos críticos
    public long criticalEventsCount() {
        return criticalEvents().size();
    }

    // ============================
    // Reporte de Estado de la Aplicación
    // ============================

    public Map<String, Object> appStatus() {
        List<LogEntry> logs = repository.findAll();

        long totalRequests = logs.size();
        long totalErrors = logs.stream().filter(l -> l.getStatusCode() >= 400).count();
        double avgResponse = logs.stream().mapToLong(LogEntry::getResponseTimeMs).average().orElse(0.0);

        return Map.of(
                "total_peticiones", totalRequests,
                "total_errores", totalErrors,
                "tiempo_promedio_respuesta", avgResponse
        );
    }
}
