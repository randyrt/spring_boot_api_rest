package com.dev.demo.Service.Profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.dev.demo.Entity.Profile.ProfileEntity;
import com.dev.demo.Entity.User.UserEntity;
import com.dev.demo.Repository.Profile.ProfileRepository;
import com.dev.demo.Repository.User.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProfileServiceImplementationTest {

    private static final String USERNAME = "alice";

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProfileServiceImplementation profileService;

    @Test
    void createSavesProfileForExistingUser() {
        UserEntity user = user();
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));
        when(profileRepository.save(any(ProfileEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProfileEntity result = profileService.create(
                USERNAME, "0612345678", "10 rue Victor Hugo", "Paris", "75001");

        assertSame(user, result.getUser());
        assertEquals("0612345678", result.getPhoneNumber());
        assertEquals("10 rue Victor Hugo", result.getAddress());
        assertEquals("Paris", result.getCity());
        assertEquals("75001", result.getPostalCode());
        verify(profileRepository).save(any(ProfileEntity.class));
    }

    @Test
    void createRejectsAUserWhoAlreadyHasAProfile() {
        UserEntity user = user();
        user.setProfile(profile(user));
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> profileService.create(USERNAME, "0612345678", "10 rue Victor Hugo", "Paris", "75001"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Un profil existe déjà pour cet utilisateur", exception.getReason());
        verify(profileRepository, never()).save(any());
    }

    @Test
    void getReturnsProfileFoundForTheUser() {
        UserEntity user = user();
        ProfileEntity profile = profile(user);
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));
        when(profileRepository.findByUserId(42L)).thenReturn(Optional.of(profile));

        ProfileEntity result = profileService.findByUsername(USERNAME);

        assertSame(profile, result);
        verify(profileRepository).findByUserId(42L);
    }

    @Test
    void getRejectsAUserWithoutAProfile() {
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user()));
        when(profileRepository.findByUserId(42L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> profileService.findByUsername(USERNAME));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Profil introuvable", exception.getReason());
    }

    @Test
    void putUpdatesAndSavesExistingProfile() {
        UserEntity user = user();
        ProfileEntity profile = profile(user);
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));
        when(profileRepository.findByUserId(42L)).thenReturn(Optional.of(profile));
        when(profileRepository.save(profile)).thenReturn(profile);

        ProfileEntity result = profileService.update(
                USERNAME, "0698765432", "20 avenue de France", "Lyon", "69001");

        assertSame(profile, result);
        assertEquals("0698765432", result.getPhoneNumber());
        assertEquals("20 avenue de France", result.getAddress());
        assertEquals("Lyon", result.getCity());
        assertEquals("69001", result.getPostalCode());
        verify(profileRepository).save(profile);
    }

    @Test
    void deleteRemovesExistingProfile() {
        UserEntity user = user();
        ProfileEntity profile = profile(user);
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));
        when(profileRepository.findByUserId(42L)).thenReturn(Optional.of(profile));

        profileService.delete(USERNAME);

        verify(profileRepository).delete(profile);
    }

    @Test
    void operationsRejectAnUnknownUser() {
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> profileService.findByUsername(USERNAME));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Utilisateur introuvable", exception.getReason());
        verify(profileRepository, never()).findByUserId(any());
    }

    private UserEntity user() {
        UserEntity user = new UserEntity(USERNAME, "encoded-password", "alice@example.com", "USER");
        ReflectionTestUtils.setField(user, "id", 42L);
        return user;
    }

    private ProfileEntity profile(UserEntity user) {
        return new ProfileEntity(user, "0612345678", "10 rue Victor Hugo", "Paris", "75001");
    }
}
