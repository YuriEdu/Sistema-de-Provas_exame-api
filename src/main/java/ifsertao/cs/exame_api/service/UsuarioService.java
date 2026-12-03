package ifsertao.cs.exame_api.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ifsertao.cs.exame_api.dto.RegistroUsuarioRequest;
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
    
    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;

    UsuarioService(AlunoRepository alunoRepository, 
                   ProfessorRepository professorRepository, 
                   AdministradorRepository administradorRepository,
                   PasswordEncoder passwordEncoder) {
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario registrarUsuario(RegistroUsuarioRequest request){
        validarEmailECpfUnicos(request.getEmail(), request.getCpf());
        String senhaCriptografada =  passwordEncoder.encode(request.getSenha());

        if ("ALUNO".equalsIgnoreCase(request.getTipo())){
            Aluno aluno = new Aluno();
            preencherDados(aluno, request, senhaCriptografada);
            return alunoRepository.save(aluno);
        } else if ("PROFESSOR".equalsIgnoreCase(request.getTipo())){
            Professor professor = new Professor();
            preencherDados(professor, request, senhaCriptografada);
            professor.setAtivo(false);
            return professorRepository.save(professor);
        }

        throw new IllegalArgumentException("Tipo inválido: " + request.getTipo());
    }

    private void preencherDados(BaseUsuario usuario, RegistroUsuarioRequest request, String senhaCriptografada){
        usuario.setNome(request.getNome());
        usuario.setCpf(request.getCpf());
        usuario.setEmail(request.getEmail());
        usuario.setSenha(senhaCriptografada);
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
