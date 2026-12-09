package mx.utez.bot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Toda la logica de los comandos. No depende de Telegram:
// recibe el id del chat y el texto, y regresa el texto de respuesta.
public class ProcesadorComandos {

    private static final String SIN_CONEXION =
            "No pude conectarme con el servicio de la biblioteca. Intenta mas tarde.";

    private final ApiCliente api;
    private final ObjectMapper mapper = new ObjectMapper();

    // Pasos del registro de un libro por conversacion
    private enum Paso { TITULO, ISBN, SECCION, DIAS, AUTOR }

    private static class Borrador {
        Paso paso = Paso.TITULO;
        String titulo;
        String isbn;
        String seccion;
        int dias;
    }

    // Un borrador por chat (cada usuario lleva su propio registro)
    private final Map<Long, Borrador> borradores = new ConcurrentHashMap<>();

    public ProcesadorComandos(ApiCliente api) {
        this.api = api;
    }

    public String procesar(long chatId, String texto) {
        if (texto == null || texto.isBlank()) {
            return ayuda();
        }
        texto = texto.trim();

        String[] partes = texto.split("\\s+", 2);
        String comando = limpiarComando(partes[0]);
        String argumento = partes.length > 1 ? partes[1].trim() : "";

        // Si hay un registro en curso, el texto es la respuesta del paso
        if (borradores.containsKey(chatId)) {
            if (comando.equals("cancelar")) {
                borradores.remove(chatId);
                return "Registro cancelado.";
            }
            return continuarRegistro(chatId, texto);
        }

        try {
            switch (comando) {
                case "start":
                case "ayuda":
                case "help":
                    return ayuda();
                case "listar":
                    return listar();
                case "buscar":
                    return buscar(argumento);
                case "autores":
                    return autores();
                case "agregar":
                    return argumento.isEmpty() ? iniciarRegistro(chatId) : agregarEnUnaLinea(argumento);
                default:
                    return "No conozco ese comando.\n\n" + ayuda();
            }
        } catch (IOException e) {
            return SIN_CONEXION;
        } catch (Exception e) {
            return "Ocurrio un error inesperado: " + e.getMessage();
        }
    }

    // "/Listar@mi_bot" -> "listar"
    private String limpiarComando(String palabra) {
        String c = palabra.toLowerCase();
        if (c.startsWith("/")) {
            c = c.substring(1);
        }
        int arroba = c.indexOf('@');
        if (arroba >= 0) {
            c = c.substring(0, arroba);
        }
        return c;
    }

    private String ayuda() {
        return """
                Bot de la Biblioteca

                listar - Ver todos los libros con su multa
                buscar <id> - Ver un libro (ej. buscar 3)
                autores - Ver autores y sus libros
                agregar - Registrar un libro paso a paso
                agregar Titulo | ISBN | Seccion | DiasAtraso | AutorId - Registrar en una linea
                cancelar - Cancelar un registro en curso

                Secciones: Infantil, General, Tecnologia, Referencia""";
    }

    // ---------- listar ----------
    private String listar() throws IOException {
        ApiCliente.Respuesta r = api.get("/api/libros");
        if (r.status() != 200) {
            return errorServidor(r);
        }
        JsonNode libros = mapper.readTree(r.cuerpo());
        if (!libros.isArray() || libros.isEmpty()) {
            return "No hay libros registrados.";
        }

        StringBuilder sb = new StringBuilder("Libros (" + libros.size() + "):\n");
        for (JsonNode l : libros) {
            sb.append("\n#").append(l.path("id").asText())
                    .append(" ").append(l.path("titulo").asText())
                    .append("\n   Seccion: ").append(l.path("seccion").asText())
                    .append(" | Atraso: ").append(l.path("diasAtraso").asInt()).append(" dias")
                    .append("\n   Multa por dia: ").append(dinero(l.path("multaPorDia")))
                    .append("\n");
        }
        return sb.toString();
    }

    // ---------- buscar ----------
    private String buscar(String argumento) throws IOException {
        if (!argumento.matches("\\d+")) {
            return "Escribe el id del libro. Ejemplo: buscar 3";
        }
        ApiCliente.Respuesta r = api.get("/api/libros/" + argumento);
        if (r.status() == 404) {
            return "No existe un libro con id " + argumento + ". Usa 'listar' para ver los ids.";
        }
        if (r.status() != 200) {
            return errorServidor(r);
        }
        JsonNode l = mapper.readTree(r.cuerpo());
        return "Libro #" + l.path("id").asText()
                + "\nTitulo: " + l.path("titulo").asText()
                + "\nISBN: " + l.path("isbn").asText()
                + "\nAutor: " + l.path("autorNombre").asText()
                + "\nSeccion: " + l.path("seccion").asText()
                + "\nDias de atraso: " + l.path("diasAtraso").asInt()
                + "\nMulta por dia: " + dinero(l.path("multaPorDia"))
                + "\nMulta total: " + dinero(l.path("multaTotal"));
    }

    // ---------- autores ----------
    private String autores() throws IOException {
        ApiCliente.Respuesta r = api.get("/api/autores");
        if (r.status() != 200) {
            return errorServidor(r);
        }
        JsonNode autores = mapper.readTree(r.cuerpo());
        if (!autores.isArray() || autores.isEmpty()) {
            return "No hay autores registrados.";
        }

        StringBuilder sb = new StringBuilder("Autores:\n");
        for (JsonNode a : autores) {
            sb.append("\n[").append(a.path("id").asText()).append("] ")
                    .append(a.path("nombre").asText())
                    .append(" (").append(a.path("nacionalidad").asText()).append(")\n");
            JsonNode libros = a.path("libros");
            if (!libros.isArray() || libros.isEmpty()) {
                sb.append("   - Sin libros\n");
            } else {
                for (JsonNode l : libros) {
                    sb.append("   - #").append(l.path("id").asText())
                            .append(" ").append(l.path("titulo").asText())
                            .append(" (").append(l.path("seccion").asText()).append(")\n");
                }
            }
        }
        return sb.toString();
    }

    // ---------- agregar en una linea ----------
    private String agregarEnUnaLinea(String argumento) throws IOException {
        String[] campos = argumento.split("\\|");
        if (campos.length != 5) {
            return "Formato: agregar Titulo | ISBN | Seccion | DiasAtraso | AutorId\n"
                    + "Ejemplo: agregar El Principito | 9788478887194 | Infantil | 2 | 1";
        }
        String titulo = campos[0].trim();
        String isbn = campos[1].trim();
        String seccion = campos[2].trim();
        Integer dias = entero(campos[3]);
        Integer autorId = entero(campos[4]);

        if (titulo.isEmpty() || isbn.isEmpty() || seccion.isEmpty()) {
            return "Titulo, ISBN y seccion no pueden ir vacios.";
        }
        if (dias == null || dias < 0) {
            return "Los dias de atraso deben ser un numero entero (0 o mas).";
        }
        if (autorId == null) {
            return "El AutorId debe ser un numero. Usa 'autores' para ver los ids.";
        }
        return enviarLibro(titulo, isbn, seccion, dias, autorId);
    }

    // ---------- agregar paso a paso ----------
    private String iniciarRegistro(long chatId) {
        borradores.put(chatId, new Borrador());
        return "Vamos a registrar un libro (escribe 'cancelar' para salir).\n\nPaso 1/5: Escribe el titulo.";
    }

    private String continuarRegistro(long chatId, String texto) {
        Borrador b = borradores.get(chatId);
        switch (b.paso) {
            case TITULO:
                b.titulo = texto;
                b.paso = Paso.ISBN;
                return "Paso 2/5: Escribe el ISBN.";
            case ISBN:
                b.isbn = texto;
                b.paso = Paso.SECCION;
                return "Paso 3/5: Escribe la seccion (Infantil, General, Tecnologia o Referencia).";
            case SECCION:
                b.seccion = texto;
                b.paso = Paso.DIAS;
                return "Paso 4/5: Escribe los dias de atraso (0 si no tiene).";
            case DIAS:
                Integer dias = entero(texto);
                if (dias == null || dias < 0) {
                    return "Debe ser un numero entero (0 o mas). Intenta de nuevo.";
                }
                b.dias = dias;
                b.paso = Paso.AUTOR;
                return "Paso 5/5: Escribe el id del autor (usa 'autores' en otro momento para verlos).\n"
                        + listaCortaAutores();
            case AUTOR:
                Integer autorId = entero(texto);
                if (autorId == null) {
                    return "El id del autor debe ser un numero. Intenta de nuevo.";
                }
                borradores.remove(chatId);
                try {
                    return enviarLibro(b.titulo, b.isbn, b.seccion, b.dias, autorId);
                } catch (IOException e) {
                    return SIN_CONEXION;
                }
            default:
                borradores.remove(chatId);
                return ayuda();
        }
    }

    // Lista corta "id - nombre" para ayudar en el ultimo paso
    private String listaCortaAutores() {
        try {
            ApiCliente.Respuesta r = api.get("/api/autores");
            if (r.status() != 200) {
                return "";
            }
            StringBuilder sb = new StringBuilder("\nAutores disponibles:\n");
            for (JsonNode a : mapper.readTree(r.cuerpo())) {
                sb.append(a.path("id").asText()).append(" - ").append(a.path("nombre").asText()).append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private String enviarLibro(String titulo, String isbn, String seccion, int dias, int autorId)
            throws IOException {
        ObjectNode json = mapper.createObjectNode();
        json.put("titulo", titulo);
        json.put("isbn", isbn);
        json.put("seccion", seccion);
        json.put("diasAtraso", dias);
        json.put("autorId", autorId);

        ApiCliente.Respuesta r = api.post("/api/libros", mapper.writeValueAsString(json));

        switch (r.status()) {
            case 201:
                JsonNode l = mapper.readTree(r.cuerpo());
                return "Libro registrado con id " + l.path("id").asText() + ".\n"
                        + l.path("titulo").asText() + " - " + l.path("autorNombre").asText()
                        + "\nMulta por dia: " + dinero(l.path("multaPorDia"));
            case 400:
                return "No se pudo registrar: " + mensajeDeError(r.cuerpo());
            case 401:
                return "No autorizado: revisa el usuario y contrasena de credenciales.txt.";
            default:
                return errorServidor(r);
        }
    }

    // ---------- utilidades ----------
    private String mensajeDeError(String cuerpo) {
        try {
            JsonNode n = mapper.readTree(cuerpo);
            StringBuilder sb = new StringBuilder(n.path("message").asText("Datos invalidos"));
            JsonNode errores = n.path("errores");
            Iterator<Map.Entry<String, JsonNode>> it = errores.fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> e = it.next();
                sb.append("\n- ").append(e.getKey()).append(": ").append(e.getValue().asText());
            }
            return sb.toString();
        } catch (Exception e) {
            return "Datos invalidos";
        }
    }

    private String errorServidor(ApiCliente.Respuesta r) {
        return "El servicio respondio con un error (" + r.status() + "). Intenta mas tarde.";
    }

    private String dinero(JsonNode valor) {
        if (valor == null || valor.isNull() || valor.isMissingNode()) {
            return "No disponible";
        }
        return "$" + valor.asInt();
    }

    private Integer entero(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
