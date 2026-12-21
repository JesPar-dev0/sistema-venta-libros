package me.Model.usuario;

public class BilleteraDigital extends MetodoPago {
    private String numeroTelefonoEnmascarado;
    private boolean planActivo;

    public BilleteraDigital() {
        super();
        this.planActivo = true;
    }

    public BilleteraDigital(int id, String titular, String proveedor, Usuario usuario, String alias,
                            String numeroTelefonoEnmascarado) {
        super(id, titular, proveedor, usuario, alias);
        this.numeroTelefonoEnmascarado = numeroTelefonoEnmascarado;
        this.planActivo = true;
    }

    public String getNumeroTelefonoEnmascarado() { return numeroTelefonoEnmascarado; }
    public boolean isPlanActivo() { return planActivo; }

    public void setNumeroTelefonoEnmascarado(String numeroTelefonoEnmascarado) {
        this.numeroTelefonoEnmascarado = numeroTelefonoEnmascarado;
    }
    public void setPlanActivo(boolean planActivo) { this.planActivo = planActivo; }

    @Override
    public boolean validarEstado() {
        return planActivo && super.activo;
    }
}
