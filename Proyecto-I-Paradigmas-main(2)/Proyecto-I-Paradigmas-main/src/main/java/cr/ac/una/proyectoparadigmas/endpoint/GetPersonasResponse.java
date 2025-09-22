package cr.ac.una.proyectoparadigmas.endpoint;

import cr.ac.una.proyectoparadigmas.dto.PersonaType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class GetPersonasResponse {

    @Schema(description = "Lista de personas")
    private List<PersonaType> personas;

    @Schema(description = "Número total de personas en la lista", example = "5")
    private int total;

    @Schema(description = "Mensaje de la operación", example = "Consulta exitosa")
    private String message;
}
