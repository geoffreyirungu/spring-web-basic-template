package com.audit.utils.uuid;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

import org.hibernate.annotations.IdGeneratorType;


@IdGeneratorType(ULIDGenerator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface GeneratedULID {
    
}
