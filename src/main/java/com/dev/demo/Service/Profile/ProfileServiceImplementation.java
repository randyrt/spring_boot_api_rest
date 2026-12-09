package com.dev.demo.Service.Profile;

import com.dev.demo.Entity.Profile.ProfileEntity;
import com.dev.demo.Entity.User.UserEntity;
import com.dev.demo.Repository.Profile.ProfileRepository;
import com.dev.demo.Repository.User.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileServiceImplementation implements ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileServiceImplementation(ProfileRepository profileRepository,
                                         UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ProfileEntity create(String username, String phoneNumber, String address,
                                String city, String postalCode) {
        UserEntity user = findUser(username);
        if (user.getProfile() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Un profil existe déjà pour cet utilisateur");
        }

        return profileRepository.save(
                new ProfileEntity(user, phoneNumber, address, city, postalCode));
    }

    @Override
    public ProfileEntity findByUsername(String username) {
        UserEntity user = findUser(username);
        return profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Profil introuvable"));
    }

    @Override
    public ProfileEntity update(String username, String phoneNumber, String address,
                                String city, String postalCode) {
        ProfileEntity profile = findByUsername(username);
        profile.setPhoneNumber(phoneNumber);
        profile.setAddress(address);
        profile.setCity(city);
        profile.setPostalCode(postalCode);
        return profileRepository.save(profile);
    }

    @Override
    public void delete(String username) {
        profileRepository.delete(findByUsername(username));
    }

    private UserEntity findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }
}
