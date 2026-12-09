package com.dev.demo.Repository.User;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.dev.demo.DTO.User.UserProfileQueryDTO;

import java.util.List;
import java.util.Optional;

/**
 * Exemple de repository SQL direct. Aucun EntityManager ni objet JPA n'est
 * utilisé ici : JdbcTemplate exécute la requête avec le pilote MariaDB.
 */
@Repository
public class JdbcUserRepository {

    private static final String FIND_USER_WITH_PROFILE = """
            SELECT u.id AS user_id, u.username, u.email, u.role,
                   p.id AS profile_id, p.phone_number, p.address,
                   p.city, p.postal_code
            FROM users u
            LEFT JOIN profiles p ON p.user_id = u.id
            WHERE u.username = ?
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<UserProfileQueryDTO> findUserWithProfile(String username) {
        List<UserProfileQueryDTO> results = jdbcTemplate.query(
                FIND_USER_WITH_PROFILE,
                (resultSet, rowNumber) -> new UserProfileQueryDTO(
                        resultSet.getLong("user_id"),
                        resultSet.getString("username"),
                        resultSet.getString("email"),
                        resultSet.getString("role"),
                        nullableLong(resultSet.getObject("profile_id")),
                        resultSet.getString("phone_number"),
                        resultSet.getString("address"),
                        resultSet.getString("city"),
                        resultSet.getString("postal_code")),
                username);

        return results.stream().findFirst();
    }

    private static Long nullableLong(Object value) {
        return value == null ? null : ((Number) value).longValue();
    }
}
