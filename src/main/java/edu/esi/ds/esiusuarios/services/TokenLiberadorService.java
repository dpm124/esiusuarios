package edu.esi.ds.esiusuarios.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import edu.esi.ds.esiusuarios.dao.TokenDao;
import edu.esi.ds.esiusuarios.model.TokenSession;
import jakarta.transaction.Transactional;

@Service
public class TokenLiberadorService {

    @Autowired
    private TokenDao tokenDao;

    private static final long TIEMPO_LIMITE = 10 * 60 * 1000; // 10 minutos en milisegundos

    @Scheduled(fixedRate = 60 * 1000) // Ejecutar cada minuto
    @Transactional
    public void liberarTokensCaducados() {

        List<TokenSession> tokens = tokenDao.findAll();
        long ahora = System.currentTimeMillis();

        for (TokenSession token : tokens) {
            long tiempoTranscurrido = ahora - token.getHora();
            if (tiempoTranscurrido > TIEMPO_LIMITE) {
                tokenDao.delete(token);
                System.out.println("Token de sesion caducado y eliminado: " + token.getValor());
            }
        }
    }

}
