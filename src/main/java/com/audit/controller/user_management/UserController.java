package com.audit.controller.user_management;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.audit.model.dto.request.UserRequest;
import com.audit.model.dto.response.UserResponse;
import com.audit.service.user_management.UserService;
import com.audit.utils.api.APIResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import static com.audit.config.constants.AppMessages.DELETION_MESSAGE;


@RestController
@RequestMapping(path = "/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    
    @GetMapping("/{username}")
    public APIResponse<UserResponse> getUser(@PathVariable String username, HttpServletRequest httpRequest){
        return APIResponse.ok(userService.getUser(username), httpRequest.getRequestURI());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public APIResponse<UserResponse> createUser(@RequestBody UserRequest request, HttpServletRequest httpRequest){
        return APIResponse.created(userService.createUser(request), httpRequest.getRequestURI());
    }

    @PutMapping(path = "/{id}")
    public APIResponse<UserResponse> updateUser(@PathVariable String id, @RequestBody UserRequest request, HttpServletRequest httpRequest){
        return APIResponse.ok(userService.updateUser(id,request), httpRequest.getRequestURI());
    }

    @DeleteMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public APIResponse<String> deleteUser(@PathVariable String id, HttpServletRequest httpRequest){
        userService.deleteUser(id);
        return APIResponse.noContent(DELETION_MESSAGE,httpRequest.getRequestURI());
    }

}
