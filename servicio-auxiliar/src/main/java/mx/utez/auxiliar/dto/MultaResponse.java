package mx.utez.auxiliar.dto;

// Respuesta del calculo de multa
public class MultaResponse {

    private String seccion;
    private int diasAtraso;
    private int multaPorDia;
    private int multaTotal;

    public MultaResponse(String seccion, int diasAtraso, int multaPorDia, int multaTotal) {
        this.seccion = seccion;
        this.diasAtraso = diasAtraso;
        this.multaPorDia = multaPorDia;
        this.multaTotal = multaTotal;
    }

    public String getSeccion() {
        return seccion;
    }

    public int getDiasAtraso() {
        return diasAtraso;
    }

    public int getMultaPorDia() {
        return multaPorDia;
    }

    public int getMultaTotal() {
        return multaTotal;
    }
}
