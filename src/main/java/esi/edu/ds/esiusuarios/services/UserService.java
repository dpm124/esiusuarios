package esi.edu.ds.esiusuarios.services;

import java.util.List;
import java.util.Optional;
import esi.edu.ds.esiusuarios.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import esi.edu.ds.esiusuarios.auxiliares.Manager;
import esi.edu.ds.esiusuarios.dao.UserDao;
import esi.edu.ds.esiusuarios.dao.TokenDao;
import esi.edu.ds.esiusuarios.model.TokenSesion;
import esi.edu.ds.esiusuarios.dto.DtoRespuestaValidacionPasswd;

@Service
public class UserService {

    @Autowired
    private ContraseñaPoliticasService passwordPolicyService;

    @Autowired
    private TokenRecuperacionService recoveryTokenService;

    @Autowired
    private UserDao userDao;

    @Autowired
    private TokenDao tokenDao;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();



    public String login(String email, String password) {
        Optional<User> user = userDao.findByEmail(email);
        if (user.isEmpty()) {
            return null;
        }
        if (!encoder.matches(password, user.get().getPassword())) {
            return null;
        }

        TokenSesion token = new TokenSesion(user.get());
        tokenDao.save(token);
        return token.getValor(); // Devuelve el token generado
    }

    //#######################################################################################

    public String registrar(String email, String password) {

        Optional<User> existente = userDao.findByEmail(email);
        if (existente.isPresent()) {
            return null; // Email ya está registrado
        }

        if (!passwordPolicyService.isPasswordStrong(password, email)) {
            return "La contraseña no cumple con los requisitos de seguridad.";
        }   

        User newUser = new User(email, encoder.encode(password));
        userDao.save(newUser);

        Manager.getInstance().getEmailService().sendEmail(email,
            "asunto", "Bienvenidoa a esiusuarios",
            "texto", "Bienvenido al sistema.");

        return "Le hemos enviado un email de confirmación a " + email;
    }


    //#######################################################################################


    public String checkToken(String token, String sessionId) {

        Optional<TokenSesion> tokenOpt = tokenDao.findByValor(token);
        if (tokenOpt.isEmpty()) {
            return null; // Token no encontrado
        }

        TokenSesion t = tokenOpt.get();
        long tiempoTranscurrido = System.currentTimeMillis() - t.getHora();
        if (tiempoTranscurrido > 10 * 60 * 1000) { // Si el token ha expirado (más de 10 minutos)
            tokenDao.delete(t);
            return null; // Token caducado
        }
        return t.getUsuario().getEmail(); // Token válido, devuelve el email del usuario asociado
    }


    //#######################################################################################


    public boolean cancelarCuenta(String email, String password) {
        Optional<User> userOpt = userDao.findByEmail(email);
        if (userOpt.isEmpty()) {
            return false; // Usuario no encontrado
        }
        if (!encoder.matches(password, userOpt.get().getPassword())) {
            return false; // Contraseña incorrecta
        }

        // Primero borramos los tokens asociados al usuario
        List<TokenSesion> tokens = tokenDao.findByUsuario(userOpt.get());
        tokenDao.deleteAll(tokens);

        // Luego borramos el usuario
        userDao.delete(userOpt.get());
        return true; // Cuenta cancelada exitosamente
    }



    //#######################################################################################

    public boolean existeUsuario(String email) {
        return userDao.findByEmail(email).isPresent();
    }


    //#######################################################################################


    public String solicitarRecuperacion(String email) {
        return recoveryTokenService.solicitarRecuperacion(email);
    }


    //#######################################################################################

    public boolean resetPassword(String tokenValor, String nuevaPassword) {
        return recoveryTokenService.resetPassword(tokenValor, nuevaPassword);
    }


    public Optional<String> getRecoveryEmailIfTokenIsValid(String tokenValor) {
        return recoveryTokenService.getRecoveryEmailIfTokenIsValid(tokenValor);
    }


    //#######################################################################################


    public DtoRespuestaValidacionPasswd validatePassword(String password, String email) {
        return passwordPolicyService.validatePassword(password, email);
    }
}
