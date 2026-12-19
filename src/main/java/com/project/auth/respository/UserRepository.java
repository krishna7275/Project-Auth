package com.project.auth.respository;

import com.project.auth.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    // Constructor Injection
    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ResultSet (DB row) -> User (Java Object)
    private final RowMapper<User> userRowMapper = (rs, rowNum) -> new User(
        rs.getLong("id"),
        rs.getString("username"),
        rs.getString("email"),
        rs.getString("password"),
        rs.getString("role")
    );

    public int createUser(User user) {
        String sql = "CALL sp_create_user(?, ?, ?, ?)";
        String role = (user.getRole() == null || user.getRole().isEmpty()) ? "ROLE_USER" : user.getRole();
        return jdbcTemplate.update(sql, user.getUsername(), user.getEmail(), user.getPassword(), role);
    }

    public List<User> getAllUsers() {
        return jdbcTemplate.query("CALL sp_get_all_users()", userRowMapper);
    }

    public Optional<User> getUserById(Long id) {
        List<User> users = jdbcTemplate.query("CALL sp_get_user_by_id(?)", userRowMapper, id);
        return users.stream().findFirst();
    }

    public int updateUser(Long id, User user) {
        String sql = "CALL sp_update_user(?, ?, ?, ?)";
        return jdbcTemplate.update(sql, id, user.getUsername(), user.getEmail(), user.getRole());
    }

    public int deleteUser(Long id) {
        return jdbcTemplate.update("CALL sp_delete_user(?)", id);
    }
    
    public Optional<User> getUsername(String username){
    	List<User> users = jdbcTemplate.query("CALL sp_get_user_by_name(?)", userRowMapper,username);
    	return users.stream().findFirst();
    }
    
    
    
}