package cr.ac.una.proyectoparadigmas.aspect;

import cr.ac.una.proyectoparadigmas.entity.LogEntry;
import cr.ac.una.proyectoparadigmas.repository.LogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
public class LoggingAspect {

    private final LogRepository logRepository;
    private final HttpServletRequest request;

    public LoggingAspect(LogRepository logRepository, HttpServletRequest request) {
        this.logRepository = logRepository;
        this.request = request;
    }

    @Around("execution(* cr.ac.una.proyectoparadigmas..controller..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        LocalDateTime now = LocalDateTime.now();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - start;

            LogEntry log = new LogEntry();
            log.setEndpoint(joinPoint.getSignature().toShortString());
            log.setHttpMethod(request.getMethod()); // ← Captura GET, POST, etc.
            log.setStatusCode(200);
            log.setResponseTimeMs(duration);
            log.setTimestamp(now);

            logRepository.save(log);

            return result;
        } catch (Exception ex) {
            long duration = System.currentTimeMillis() - start;

            LogEntry log = new LogEntry();
            log.setEndpoint(joinPoint.getSignature().toShortString());
            log.setHttpMethod(request.getMethod()); // ← También aquí
            log.setStatusCode(500);
            log.setErrorMessage(ex.getMessage());
            log.setResponseTimeMs(duration);
            log.setTimestamp(now);

            logRepository.save(log);

            throw ex;
        }
    }
}
