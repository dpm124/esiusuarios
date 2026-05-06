package esi.edu.ds.esiusuarios.dto;

import java.util.List;

public record DtoRespuestaValidacionPasswd(
    boolean strong,
    int score,
    String warning,
    List<String> suggestions
) {
}
