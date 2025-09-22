package cr.ac.una.proyectoparadigmas.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PersonaType", propOrder = {
        "id",
        "nombre",
        "apellido"
})
public class PersonaType {

    private Long id;
    private String nombre;
    private String apellido;
}
