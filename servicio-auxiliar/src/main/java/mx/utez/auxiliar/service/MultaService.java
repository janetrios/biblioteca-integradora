package mx.utez.auxiliar.service;

import mx.utez.auxiliar.dto.MultaResponse;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class MultaService {

    // Tabla de tarifas (pesos por dia de atraso)
    private static final Map<String, Integer> TARIFAS = new LinkedHashMap<>();

    static {
        TARIFAS.put("Infantil", 3);
        TARIFAS.put("General", 5);
        TARIFAS.put("Tecnologia", 8);
        TARIFAS.put("Referencia", 10);
    }

    public Map<String, Integer> obtenerTarifas() {
        return TARIFAS;
    }

    // Calcula la multa. Lanza IllegalArgumentException si los datos no son validos.
    public MultaResponse calcular(String seccion, int diasAtraso) {
        if (seccion == null || seccion.isBlank()) {
            throw new IllegalArgumentException("La seccion es requerida");
        }
        if (diasAtraso < 0) {
            throw new IllegalArgumentException("Los dias de atraso no pueden ser negativos");
        }

        String clave = buscarSeccion(seccion);
        if (clave == null) {
            throw new IllegalArgumentException("Seccion no valida. Opciones: " + TARIFAS.keySet());
        }

        int multaPorDia = TARIFAS.get(clave);
        int multaTotal = multaPorDia * diasAtraso;

        return new MultaResponse(clave, diasAtraso, multaPorDia, multaTotal);
    }

    // Busca la seccion sin importar mayusculas ni acentos (Tecnología = tecnologia)
    private String buscarSeccion(String seccion) {
        String buscada = normalizar(seccion);
        for (String clave : TARIFAS.keySet()) {
            if (normalizar(clave).equals(buscada)) {
                return clave;
            }
        }
        return null;
    }

    private String normalizar(String texto) {
        String sinAcentos = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase();
    }
}
