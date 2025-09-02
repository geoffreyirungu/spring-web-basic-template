package com.audit.config.security.crypto;

import java.io.Serializable;
import java.security.GeneralSecurityException;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;

@Converter
@RequiredArgsConstructor
public class AESGCMConverter implements AttributeConverter<Serializable,String>{

    private final AESGCM aesgcm;

    @Override
    public String convertToDatabaseColumn(Serializable attribute){
        if(attribute == null)
            return null;
        try {
            return aesgcm.encrypt(attribute);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public Serializable convertToEntityAttribute(String column) {
        if(column == null)
            return null;
        try {
            return aesgcm.decrypt(column);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
    
}
