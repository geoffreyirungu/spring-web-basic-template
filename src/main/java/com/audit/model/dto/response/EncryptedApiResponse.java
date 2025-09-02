package com.audit.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EncryptedApiResponse {
    
    private String encryptedKey;
    private String iv;
    private String cipherText;

}
