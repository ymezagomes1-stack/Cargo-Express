package com.example.guias.service;

import com.example.guias.model.Guia;
import org.springframework.stereotype.Service;

@Service
public class PriceCalculatorService {

    
    private static final double TARIFA_BASE_FIJA = 12500.0; 
    private static final double PRECIO_POR_KG = 3500.0; 
    private static final double SEGURO_PORCENTAJE = 0.02; 
    private static final double RECARGO_ZONA_DIFÍCIL = 15000.0; 

    public double calcularPrecio(Guia guia) {
        double precio = TARIFA_BASE_FIJA;

        // Peso Volumétrico vs Físico
        double pesoVolumetrico = (guia.getAnchoCm() * guia.getAlturaCm() * 20.0) / 4000.0;
        double pesoCobrar = Math.max(guia.getPesoKg(), pesoVolumetrico);
        
        precio += pesoCobrar * PRECIO_POR_KG;
        precio += guia.getValorDeclarado() * SEGURO_PORCENTAJE;

        if (esRutaEspecial(guia.getCiudadOrigen(), guia.getCiudadDestino())) {
            precio += RECARGO_ZONA_DIFÍCIL;
        }

        return Math.round(precio);
    }

    private boolean esRutaEspecial(String origen, String destino) {
        // Ejemplo de rutas que podrían tener recargo (ciudades apartadas)
        String[] apartadas = {"Leticia", "Quibdó", "Puerto Carreño", "Mitú", "Inírida"};
        for (String ciudad : apartadas) {
            if (ciudad.equalsIgnoreCase(origen) || ciudad.equalsIgnoreCase(destino)) {
                return true;
            }
        }
        return false;
    }
}