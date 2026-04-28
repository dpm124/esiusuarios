package esi.edu.ds.esiusuarios.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import esi.edu.ds.esiusuarios.model.TokenRecuperacion;
import esi.edu.ds.esiusuarios.model.User;
import java.util.Optional;

public interface TokenRecuperacionDao extends JpaRepository<TokenRecuperacion, String> {

    Optional<TokenRecuperacion> findByValor(String valor);
    List<TokenRecuperacion> findByUsuario(User usuario);
}