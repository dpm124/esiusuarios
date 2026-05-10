package esi.edu.ds.esiusuarios.dao;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import esi.edu.ds.esiusuarios.model.TokenSesion;
import esi.edu.ds.esiusuarios.model.User;

public interface TokenDao extends JpaRepository<TokenSesion, String> {

    Optional<TokenSesion> findByValor(String valor);

    List<TokenSesion> findByUsuario(User usuario);
}
