package com.artemuro;

import com.artemuro.model.*;

public class Main {
    public static void main(String[] args) {
        try {
            Cliente c = new Cliente("ENT-0001", "Constructora Andina", "contacto@andina.cl");

            OrdenDecoracion o1 = new Pintura("MUR-0001", "Muro fachada norte", 2, "Pendiente", c, 10, "rugosa");
            OrdenDecoracion o2 = new Vinilo("MUR-0002", "Vitrina acceso principal", 3, "Pendiente", c, "PVC", "brillante");

            System.out.println(((Resumible) o1).obtenerResumen());
            System.out.println(((Resumible) o2).obtenerResumen());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}