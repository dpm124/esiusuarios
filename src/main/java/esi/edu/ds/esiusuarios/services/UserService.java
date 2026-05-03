package esi.edu.ds.esiusuarios.services;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import esi.edu.ds.esiusuarios.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import esi.edu.ds.esiusuarios.auxiliares.Manager;
import esi.edu.ds.esiusuarios.dao.UserDao;
import esi.edu.ds.esiusuarios.dao.TokenDao;
import esi.edu.ds.esiusuarios.model.Token;
import esi.edu.ds.esiusuarios.model.TokenRecuperacion;
import esi.edu.ds.esiusuarios.dao.TokenRecuperacionDao;
// Import para validación de contraseñas
import me.gosimple.nbvcxz.Nbvcxz;
import me.gosimple.nbvcxz.scoring.Result;
import me.gosimple.nbvcxz.resources.Configuration;
import me.gosimple.nbvcxz.resources.ConfigurationBuilder;
import me.gosimple.nbvcxz.resources.Dictionary;

@Service
public class UserService {

    @Autowired
    private TokenRecuperacionDao tokenRecuperacionDao;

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

        Token token = new Token(user.get());
        tokenDao.save(token);
        return token.getValor(); // Devuelve el token generado
    }

    //#######################################################################################

    public String registrar(String email, String password) {

        Optional<User> existente = userDao.findByEmail(email);
        if (existente.isPresent()) {
            return null; // Email ya está registrado
        }

        if (!isPasswordStrong(password, email)) {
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

        Optional<Token> tokenOpt = tokenDao.findByValor(token);
        if (tokenOpt.isEmpty()) {
            return null; // Token no encontrado
        }

        Token t = tokenOpt.get();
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
        List<Token> tokens = tokenDao.findByUsuario(userOpt.get());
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
        Optional<User> userOpt = userDao.findByEmail(email);
        if (userOpt.isEmpty()) {
            return null; // Usuario no encontrado
        }

        List<TokenRecuperacion> anteriores = tokenRecuperacionDao.findByUsuario(userOpt.get());
        tokenRecuperacionDao.deleteAll(anteriores);

        TokenRecuperacion token = new TokenRecuperacion(userOpt.get());
        tokenRecuperacionDao.save(token);

        String enlace = "http://localhost:4200/resetPassword?token=" + token.getValor();
        Manager.getInstance().getEmailService().sendEmail(email,
            "asunto", "Recuperación de contraseña",
            "texto", "Haz clic en este enlace para restablecer tu contraseña: " + enlace);

        return "Si el email existe, recibirás un correo con instrucciones.";
    }


    //#######################################################################################

    public boolean resetPassword(String tokenValor, String nuevaPassword) {
        Optional<TokenRecuperacion> tokenOpt = tokenRecuperacionDao.findByValor(tokenValor);
        if (tokenOpt.isEmpty()) {
            return false;
        }

        TokenRecuperacion token = tokenOpt.get();
        long tiempoTranscurrido = System.currentTimeMillis() - token.getHora();
        if (tiempoTranscurrido > 15 * 60 * 1000) { // 15 minutos de caducidad
            tokenRecuperacionDao.delete(token);
            return false;
        }

        if (!isPasswordStrong(nuevaPassword, token.getUsuario().getEmail())) {
            return false; // El frontend deberá informar que no cumple los requisitos
        }

        User user = token.getUsuario();
        user.setPassword(encoder.encode(nuevaPassword));
        userDao.save(user);
        tokenRecuperacionDao.delete(token);
        return true;
    }


    //#######################################################################################


    private boolean isPasswordStrong(String password, String email) {
        if (password == null || password.isBlank()) return false;

        Result result = new Nbvcxz(buildConfigurationWithEmail(email)).estimate(password); //Estimate contiene la puntuación de la contraseña y los patrones tipicos.
        return result.getBasicScore() >= 3;
    }

    //#######################################################################################
    private Configuration buildConfigurationWithEmail(String email) {
        List<Dictionary> dictionaries = new ArrayList<>(ConfigurationBuilder.getDefaultDictionaries());

        if (email != null && !email.isBlank()) {
            HashMap<String, Integer> emailDictionary = new HashMap<>();
            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT); // Normalizamos el email para evitar problemas de mayúsculas o espacios
            emailDictionary.put(normalizedEmail, 1);

            int atIndex = normalizedEmail.indexOf('@'); // Si el email tiene un formato válido, separamos el local part y el domain part
            if (atIndex > 0) {
                String localPart = normalizedEmail.substring(0, atIndex);
                String domainPart = normalizedEmail.substring(atIndex + 1);

                if (!localPart.isBlank()) {
                    emailDictionary.put(localPart, 1);
                } 
                // Agregamos el domain part al diccionario, ya que a menudo las personas usan partes del dominio en sus contraseñas
                if (!domainPart.isBlank()) {
                    emailDictionary.put(domainPart, 1);
                }
            }
            // Agregamos el email completo al diccionario para penalizar contraseñas que contengan el email completo
            dictionaries.add(new Dictionary("email", emailDictionary, true));
        }

        // Retornamos la configuración con el nuevo diccionario de email incluido
        return new ConfigurationBuilder()
            .setDictionaries(dictionaries)
            .createConfiguration();
    }
}
