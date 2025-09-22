package cr.ac.una.proyectoparadigmas.config;

import cr.ac.una.proyectoparadigmas.entity.LogEntry;
import cr.ac.una.proyectoparadigmas.repository.LogRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class LoggingFilter extends OncePerRequestFilter {

    private final LogRepository logRepository;

    public LoggingFilter(LogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            String uri = request.getRequestURI();

            // Ignorar Swagger y H2-console para no llenar logs
            if (uri.startsWith("/swagger") || uri.startsWith("/v3/api-docs") || uri.startsWith("/h2-console")) {
                return;
            }

            LogEntry log = new LogEntry();
            log.setTimestamp(LocalDateTime.now());
            log.setEndpoint(uri);
            log.setHttpMethod(request.getMethod());
            log.setStatusCode(response.getStatus());
            log.setResponseTimeMs(duration);
            
            logRepository.save(log);
        }
    }
}
