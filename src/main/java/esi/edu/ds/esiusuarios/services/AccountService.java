package esi.edu.ds.esiusuarios.services;

import java.util.List;
import java.util.Optional;
import esi.edu.ds.esiusuarios.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import esi.edu.ds.esiusuarios.dao.UserDao;
import esi.edu.ds.esiusuarios.dao.TokenDao;
import esi.edu.ds.esiusuarios.model.TokenSesion;

@Service
public class AccountService {

    @Autowired
    private ContraseñaPoliticasService passwordPolicyService;

    @Autowired
    private UserDao userDao;

    @Autowired
    private TokenDao tokenDao;

    @Autowired
    private EmailService emailService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String registrar(String email, String password) {
        Optional<User> existente = userDao.findByEmail(email);
        if (existente.isPresent()) {
            return null;
        }

        if (!passwordPolicyService.isPasswordStrong(password, email)) {
            return "La contraseña no cumple con los requisitos de seguridad.";
        }

        User newUser = new User(email, encoder.encode(password));
        userDao.save(newUser);

        this.emailService.sendEmail(email,
                "asunto", "Bienvenido a esiusuarios",
                "texto", "Bienvenido al sistema.");

        return "Le hemos enviado un email de confirmación a " + email;
    }

    public boolean cancelarCuenta(String email, String password) {
        Optional<User> userOpt = userDao.findByEmail(email);
        if (userOpt.isEmpty()) {
            return false;
        }
        if (!encoder.matches(password, userOpt.get().getPassword())) {
            return false;
        }

        List<TokenSesion> tokens = tokenDao.findByUsuario(userOpt.get());
        tokenDao.deleteAll(tokens);

        userDao.delete(userOpt.get());
        return true;
    }

    public boolean existeUsuario(String email) {
        return userDao.findByEmail(email).isPresent();
    }
}
