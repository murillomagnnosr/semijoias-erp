package com.semijoiaserp.repository;

import com.semijoiaserp.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLogin(String login);

    Optional<Usuario> findByEmail(String email);

    Page<Usuario> findByAtivoTrue(Pageable pageable);

    boolean existsByLogin(String login);

    boolean existsByEmail(String email);
}
