package cr.ac.una.proyectoparadigmas.endpoint;

import cr.ac.una.proyectoparadigmas.dto.PersonaType;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/personas")
public class PersonaEndpoint {

    private final Map<Long, PersonaType> fakeDB = new HashMap<>();
    private long sequence = 1;

    @Operation(summary = "Registrar una nueva persona")
    @PostMapping
    public ResponseEntity<PersonaType> create(@RequestBody PersonaType request) {
        request.setId(sequence++);
        fakeDB.put(request.getId(), request);
        return ResponseEntity.ok(request);
    }

    @Operation(summary = "Obtener todas las personas registradas")
    @GetMapping
    public ResponseEntity<GetPersonasResponse> getAll() {
        List<PersonaType> lista = new ArrayList<>(fakeDB.values());
        GetPersonasResponse response = new GetPersonasResponse();
        response.setPersonas(lista);
        response.setTotal(lista.size());
        response.setMessage("Consulta exitosa");
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Obtener una persona por ID")
    @GetMapping("/{id}")
    public ResponseEntity<PersonaType> getById(@PathVariable Long id) {
        return ResponseEntity.of(Optional.ofNullable(fakeDB.get(id)));
    }
}

