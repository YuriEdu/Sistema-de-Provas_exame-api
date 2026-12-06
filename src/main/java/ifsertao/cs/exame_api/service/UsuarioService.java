package ifsertao.cs.exame_api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ifsertao.cs.exame_api.controller.UsuarioController.AtualizarUsuarioRequest;
import ifsertao.cs.exame_api.controller.UsuarioController.ResponseUsuario;
import ifsertao.cs.exame_api.dto.RegistroUsuarioRequest;
import ifsertao.cs.exame_api.factory.AbstractUsuarioFactory;
import ifsertao.cs.exame_api.model.Administrador;
import ifsertao.cs.exame_api.model.Aluno;
import ifsertao.cs.exame_api.model.BaseUsuario;
import ifsertao.cs.exame_api.model.Professor;
import ifsertao.cs.exame_api.model.Usuario;
import ifsertao.cs.exame_api.repository.AdministradorRepository;
import ifsertao.cs.exame_api.repository.AlunoRepository;
import ifsertao.cs.exame_api.repository.ProfessorRepository;

@Service 
public class UsuarioService {
    
    private final Map<String, AbstractUsuarioFactory> factories;
    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;

    UsuarioService(List<AbstractUsuarioFactory> factoriesList,
                   AlunoRepository alunoRepository, 
                   ProfessorRepository professorRepository, 
                   AdministradorRepository administradorRepository,
                   PasswordEncoder passwordEncoder) {
        this.factories = factoriesList.stream()
                    .collect(Collectors.toMap(
                        c -> c.getTipoSuportado().toUpperCase(),
                        Function.identity()
                    ));
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario registrarUsuario(RegistroUsuarioRequest request){
        validarEmailECpfUnicos(request.getEmail(), request.getCpf());
        
        String tipo = request.getTipo() != null ? request.getTipo().toUpperCase() : "";
        AbstractUsuarioFactory factory = factories.get(tipo);

        if (factory == null){
            throw new IllegalArgumentException("Tipo inválido: " + request.getTipo());
        }

        String senhaCriptografada = passwordEncoder.encode(request.getSenha());
        return factory.registrar(request, senhaCriptografada);
    }

    public List<ResponseUsuario> listarTodos(){
        List<ResponseUsuario> resultado = new ArrayList<>();

        administradorRepository.findAll().stream()
                .map(ResponseUsuario::from)
                .forEach(resultado::add);
        
        professorRepository.findAll().stream()
                .map(ResponseUsuario::from)
                .forEach(resultado::add);

        alunoRepository.findAll().stream()
                .map(ResponseUsuario::from)
                .forEach(resultado::add);
        
        return resultado;
    }

    @Transactional
    public void removerUsuario(Long id){
        BaseUsuario usuario = buscarPorId(id);
        String tipo = usuario.getTipo();

        if (tipo == "ALUNO"){
            alunoRepository.deleteById(usuario.getId());
        } else if (tipo == "PROFESSOR"){
            professorRepository.deleteById(usuario.getId());
        } else if (tipo == "ADMINISTRADOR"){
            administradorRepository.deleteById(usuario.getId());
        }
    }

    @Transactional
    public ResponseUsuario atualizarUsuario(String emailUsuarioLogado, AtualizarUsuarioRequest request){
        BaseUsuario usuario = buscarPorEmail(emailUsuarioLogado);

        usuario.setNome(request.nome());
        usuario.setEmail(request.email());

        return new ResponseUsuario(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getTipo(),
            usuario.isAtivo()
        );
    }

    @Transactional
    public void alterarSenha(String emailUsuarioLogado, String senhaAtual, String novaSenha){
        BaseUsuario usuario = buscarPorEmail(emailUsuarioLogado);

        if(!passwordEncoder.matches(senhaAtual, usuario.getSenha())){
            throw new IllegalArgumentException("Senha atual incorreta");
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        salvarBaseUsuario(usuario);
    }

    @Transactional 
    public void aprovarProfessor(Long professorId){
        Professor professor = (Professor) professorRepository.findById(professorId)
                .orElseThrow(() -> new RuntimeException("Professor não encontrado"));
        
        professor.setAtivo(true);
        professorRepository.save(professor);
    }

    public BaseUsuario buscarPorEmail(String email){
        return alunoRepository.findByEmail(email).map(u -> (BaseUsuario) u)
                .or(() -> professorRepository.findByEmail(email).map(u -> (BaseUsuario) u))
                .or(() -> administradorRepository.findByEmail(email).map(u -> (BaseUsuario) u))
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public BaseUsuario buscarPorId(Long id){
        return alunoRepository.findById(id).map(u -> (BaseUsuario) u)
                .or(() -> professorRepository.findById(id).map(u -> (BaseUsuario) u))
                .or(() -> administradorRepository.findById(id).map(u -> (BaseUsuario) u))
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    @Transactional
    private void salvarBaseUsuario(BaseUsuario usuario){
        if (usuario instanceof Aluno aluno){
            alunoRepository.save(aluno);
        } else if (usuario instanceof Professor professor){
            professorRepository.save(professor);
        } else if (usuario instanceof Administrador admin){
            administradorRepository.save(admin);
        }
    }

    private void validarEmailECpfUnicos(String email, String cpf){
        boolean emailExiste = alunoRepository.existsByEmail(email)
                            || professorRepository.existsByEmail(email)
                            || administradorRepository.existsByEmail(email);
        if (emailExiste){
            throw new IllegalArgumentException("E-mail já cadastrado no sistema.");
        }
        
        boolean cpfExiste = alunoRepository.existsByCpf(cpf)
                            || professorRepository.existsByCpf(cpf)
                            || administradorRepository.existsByCpf(cpf);
        if (cpfExiste){
            throw new IllegalArgumentException("CPF já cadastrado no sistema.");
        }
    }
}
