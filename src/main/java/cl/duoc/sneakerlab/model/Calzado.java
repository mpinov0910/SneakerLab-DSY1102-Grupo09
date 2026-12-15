package cl.duoc.sneakerlab.model;

import java.util.Arrays;
import java.util.List;

public abstract class Calzado implements Garantizable {
    public static final List<String> ESTADOS_VALIDOS = Arrays.asList("Recibido", "En proceso", "Listo", "Entregado");
    public static final List<String> COLORES_VALIDOS = Arrays.asList("Blanco", "Negro", "Rojo", "Azul", "Gris", "Multicolor", "Otro");

    private String codigoOrden;
    private Cliente cliente;
    private String marca;
    private String modelo;
    private int talla;
    private String color;
    private String estado;
    private boolean descuentoAplicado;

    public Calzado(String codigoOrden, Cliente cliente, String marca, String modelo, int talla, String color, String estado) throws NegocioException {
        setCodigoOrden(codigoOrden);
        setCliente(cliente);
        setMarca(marca);
        setModelo(modelo);
        setTalla(talla);
        setColor(color);
        setEstado(estado == null || estado.isEmpty() ? "Recibido" : estado);
        this.descuentoAplicado = false;
    }

    public void aplicarDescuento() {
        this.descuentoAplicado = true;
    }

    public void aplicarDescuento(boolean estadoDescuento) {
        this.descuentoAplicado = estadoDescuento;
    }

    public abstract double calcularCostoBase();
    public abstract String getTipoServicio();

    public double calcularCostoFinal() {
        double base = calcularCostoBase();
        return descuentoAplicado ? base * 0.90 : base;
    }

    public String getCodigoOrden() { return codigoOrden; }

    public void setCodigoOrden(String codigoOrden) throws NegocioException {
        if (codigoOrden == null || !codigoOrden.trim().matches("^SNK-\\d{4}$")) {
            throw new NegocioException("El código debe tener el formato SNK- seguido de 4 dígitos (ej: SNK-0142).");
        }
        this.codigoOrden = codigoOrden.trim().toUpperCase();
    }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) throws NegocioException {
        if (cliente == null) {
            throw new NegocioException("Debe asociar un cliente válido al calzado.");
        }
        this.cliente = cliente;
    }

    public String getMarca() { return marca; }

    public void setMarca(String marca) throws NegocioException {
        if (marca == null || marca.trim().isEmpty()) {
            throw new NegocioException("La marca del calzado es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() { return modelo; }

    public void setModelo(String modelo) throws NegocioException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new NegocioException("El modelo del calzado es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getTalla() { return talla; }

    public void setTalla(int talla) throws NegocioException {
        if (talla < 34 || talla > 48) {
            throw new NegocioException("La talla debe estar entre 34 y 48.");
        }
        this.talla = talla;
    }

    public String getColor() { return color; }

    public void setColor(String color) throws NegocioException {
        if (color == null || !COLORES_VALIDOS.contains(color)) {
            throw new NegocioException("Debe seleccionar un color válido de la lista.");
        }
        this.color = color;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) throws NegocioException {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new NegocioException("Estado inválido. Valores permitidos: Recibido, En proceso, Listo, Entregado.");
        }
        this.estado = estado;
    }

    public boolean isDescuentoAplicado() { return descuentoAplicado; }

    public String getClienteInfo() {
        return cliente.getRut() + " (" + cliente.getNombreCompleto() + ")";
    }

    public String getCostoFormateado() {
        String sufijo = descuentoAplicado ? " (-10% R4)" : "";
        return String.format("$%,.0f%s", calcularCostoFinal(), sufijo);
    }
}