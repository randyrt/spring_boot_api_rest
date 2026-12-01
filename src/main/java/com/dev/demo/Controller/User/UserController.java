package com.dev.demo.Controller.User;

import com.dev.demo.DTO.ApiResponse.ApiResponse;
import com.dev.demo.Entity.Profile.ProfileEntity;
import com.dev.demo.Entity.User.UserEntity;
import com.dev.demo.Service.User.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/user-profile")
    public ApiResponse<UserResponse> getCurrentUser(Authentication authentication) {
        UserEntity user = userService.findByUsernameWithProfile(authentication.getName());
        return new ApiResponse<>("Utilisateur récupéré avec succès", toResponse(user));
    }

    private UserResponse toResponse(UserEntity user) {
        ProfileEntity profile = user.getProfile();
        ProfileResponse profileResponse = profile == null ? null : new ProfileResponse(
                profile.getId(), profile.getPhoneNumber(), profile.getAddress(),
                profile.getCity(), profile.getPostalCode());

        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(),
                user.getRole(), profileResponse);
    }

    public record UserResponse(Long id, String username, String email, String role,
                               ProfileResponse profile) {
    }

    public record ProfileResponse(Long id, String phoneNumber, String address,
                                  String city, String postalCode) {
    }
}
