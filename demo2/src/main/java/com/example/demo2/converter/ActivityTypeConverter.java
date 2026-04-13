package com.example.demo2.converter;

import com.example.demo2.enums.ActivityType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// autoApply = true giúp Spring tự động dùng bộ chuyển đổi này ở mọi nơi có ActivityType
@Converter(autoApply = true)
public class ActivityTypeConverter implements AttributeConverter<ActivityType, Byte> {

    @Override
    public Byte convertToDatabaseColumn(ActivityType attribute) {
        if (attribute == null) {
            return null;
        }
        return (byte) attribute.getValue();
    }

    @Override
    public ActivityType convertToEntityAttribute(Byte dbData) {
        if (dbData == null) {
            return null;
        }
        for (ActivityType type : ActivityType.values()) {
            if (type.getValue() == dbData) {
                return type;
            }
        }
        throw new IllegalArgumentException("Không tìm thấy ActivityType cho giá trị: " + dbData);
    }
}