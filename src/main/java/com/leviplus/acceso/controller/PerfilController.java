package com.leviplus.acceso.controller;

import com.leviplus.acceso.model.Usuario;
import com.leviplus.acceso.service.UsuarioService;
import com.leviplus.common.ReglaDeNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Perfil propio: cualquier usuario con sesión cambia su nombre, su nombre de usuario y su contraseña. */
@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioService servicio;

    public PerfilController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public String ver(Authentication autenticacion, Model modelo) {
        Usuario usuario = servicio.obtenerPorNombreUsuario(autenticacion.getName());
        PerfilForm form = new PerfilForm();
        form.setNombreCompleto(usuario.getNombreCompleto());
        form.setNombreUsuario(usuario.getNombreUsuario());
        modelo.addAttribute("perfilForm", form);
        modelo.addAttribute("cambioContrasenaForm", new CambioContrasenaForm());
        return "acceso/perfil";
    }

    @PostMapping("/datos")
    public String guardarDatos(@Valid PerfilForm perfilForm, BindingResult errores, Authentication autenticacion,
                               HttpServletRequest peticion, Model modelo, RedirectAttributes aviso) {
        if (!errores.hasErrors()) {
            try {
                boolean cambioUsuario = servicio.actualizarPerfil(autenticacion.getName(),
                        perfilForm.getNombreCompleto(), perfilForm.getNombreUsuario());
                if (cambioUsuario) {
                    // La sesión guarda el nombre de usuario anterior: se cierra para que ingrese con el nuevo.
                    HttpSession sesion = peticion.getSession(false);
                    if (sesion != null) {
                        sesion.invalidate();
                    }
                    return "redirect:/login?usuarioCambiado";
                }
                aviso.addFlashAttribute("ok", "Datos actualizados correctamente");
                return "redirect:/perfil";
            } catch (ReglaDeNegocioException e) {
                errores.reject("negocio", e.getMessage());
            }
        }
        modelo.addAttribute("cambioContrasenaForm", new CambioContrasenaForm());
        return "acceso/perfil";
    }

    @PostMapping("/contrasena")
    public String cambiarContrasena(@Valid CambioContrasenaForm cambioContrasenaForm, BindingResult errores,
                                    Authentication autenticacion, Model modelo, RedirectAttributes aviso) {
        if (!errores.hasErrors()) {
            try {
                servicio.cambiarContrasena(autenticacion.getName(), cambioContrasenaForm.getContrasenaActual(),
                        cambioContrasenaForm.getContrasenaNueva(), cambioContrasenaForm.getConfirmacion());
                aviso.addFlashAttribute("ok", "Contraseña actualizada correctamente");
                return "redirect:/perfil";
            } catch (ReglaDeNegocioException e) {
                errores.reject("negocio", e.getMessage());
            }
        }
        PerfilForm form = new PerfilForm();
        Usuario usuario = servicio.obtenerPorNombreUsuario(autenticacion.getName());
        form.setNombreCompleto(usuario.getNombreCompleto());
        form.setNombreUsuario(usuario.getNombreUsuario());
        modelo.addAttribute("perfilForm", form);
        return "acceso/perfil";
    }
}
