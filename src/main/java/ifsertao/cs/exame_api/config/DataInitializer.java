package ifsertao.cs.exame_api.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import ifsertao.cs.exame_api.model.Administrador;
import ifsertao.cs.exame_api.repository.AdministradorRepository;

@Configuration 
public class DataInitializer implements CommandLineRunner {
    
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AdministradorRepository administradorRepository, PasswordEncoder passwordEncoder){
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (administradorRepository.count() == 0){
            Administrador admin = new Administrador();
            admin.setNome("Administrador Padrão");
            admin.setCpf("00000000000");
            admin.setEmail("admin@exame.com");
            admin.setSenha(passwordEncoder.encode("admin123"));
            admin.setAtivo(true);

            administradorRepository.save(admin);
            System.out.println(">>> Administrador padrão criado: admin@exame.com / admin123");
        }
    }

    
}
