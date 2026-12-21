//package me.Service.sugerencia;
//
//public class GestorSugerencias {
//    private int maximoLibrosSugeridos;
//    private Sugerencia tipoSugerencia;
//
//    public GestorSugerencias(int maximoLibrosSugeridos, TipoSugerencia tipo) {
//        this.maximoLibrosSugeridos = maximoLibrosSugeridos;
//        switch (tipo) {
//            case GLOBAL:
//                this.tipoSugerencia = new SugerenciaGlobal();
//                break;
//            case POR_LIBRO:
//                this.tipoSugerencia = new SugerenciaPorLibro();
//                break;
//            case POR_CARRITO:
//                this.tipoSugerencia = new SugerenciaPorCarrito();
//                break;
//            case POR_HISTORIAL:
//                this.tipoSugerencia = new SugerenciaPorHistorial();
//                break;
//        }
//    }
//
//    public int getMaximoLibrosSugeridos() {
//        return maximoLibrosSugeridos;
//    }
//
//    public void setMaximoLibrosSugeridos(int maximoLibrosSugeridos) {
//        this.maximoLibrosSugeridos = maximoLibrosSugeridos;
//    }
//
//    public Sugerencia getTipoSugerencia() {
//        return tipoSugerencia;
//    }
//
//    public void setTipoSugerencia(Sugerencia tipoSugerencia) {
//        this.tipoSugerencia = tipoSugerencia;
//    }
//}
