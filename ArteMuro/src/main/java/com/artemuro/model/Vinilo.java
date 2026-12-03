package com.artemuro.model;

import com.artemuro.exception.ValidacionException;

public class Vinilo extends OrdenDecoracion implements Resumible {
    private String material;
    private String acabado;

    public Vinilo(String codigo, String descripcion, int cantidadSectores, String estado,
                  Cliente cliente, String material, String acabado) throws ValidacionException {
        super(codigo, descripcion, cantidadSectores, estado, cliente);
        setMaterial(material);
        setAcabado(acabado);
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) throws ValidacionException {
        if (material == null) {
            throw new ValidacionException("El material del vinilo es obligatorio.");
        }
        String mat = material.trim();
        if (!mat.equalsIgnoreCase("papel") && !mat.equalsIgnoreCase("PVC")) {
            throw new ValidacionException("El material del vinilo debe ser 'papel' o 'PVC'.");
        }
        this.material = mat.equalsIgnoreCase("PVC") ? "PVC" : "papel";
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) throws ValidacionException {
        if (acabado == null) {
            throw new ValidacionException("El acabado del vinilo es obligatorio.");
        }
        String acab = acabado.trim().toLowerCase();
        if (!acab.equals("mate") && !acab.equals("brillante")) {
            throw new ValidacionException("El acabado del vinilo debe ser 'mate' o 'brillante'.");
        }
        this.acabado = acab;
    }

    @Override
    public int calcularValor() {
        int tarifa = "PVC".equals(material) ? 3500 : 2000;
        int total = tarifa * getCantidadSectores();
        if ("brillante".equals(acabado)) {
            total += 1500;
        }
        return total;
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] Vinilo (%s) - %s / %s | Sectores: %d | Cliente: %s | Total: $%,d",
                        getCodigo(), getEstado(), material, acabado,
                        getCantidadSectores(), getCliente().getNombre(), calcularValor())
                .replace(',', '.');
    }
}