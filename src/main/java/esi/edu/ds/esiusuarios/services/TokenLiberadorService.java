package esi.edu.ds.esiusuarios.services;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import esi.edu.ds.esiusuarios.dao.TokenDao;
import jakarta.transaction.Transactional;
import esi.edu.ds.esiusuarios.model.TokenSesion;

@Service
public class TokenLiberadorService {

    @Autowired
    private TokenDao tokenDao;

    private static final long TIEMPO_LIMITE = 120 * 60 * 1000; // 120 minutos en milisegundos

    @Scheduled(fixedRate = 60 * 1000) // Ejecutar cada minuto
    @Transactional
    public void liberarTokensCaducados() {

        List<TokenSesion> tokens = tokenDao.findAll();
        long ahora = System.currentTimeMillis();

        for (TokenSesion token : tokens) {
            long tiempoTranscurrido = ahora - token.getHora();
            if (tiempoTranscurrido > TIEMPO_LIMITE) {
                tokenDao.delete(token);
                System.out.println("Token de sesion caducado y eliminado: " + token.getValor());
            }
        }
    }

}
