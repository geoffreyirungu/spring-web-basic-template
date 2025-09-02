package com.audit.config.security.crypto;


import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

import org.apache.commons.lang3.SerializationUtils;
import org.springframework.stereotype.Component;

import com.audit.config.EncryptionConfig;
import com.google.crypto.tink.Aead;
import com.google.crypto.tink.CleartextKeysetHandle;
import com.google.crypto.tink.JsonKeysetReader;
import com.google.crypto.tink.KeysetHandle;
import com.google.crypto.tink.RegistryConfiguration;
import com.google.crypto.tink.aead.AeadConfig;


@Component
public class AESGCM {
    
    private static final byte[] AAD = "U3K07jax0J".getBytes(StandardCharsets.UTF_8);
    private Aead aead;

    public AESGCM(EncryptionConfig encryptionConfig) throws GeneralSecurityException, IOException{
        AeadConfig.register();

        KeysetHandle keysetHandle = CleartextKeysetHandle
            .read(JsonKeysetReader.withString(new String(Base64.getDecoder().decode(encryptionConfig.getTinkAesGcmKey()),StandardCharsets.UTF_8)));
        aead = keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead.class);
    }

    public String encrypt(Serializable plainObj) throws GeneralSecurityException{
        byte[] objBytes = SerializationUtils.serialize(plainObj);
        byte[] cipherBytes = aead.encrypt(objBytes, AAD);
        return Base64.getEncoder().encodeToString(cipherBytes);
    }

    public Serializable decrypt(String ciphertext) throws GeneralSecurityException{
        byte[] cipherBytes = Base64.getDecoder().decode(ciphertext);
        byte[] objBytes = aead.decrypt(cipherBytes, AAD);
        return SerializationUtils.deserialize(objBytes);
    }

}
