package br.ifma.eventos.modelo;
import br.ifma.eventos.excecao.RegraNegocioException;


public class Participante {
    private int id;
    private String nome;
    private String cpf;
    private int idade;
    public Participante(String nome, String cpf, int idade) {
        setNome(nome);
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new RegraNegocioException("O CPF do participante não pode ser vazio.");
        }
        this.cpf = cpf;
        setIdade(idade);
    }

    public Participante(int id, String nome, String cpf, int idade) {
        this(nome, cpf, idade);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new RegraNegocioException("O nome do participante não pode ser vazio.");
        }
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public int getIdade() {
        return idade;
    }

    public void setIdade(int idade) {
        if (idade < 0 || idade > 120) {
            throw new RegraNegocioException("A idade do participante deve ser um valor entre 0 e 120.");
        }
        this.idade = idade;
    }

    @Override 
    public String toString() {
        return nome + " (CPF: " + cpf + ", Idade: " + idade + ")";
    }

    
    


}
