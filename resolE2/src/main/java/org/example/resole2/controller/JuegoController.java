package org.example.resole2.controller;

import org.example.resole2.entity.Juego;
import org.example.resole2.repository.JuegoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/juego")
public class JuegoController {

    final JuegoRepository juegoRepository;

    public JuegoController(JuegoRepository juegoRepository) {
        this.juegoRepository = juegoRepository;
    }

    /* ============== LISTAR JUEGOS ============== */
    @GetMapping({"/lista", ""})
    public List<Juego> listarJuegos() {

        return juegoRepository.findAll();
    }

    /* ============== OBTENER JUEGO POR ID ============== */
    @GetMapping("/{id}")
    public ResponseEntity<HashMap<String, Object>> obtenerJuego(@PathVariable("id") String idStr) {

        HashMap<String, Object> responseJson = new HashMap<>();

        try {
            int id = Integer.parseInt(idStr);     // si no es numérico -> @ExceptionHandler

            Optional<Juego> opt = juegoRepository.findById(id);
            if (opt.isPresent()) {
                responseJson.put("result", "success");
                responseJson.put("data", opt.get());
                return ResponseEntity.ok(responseJson);
            } else {
                responseJson.put("result", "producto no encontrado");
            }


        } catch (NumberFormatException e) {
            responseJson.put("result", "el id debe ser numérico positivo");
        }

        responseJson.put("result", "failure");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseJson);

    }

    /* ============== CREAR JUEGO ============== */
    @PostMapping({"", "/"})
    public ResponseEntity<HashMap<String, Object>> crearJuego(
            @RequestBody Juego juego,
            @RequestParam(value = "fetchId", required = false, defaultValue = "false") boolean fetchId) {

        HashMap<String, Object> rpta = new HashMap<>();

        // Validación mínima
        if (juego.getNombre() == null || juego.getNombre().trim().isEmpty()) {
            rpta.put("result", "error");
            rpta.put("msg", "El nombre del juego es obligatorio");
            return ResponseEntity.badRequest().body(rpta);
        }

        // Forzamos creación
        juego.setId(null);
        juegoRepository.save(juego);

        rpta.put("result", "success");
        rpta.put("msg", "Juego creado correctamente");
        if (fetchId) {
            rpta.put("id", juego.getId());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(rpta);
    }

    /* ============== ACTUALIZAR JUEGO ============== */
    @PutMapping({"", "/"})
    public ResponseEntity<HashMap<String, Object>> actualizarJuego(@RequestBody Juego juego) {

        HashMap<String, Object> rpta = new HashMap<>();

        if (juego.getId() != null && juego.getId() > 0) {

            Optional<Juego> opt = juegoRepository.findById(juego.getId());
            if (opt.isPresent()) {
                // PUT sencillo: reemplaza todo el juego
                juegoRepository.save(juego);
                rpta.put("result", "success");
                rpta.put("msg", "Juego actualizado correctamente");
                return ResponseEntity.ok(rpta);
            } else {
                rpta.put("result", "error");
                rpta.put("msg", "El juego a actualizar no existe");
                return ResponseEntity.badRequest().body(rpta);
            }

        } else {
            rpta.put("result", "error");
            rpta.put("msg", "Debe enviar un ID válido");
            return ResponseEntity.badRequest().body(rpta);
        }
    }

    /* ============== ELIMINAR JUEGO ============== */
    @DeleteMapping("/{id}")
    public ResponseEntity<HashMap<String, Object>> borrarJuego(@PathVariable("id") String idStr) {

        HashMap<String, Object> rpta = new HashMap<>();

        int id = Integer.parseInt(idStr);    // si falla -> handler

        Optional<Juego> opt = juegoRepository.findById(id);
        if (opt.isPresent()) {
            juegoRepository.deleteById(id);
            rpta.put("result", "success");
            rpta.put("msg", "Juego eliminado correctamente");
            return ResponseEntity.ok(rpta);
        } else {
            rpta.put("result", "error");
            rpta.put("msg", "El juego con ID " + id + " no existe");
            return ResponseEntity.badRequest().body(rpta);
        }
    }

    /* ============== EXCEPTION HANDLER ============== */
    @ExceptionHandler(NumberFormatException.class)
    public ResponseEntity<HashMap<String, Object>> manejarNumberFormat(NumberFormatException ex) {

        HashMap<String, Object> rpta = new HashMap<>();
        rpta.put("result", "error");
        rpta.put("msg", "El ID debe ser numérico");

        return ResponseEntity.badRequest().body(rpta);
    }
}
