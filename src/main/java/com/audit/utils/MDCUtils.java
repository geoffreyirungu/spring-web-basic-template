package com.audit.utils;


import org.slf4j.MDC;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import com.audit.model.entity.user_management.User;
import com.audit.utils.uuid.Uuid7;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MDCUtils {

    private MDCUtils(){}

    private static final String PROCESS_ID_KEY = "ProcessId";
    private static final String LOG_TYPE_KEY = "LogType";

    public static void setMDCInitialValues(HttpServletRequest request){
        MDC.put("TransactionID", Uuid7.generate().toString());
        MDC.put("Method", request.getMethod());
        MDC.put("ProcessName", request.getRequestURI());
        MDC.put(LOG_TYPE_KEY, "Request");
        MDC.put("ClientIP", getClientIP(request));
    }
    
    public static void setMDCAuthenticationResponse(HttpServletResponse res, Authentication auth, Exception ex){
        User user = null;
        if(auth != null){
            user = (User) auth.getPrincipal();
        }
        
        MDC.put(PROCESS_ID_KEY, Uuid7.generate().toString());
        MDC.put(LOG_TYPE_KEY, "Response");
        MDC.put("ResponseCode", String.valueOf(res.getStatus()));

        if (ex != null || res.getStatus() >= 500) {
            MDC.put("Error", ex == null ? "Unknown error" : ex.getMessage());
        }else{
            MDC.put("Identity", user == null ? "Unknown" : user.getEmail());
        }

    }

    public static void setMDCNonAuthenticationResponse(HttpServletResponse res, Exception ex){
        
        MDC.put(PROCESS_ID_KEY, Uuid7.generate().toString());
        MDC.put(LOG_TYPE_KEY, "Response");
        MDC.put("ResponseCode", String.valueOf(res.getStatus()));

        if (ex != null || res.getStatus() >= 500) {
            String message = "Unknown error";
            if(ex != null)
                message = (ex instanceof ResponseStatusException rse) ? rse.getReason() : ex.getMessage();

            MDC.put("Error", message);
        }

    }

    public static void setMDCAfterAuthenticationRequest(){
       

        MDC.put(PROCESS_ID_KEY, Uuid7.generate().toString());
        
        MDC.put("Identity", setIdentity());

    }

    private static String getClientIP(HttpServletRequest request) {
        String forwarded = request.getHeader("X-FORWARDED-FOR");
        return (forwarded == null || forwarded.isEmpty())
                ? request.getRemoteAddr()
                : forwarded.split(",")[0].trim(); // Handle multiple IPs in header
    }

    private static String setIdentity(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
         
        if(authentication != null && authentication.isAuthenticated()){
            Object principal = authentication.getPrincipal();

            if(principal instanceof User user)
                return user.getEmail();
            
            if(principal instanceof Jwt jwt)
                return jwt.getClaimAsString("email");

        }

        return "Unknown";
    }

}
