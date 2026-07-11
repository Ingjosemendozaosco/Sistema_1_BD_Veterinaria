package com.example.demo.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class RegistroDTOTest {

    private final Validator validator;

    RegistroDTOTest() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
	void registroSinTipoAccesoNoDebeGenerarErrorDeValidacion() {
        RegistroDTO dto = new RegistroDTO();
        dto.setNombre("Ana");
        dto.setApePaterno("Perez");
        dto.setApeMaterno("Lopez");
        dto.setDni("12345678");
        dto.setLogeo("ana123");
        dto.setClave("1234");
        dto.setIdtipoAcceso(null);

        Set<ConstraintViolation<RegistroDTO>> violations = validator.validate(dto);

		assertTrue(violations.stream().noneMatch(v -> "idtipoAcceso".equals(v.getPropertyPath().toString())),
				"No deberia requerirse un tipo de acceso en el registro publico");
    }
}
