package cl.duoc.sneakerlab.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente() {}

    public Cliente(String rut, String nombreCompleto, String telefono) throws NegocioException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }

    public void setRut(String rut) throws NegocioException {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new NegocioException("El RUT debe tener formato válido (ej: 12345678-9).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) throws NegocioException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new NegocioException("El nombre completo del cliente es obligatorio (mínimo 3 caracteres).");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) throws NegocioException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new NegocioException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}