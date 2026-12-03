package com.artemuro.model;

import com.artemuro.exception.ValidacionException;

public class Cliente {
    private String codigo;
    private String nombre;
    private String correo;

    public Cliente(String codigo, String nombre, String correo) throws ValidacionException {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.matches("^ENT-\\d{4}$")) {
            throw new ValidacionException("El código de cliente debe tener el formato ENT-0001.");
        }
        this.codigo = codigo;
    }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre del cliente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() { return correo; }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidacionException("El correo del cliente debe tener un formato válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
}