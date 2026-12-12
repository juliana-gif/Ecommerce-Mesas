package br.unitins.tp1.model.converterjpa;

import br.unitins.tp1.model.Perfil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PerfilConverter implements AttributeConverter<Perfil, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Perfil perfil) {
        if (perfil == null) {
            return null;
        }
        return perfil.getId();
    }

    @Override
    public Perfil convertToEntityAttribute(Integer id) {
        if (id == null) {
            return null;
        }
        return Perfil.fromId(id);
    }
}
