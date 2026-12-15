package cl.duoc.sneakerlab.model;

import java.util.Arrays;
import java.util.List;

public class LimpiezaProfunda extends Calzado {
    public static final List<String> MATERIALES_VALIDOS = Arrays.asList("Tela", "Cuero", "Gamuza");
    public static final List<String> NIVELES_VALIDOS = Arrays.asList("Leve", "Medio", "Crítico");

    private String material;
    private String nivelSuciedad;

    public LimpiezaProfunda(String codigoOrden, Cliente cliente, String marca, String modelo, int talla, String color, String estado,
                            String material, String nivelSuciedad) throws NegocioException {
        super(codigoOrden, cliente, marca, modelo, talla, color, estado);
        setMaterial(material);
        setNivelSuciedad(nivelSuciedad);
    }

    @Override
    public double calcularCostoBase() {
        double total = 12000;
        if ("Gamuza".equalsIgnoreCase(material)) {
            total += 4000;
        }
        if ("Crítico".equalsIgnoreCase(nivelSuciedad)) {
            total += 3000;
        }
        return total;
    }

    @Override
    public String getTipoServicio() {
        return "Limpieza Profunda";
    }

    @Override
    public String generarTicketGarantia() {
        int dias = "Gamuza".equalsIgnoreCase(material) ? 15 : 30;
        return "=== TICKET DE GARANTÍA SNEAKERLAB ===\n"
             + "Orden: " + getCodigoOrden() + " | Servicio: Limpieza Profunda\n"
             + "Calzado: " + getMarca() + " " + getModelo() + " (Material: " + material + ")\n"
             + "Garantía válida por: " + dias + " días.\n"
             + "Cuidados: No lavar en lavadora, secar a la sombra y usar impermeabilizante neutro.";
    }

    public String getMaterial() { return material; }

    public void setMaterial(String material) throws NegocioException {
        if (material == null || !MATERIALES_VALIDOS.contains(material)) {
            throw new NegocioException("Seleccione un material válido (Tela, Cuero o Gamuza).");
        }
        this.material = material;
    }

    public String getNivelSuciedad() { return nivelSuciedad; }

    public void setNivelSuciedad(String nivelSuciedad) throws NegocioException {
        if (nivelSuciedad == null || !NIVELES_VALIDOS.contains(nivelSuciedad)) {
            throw new NegocioException("Seleccione un nivel de suciedad válido (Leve, Medio o Crítico).");
        }
        this.nivelSuciedad = nivelSuciedad;
    }
}