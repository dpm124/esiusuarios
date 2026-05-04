package edu.esi.ds.esiusuarios.services;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service; // <--- IMPORTANTE
import java.util.Map;
import java.util.HashMap;

@Service // <--- SIN ESTO, @Value NO FUNCIONA
public class EmailServiceGmail extends EmailService {

    @Value("${email.username}")
    private String username;

    @Value("${email.appPassword}")
    private String appPassword;

    @Override
    public void sendEmail(String destinatario, Object... params) {
        // 1. Convertimos los varargs en un mapa con seguridad
        Map<String, String> mapParams = new HashMap<>();
        for (int i = 0; i < params.length; i += 2) {
            if (i + 1 < params.length) { // Evitamos error si el número de params es impar
                mapParams.put((String) params[i], (String) params[i + 1]);
            }
        }

        String asunto = mapParams.getOrDefault("asunto", "Aviso de ESIusuarios");
        String contenido = mapParams.getOrDefault("texto", "");

        // 2. Configuración SMTP
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com"); // Recomendado para evitar problemas de certificados

        // 3. Sesión con autenticación
        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, appPassword);
            }
        });

        // 4. Envío del mensaje
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            message.setSubject(asunto);
            message.setText(contenido);

            Transport.send(message);
            System.out.println("[SMTP-GMAIL] Correo enviado correctamente a: " + destinatario);
        } catch (MessagingException e) {
            System.err.println("[SMTP-ERROR] Error crítico al enviar: " + e.getMessage());
            e.printStackTrace();
        }
    }
}