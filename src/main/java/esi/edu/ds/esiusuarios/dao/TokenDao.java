package esi.edu.ds.esiusuarios.dao;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import esi.edu.ds.esiusuarios.model.Token;
import esi.edu.ds.esiusuarios.model.User;

public interface TokenDao extends JpaRepository<Token, String> {

    Optional<Token> findByValor(String valor);

    List<Token> findByUsuario(User usuario);
}
