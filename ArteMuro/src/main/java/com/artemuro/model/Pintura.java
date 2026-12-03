package com.artemuro.model;

import com.artemuro.exception.ValidacionException;

public class Pintura extends OrdenDecoracion implements Resumible {
    private int metrosCuadrados;
    private String tipoSuperficie;

    public Pintura(String codigo, String descripcion, int cantidadSectores, String estado,
                   Cliente cliente, int metrosCuadrados, String tipoSuperficie) throws ValidacionException {
        super(codigo, descripcion, cantidadSectores, estado, cliente);
        setMetrosCuadrados(metrosCuadrados);
        setTipoSuperficie(tipoSuperficie);
    }

    public int getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(int metrosCuadrados) throws ValidacionException {
        if (metrosCuadrados < 1 || metrosCuadrados > 500) {
            throw new ValidacionException("Los metros cuadrados deben estar entre 1 y 500.");
        }
        this.metrosCuadrados = metrosCuadrados;
    }

    public String getTipoSuperficie() {
        return tipoSuperficie;
    }

    public void setTipoSuperficie(String tipoSuperficie) throws ValidacionException {
        if (tipoSuperficie == null) {
            throw new ValidacionException("El tipo de superficie es obligatorio.");
        }
        String sup = tipoSuperficie.trim().toLowerCase();
        if (!sup.equals("lisa") && !sup.equals("rugosa")) {
            throw new ValidacionException("El tipo de superficie debe ser 'lisa' o 'rugosa'.");
        }
        this.tipoSuperficie = sup;
    }

    @Override
    public int calcularValor() {
        int base = 250 * metrosCuadrados;
        if ("rugosa".equals(tipoSuperficie)) {
            return (int) Math.round(base * 1.20);
        }
        return base;
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] Pintura (%s) - %d m² (%s) | Sectores: %d | Cliente: %s | Total: $%,d",
                        getCodigo(), getEstado(), metrosCuadrados, tipoSuperficie,
                        getCantidadSectores(), getCliente().getNombre(), calcularValor())
                .replace(',', '.');
    }
}