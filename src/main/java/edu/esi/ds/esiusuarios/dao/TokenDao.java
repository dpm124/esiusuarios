package edu.esi.ds.esiusuarios.dao;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import edu.esi.ds.esiusuarios.model.TokenSession;
import edu.esi.ds.esiusuarios.model.User;

public interface TokenDao extends JpaRepository<TokenSession, String> {

    Optional<TokenSession> findByValor(String valor);

    List<TokenSession> findByUsuario(User usuario);
}
