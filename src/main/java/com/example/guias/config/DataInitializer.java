package com.example.guias.config;

import com.example.guias.model.Rol;
import com.example.guias.model.Usuario;
import com.example.guias.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initSuperAdmin(UsuarioRepository usuarioRepository, BCryptPasswordEncoder passwordEncoder) {
        return args -> {
            String adminUsername = "admin@saicargo.com";
            

            if (usuarioRepository.findByUsername(adminUsername).isEmpty()) {
                Usuario superAdmin = new Usuario();
                superAdmin.setNombre("Admin Supremo");
                superAdmin.setUsername(adminUsername);
                superAdmin.setEmail(adminUsername);
                // Contraseña por defecto: Admin123!
                superAdmin.setPassword(passwordEncoder.encode("Admin123!"));
                superAdmin.setRol(Rol.ROLE_ADMIN);
                superAdmin.setAprobado(true); // Siempre aprobado
                
                usuarioRepository.save(superAdmin);
                System.out.println("✅ [SISTEMA] Cuenta de Admin Supremo creada exitosamente.");
            } else {
                System.out.println("ℹ️ [SISTEMA] La cuenta de Admin Supremo ya existe.");
            }

            // Crear cuenta de Repartidor de prueba
            String repartidorUser = "repartidor@saicargo.com";
            if (usuarioRepository.findByUsername(repartidorUser).isEmpty()) {
                Usuario repartidor = new Usuario();
                repartidor.setNombre("Repartidor SAI");
                repartidor.setUsername(repartidorUser);
                repartidor.setEmail(repartidorUser);
                repartidor.setPassword(passwordEncoder.encode("Repartidor123!"));
                repartidor.setRol(Rol.ROLE_REPARTIDOR);
                repartidor.setAprobado(true);
                
                usuarioRepository.save(repartidor);
                System.out.println("✅ [SISTEMA] Cuenta de Repartidor de prueba creada.");
            }
        };
    }
}
