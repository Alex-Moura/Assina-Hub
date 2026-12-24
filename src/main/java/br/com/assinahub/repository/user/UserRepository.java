package br.com.assinahub.repository.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.assinahub.model.user.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
