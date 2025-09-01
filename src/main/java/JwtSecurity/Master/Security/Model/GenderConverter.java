package JwtSecurity.Master.Security.Model;


import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class GenderConverter implements AttributeConverter<Students.Gender, String> {

    @Override
    public String convertToDatabaseColumn(Students.Gender gender) {
        return gender == null ? null : gender.name().toLowerCase();
    }

    @Override
    public Students.Gender convertToEntityAttribute(String dbData) {
        return dbData == null ? null : Students.Gender.valueOf(dbData.trim().toLowerCase());
    }
}