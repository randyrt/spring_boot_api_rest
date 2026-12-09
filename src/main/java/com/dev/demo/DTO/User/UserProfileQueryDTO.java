package com.dev.demo.DTO.User;

/**
 * Projection du résultat de la requête SQL utilisateur + profil.
 * Ce n'est pas une entité JPA : elle représente uniquement les colonnes utiles
 * à la réponse HTTP.
 */
public record UserProfileQueryDTO(
                Long userId,
                String username,
                String email,
                String role,
                Long profileId,
                String phoneNumber,
                String address,
                String city,
                String postalCode) {
}
