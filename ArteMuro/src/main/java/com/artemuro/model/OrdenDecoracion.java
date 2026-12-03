package com.artemuro.model;

import com.artemuro.exception.ValidacionException;

public abstract class OrdenDecoracion {
    private final String codigo;
    private String descripcion;
    private int cantidadSectores;
    private String estado;
    private Cliente cliente;

    public OrdenDecoracion(String codigo, String descripcion, int cantidadSectores, String estado, Cliente cliente)
            throws ValidacionException {
        if (codigo == null || !codigo.matches("^MUR-\\d{4}$")) {
            throw new ValidacionException("El código de solicitud debe tener el formato MUR-0001.");
        }
        this.codigo = codigo;
        setDescripcion(descripcion);
        setCantidadSectores(cantidadSectores);
        setEstado(estado == null || estado.isBlank() ? "Pendiente" : estado);
        setCliente(cliente);
    }

    public String getCodigo() { return codigo; }

    public String getDescripcion() { return descripcion; }

    public void setDescripcion(String descripcion) throws ValidacionException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionException("La descripción de la solicitud no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadSectores() { return cantidadSectores; }

    public void setCantidadSectores(int cantidadSectores) throws ValidacionException {
        if (cantidadSectores < 1 || cantidadSectores > 100) {
            throw new ValidacionException("La cantidad de sectores debe estar entre 1 y 100.");
        }
        this.cantidadSectores = cantidadSectores;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) throws ValidacionException {
        if (estado == null || (!estado.equals("Pendiente") && !estado.equals("En proceso") && !estado.equals("Finalizada"))) {
            throw new ValidacionException("Estado inválido. Debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Toda solicitud debe estar asociada a un cliente.");
        }
        this.cliente = cliente;
    }

    public abstract int calcularValor();
}