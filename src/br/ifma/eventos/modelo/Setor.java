package br.ifma.eventos.modelo;
import br.ifma.eventos.excecao.RegraNegocioException;

public class Setor {
    
    private int id;
    private String nome;
    private int capacidade;
    private double adicionalPreco;
    
    public Setor(String nome, int capacidade, double adicionalPreco) {
        setNome(nome);
        setCapacidade(capacidade);
        setAdicionalPreco(adicionalPreco);
    }

    public Setor(int id, String nome, int capacidade, double adicionalPreco) {
        this.id = id;
        setNome(nome);
        setCapacidade(capacidade);
        setAdicionalPreco(adicionalPreco);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public double getAdicionalPreco() {
        return adicionalPreco;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new RegraNegocioException("O nome do setor não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public void setCapacidade(int capacidade) {
        if (capacidade <= 0) {
            throw new RegraNegocioException("A capacidade do setor deve ser um valor positivo.");
        }
        this.capacidade = capacidade;
    }

    public void setAdicionalPreco(double adicionalPreco) {
        if (adicionalPreco < 0) {
            throw new RegraNegocioException("O adicional de preço do setor não pode ser um valor negativo.");
        }
        this.adicionalPreco = adicionalPreco;
    }

    @Override 
    public String toString() {
        return "nome: " + nome + ", adicionalPreco: " + adicionalPreco ;
    }

}
