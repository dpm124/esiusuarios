package esi.edu.ds.esiusuarios.dao;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import esi.edu.ds.esiusuarios.model.Token;

public interface TokenDao extends JpaRepository<Token, String> {

    Optional<Token> findByValor(String valor);
}
