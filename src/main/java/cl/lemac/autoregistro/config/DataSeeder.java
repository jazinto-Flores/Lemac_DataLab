package cl.lemac.autoregistro.config;

import cl.lemac.autoregistro.model.CatalogoAmbito;
import cl.lemac.autoregistro.model.Usuario;
import cl.lemac.autoregistro.repo.CatalogoAmbitoRepository;
import cl.lemac.autoregistro.repo.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final CatalogoAmbitoRepository catalogoRepo;
    private final PasswordEncoder encoder;

    @Value("${app.seed.admin.email}")
    private String adminEmail;

    @Value("${app.seed.admin.password}")
    private String adminPassword;

    public DataSeeder(UsuarioRepository usuarioRepo, CatalogoAmbitoRepository catalogoRepo, PasswordEncoder encoder) {
        this.usuarioRepo = usuarioRepo;
        this.catalogoRepo = catalogoRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepo.findByEmailIgnoreCase(adminEmail).isEmpty()) {
            Usuario admin = new Usuario();
            admin.nombre = "Administrador Lemac DataLab";
            admin.email = adminEmail.toLowerCase();
            admin.passwordHash = encoder.encode(adminPassword);
            admin.rol = "ADMIN";
            usuarioRepo.save(admin);
        }

        if (usuarioRepo.findByEmailIgnoreCase("demo@lemac.test").isEmpty()) {
            Usuario demo = new Usuario();
            demo.nombre = "Usuario Demo";
            demo.email = "demo@lemac.test";
            demo.passwordHash = encoder.encode("Demo1234!");
            demo.rol = "USUARIO";
            usuarioRepo.save(demo);
        }

        if (catalogoRepo.count() == 0) {
            guardarAmbito("NEURODESARROLLO",
                List.of("Sobrecarga sensorial", "Dificultad para organizarme", "Distracción", "Rutina cumplida", "Autorregulación lograda", "Otro (especificar)"),
                List.of());

            guardarAmbito("DBT",
                List.of("Tristeza", "Ansiedad", "Enojo", "Vergüenza", "Soledad", "Alegría", "Otro (especificar)"),
                List.of("Mindfulness", "Tolerancia al malestar", "Regulación emocional", "Efectividad interpersonal", "Otro (especificar)"));

            guardarAmbito("ADICCIONES",
                List.of("Estrés", "Ambiente social", "Aburrimiento", "Emoción intensa", "Cansancio", "Otro (especificar)"),
                List.of("Salir a caminar", "Llamar a alguien de confianza", "Respiración consciente", "Actividad distractora", "Otro (especificar)"));
        }
    }

    private void guardarAmbito(String ambito, List<String> opciones, List<String> acciones) {
        CatalogoAmbito c = new CatalogoAmbito();
        c.ambito = ambito;
        c.opciones = opciones;
        c.acciones = acciones;
        catalogoRepo.save(c);
    }
}
