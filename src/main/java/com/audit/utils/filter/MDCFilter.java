package com.audit.utils.filter;

import java.io.IOException;

import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import com.audit.utils.MDCUtils;
import com.audit.utils.api.APIResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@Component
public class MDCFilter extends OncePerRequestFilter{

    @SuppressWarnings("null")
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            MDCUtils.setMDCInitialValues(request);
            filterChain.doFilter(request, response);
        }catch(Exception ex){
            log.error("Unhandled exception caught at {}", request.getRequestURI(), ex);
            
            int status = (ex instanceof ResponseStatusException rse) ? rse.getStatusCode().value() : HttpStatus.INTERNAL_SERVER_ERROR.value();
            String message = (ex instanceof ResponseStatusException rse) ? rse.getReason() : ex.getMessage();

            response.setStatus(status);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            MDCUtils.setMDCNonAuthenticationResponse(response,ex);

            APIResponse<String> apiResponse = APIResponse.status(HttpStatus.valueOf(status), message, request.getRequestURI());
            response.getWriter().write(new ObjectMapper().writeValueAsString(apiResponse));
        } finally {
            MDC.clear(); // ✅ Always clean up
        }
    }
    
}
