package com.uptc.scrsds.reportes.dto;

public class ReportesDtos {
    public static class ConteoPorEstado {
        private String estado;
        private long total;
        public ConteoPorEstado(String estado, long total) { this.estado = estado; this.total = total; }
        public String getEstado() { return estado; }
        public long getTotal() { return total; }
    }

    public static class ConteoPorMes {
        private int anio;
        private int mes;
        private long total;
        public ConteoPorMes(int anio, int mes, long total) { this.anio = anio; this.mes = mes; this.total = total; }
        public int getAnio() { return anio; }
        public int getMes() { return mes; }
        public long getTotal() { return total; }
    }
}


