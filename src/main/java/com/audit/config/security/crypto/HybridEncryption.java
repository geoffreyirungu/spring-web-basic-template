package com.audit.config.security.crypto;

import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import com.audit.model.dto.response.EncryptedApiResponse;
import com.audit.utils.api.APIPayload;
import com.audit.utils.api.APIResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class HybridEncryption {

    private HybridEncryption(){}

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final short IV_LENGTH = 12;  // 12 bytes
    private static final short TAG_LENGTH = 128;  // 128 bits
    private static final String AES_ALGORITHM = "AES";
    private static final String AES_GCM_ALGORITHM = "AES/GCM/NoPadding";
    private static final String RSA_ECB_ALGORITHM = "RSA/ECB/OAEPWITHSHA-256ANDMGF1PADDING";
    
    public static EncryptedApiResponse encrypt(APIPayload response, RSAPublicKey publicKey) throws JsonProcessingException, NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException{
        String responseJsonString = mapper.writeValueAsString(response);

        // Generate a random 256-bit AES key
        KeyGenerator keyGenerator = KeyGenerator.getInstance(AES_ALGORITHM);
        keyGenerator.init(256);
        SecretKey aesSecretKey = keyGenerator.generateKey();

        // Generate random IV
        byte[] ivBytes = new byte[IV_LENGTH];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(ivBytes);

        // AES encryption for data
        Cipher aesEncryptionCipher = Cipher.getInstance(AES_GCM_ALGORITHM);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH, ivBytes);
        aesEncryptionCipher.init(Cipher.ENCRYPT_MODE, aesSecretKey, gcmSpec);
        byte[] cipherTextBytes = aesEncryptionCipher.doFinal(responseJsonString.getBytes(StandardCharsets.UTF_8));

         // Init RSA key and cipher
        Cipher rsaEncryptionCipher = Cipher.getInstance(RSA_ECB_ALGORITHM);
        rsaEncryptionCipher.init(Cipher.ENCRYPT_MODE, publicKey);
        // Cipher AES key with RSA
        byte[] encryptedKeyBytes = rsaEncryptionCipher.doFinal(aesSecretKey.getEncoded());

        return toEncryptedResponse(ivBytes, cipherTextBytes, encryptedKeyBytes);
    }

    public static <T> APIResponse<T> decrypt(EncryptedApiResponse encryptedApiResponse, RSAPrivateKey privateKey) throws IllegalBlockSizeException, BadPaddingException, InvalidKeyException, NoSuchAlgorithmException, NoSuchPaddingException, InvalidAlgorithmParameterException, JsonProcessingException, ClassNotFoundException{
        byte[] encryptedKeyBytes = Base64.getDecoder().decode(encryptedApiResponse.getEncryptedKey());
        // Decrypt AES key with RSA private key
        Cipher rsaCipher = Cipher.getInstance(RSA_ECB_ALGORITHM);
        rsaCipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] aesKeyBytes = rsaCipher.doFinal(encryptedKeyBytes);

        // Decrypt API data
        byte[] ivBytes = Base64.getDecoder().decode(encryptedApiResponse.getIv());
        GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH, ivBytes);
        Cipher aesCipher = Cipher.getInstance(AES_GCM_ALGORITHM);
        SecretKeySpec aesKey = new SecretKeySpec(aesKeyBytes, AES_ALGORITHM);
        aesCipher.init(Cipher.DECRYPT_MODE, aesKey, gcmSpec);
        byte[] decryptedData = aesCipher.doFinal(Base64.getDecoder().decode(encryptedApiResponse.getCipherText()));

        return toDecryptedResponse(decryptedData);
    }

    private static <T> APIResponse<T> toDecryptedResponse(byte[] decryptedData) throws JsonProcessingException, ClassNotFoundException{
        String jsonString = new String(decryptedData, StandardCharsets.UTF_8);
        APIPayload apiPayload = mapper.readValue(jsonString, APIPayload.class);

        return apiPayload.payload(mapper);
    }

    private static EncryptedApiResponse toEncryptedResponse(byte[] ivBytes, byte[] cipherTextBytes, byte[] encryptedKeyBytes){
        String iv = Base64.getEncoder().encodeToString(ivBytes);
        String cipherText = Base64.getEncoder().encodeToString(cipherTextBytes);
        String encryptedKey = Base64.getEncoder().encodeToString(encryptedKeyBytes);

        return new EncryptedApiResponse(encryptedKey,iv,cipherText);
    }

}
