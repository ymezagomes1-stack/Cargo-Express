package com.example.guias.controller;

import com.example.guias.model.Guia;
import com.example.guias.model.Usuario;
import com.example.guias.service.GuiaService;
import com.example.guias.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reparto")
public class RepartidorController {

    @Autowired
    private GuiaService guiaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("")
    public String index(Model model, Authentication auth) {
        String username = auth.getName();
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);

        if (usuarioOpt.isPresent()) {
            Usuario currentUser = usuarioOpt.get();
            // Solo mostrar lo que está en proceso y asignado al repartidor actual
            List<Guia> pendientes = guiaService.obtenerPorRepartidorAsignado(currentUser);
            
            model.addAttribute("guias", pendientes);
        } else {
            model.addAttribute("guias", List.of());
        }
        return "reparto";
    }

    @GetMapping("/mapa/{id}")
    public String verMapa(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Guia> guiaOpt = guiaService.buscarPorId(id);
        if (guiaOpt.isPresent()) {
            model.addAttribute("guia", guiaOpt.get());
            return "reparto-mapa";
        }
        redirectAttributes.addFlashAttribute("error", "Guía no encontrada.");
        return "redirect:/reparto";
    }

    @PostMapping("/actualizar-estado")
    @ResponseBody
    public String actualizarEstado(@RequestParam Long id, @RequestParam String estado, Authentication auth) {
        Optional<Guia> guiaOpt = guiaService.buscarPorId(id);
        if (guiaOpt.isPresent()) {
            Guia guia = guiaOpt.get();
            guia.setEstado(estado);
            guia.setModificadoPor(auth.getName() + " (REPARTIDOR)");
            guiaService.guardarGuia(guia);
            return "OK";
        }
        return "ERROR";
    }

    @PostMapping("/finalizar-entrega")
    public String finalizarEntrega(@RequestParam Long guiaId, 
                                   @RequestParam String firma, 
                                   @RequestParam String notas,
                                   Authentication auth, RedirectAttributes redirectAttributes) {
        
        try {
            Optional<Guia> guiaOpt = guiaService.buscarPorId(guiaId);
            if (guiaOpt.isPresent()) {
                Guia guia = guiaOpt.get();
                
                // Validación de seguridad básica
                if (firma == null || firma.trim().isEmpty() || firma.length() < 100) {
                    redirectAttributes.addFlashAttribute("error", "⚠️ La firma es obligatoria para finalizar la entrega.");
                    return "redirect:/reparto";
                }

                guia.setEstado("Entregado");
                guia.setFirmaEntrega(firma);
                guia.setNotasEntrega(notas);
                guia.setFechaEntrega(LocalDateTime.now());
                
                String modifierName = (auth != null) ? auth.getName() : "SISTEMA";
                guia.setModificadoPor(modifierName + " (REPARTIDOR)");
                
                guiaService.guardarGuia(guia);
                redirectAttributes.addFlashAttribute("mensaje", "✅ Entrega de la guía #" + guiaId + " confirmada exitosamente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "❌ Error: La guía #" + guiaId + " no existe en el sistema.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "❌ Error crítico al guardar la firma: " + e.getMessage());
        }
        
        return "redirect:/reparto";
    }

}
