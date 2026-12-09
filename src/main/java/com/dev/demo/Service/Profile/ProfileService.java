package com.dev.demo.Service.Profile;

import com.dev.demo.Entity.Profile.ProfileEntity;

public interface ProfileService {

    ProfileEntity create(String username, String phoneNumber, String address,
                         String city, String postalCode);

    ProfileEntity findByUsername(String username);

    ProfileEntity update(String username, String phoneNumber, String address,
                         String city, String postalCode);

    void delete(String username);
}
