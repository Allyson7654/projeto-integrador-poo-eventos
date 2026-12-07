package br.ifma.eventos.visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import br.ifma.eventos.excecao.PersistenciaException;
import br.ifma.eventos.excecao.RegraNegocioException;
import br.ifma.eventos.modelo.Local;
import br.ifma.eventos.modelo.Setor;
import br.ifma.eventos.servico.AgendaCulturalService;

public class PainelLocais extends JPanel {

    private  final AgendaCulturalService service;

    private final JTextField txtNomeLocal = new JTextField();
    private final JTextField txtEndereco = new JTextField();
    private final JTextField txtCapacidadeTotal = new JTextField();

    private final JTextField txtNomeSetor = new JTextField();
    private final JTextField txtCapSetor = new JTextField();
    private final JTextField txtAdicionalSetor = new JTextField("0.0");

    private final JLabel lblSetoresTemp = new JLabel("Setores pendentes: nenhum");
    private final JTextArea areaLocais = new JTextArea();

    private final List<Setor> setoresTemporarios = new ArrayList<>();

    public PainelLocais(AgendaCulturalService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel painelSuperior = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel formLocal = new JPanel(new GridLayout(4, 2, 5, 5));
        formLocal.setBorder(BorderFactory.createTitledBorder("Novo Local"));
        formLocal.add(new JLabel("Nome do Local:"));
        formLocal.add(txtNomeLocal);
        formLocal.add(new JLabel("Endereço:"));
        formLocal.add(txtEndereco);
        formLocal.add(new JLabel("Capacidade Total:"));
        formLocal.add(txtCapacidadeTotal);

        JButton btnSalvarLocal = new JButton("Salvar Local");
        JButton btnLimpar = new JButton("Limpar");
        formLocal.add(btnSalvarLocal);
        formLocal.add(btnLimpar);

         JPanel formSetor = new JPanel(new GridLayout(4, 2, 5, 5));
         formSetor.setBorder(BorderFactory.createTitledBorder("Adicionar Setores ao Local (Opcional)"));
         formSetor.add(new JLabel("Nome do Setor:"));
         formSetor.add(txtNomeSetor);
         formSetor.add(new JLabel("Capacidade do Setor:"));
         formSetor.add(txtCapSetor);
         formSetor.add(new JLabel("Adicional de Preço (R$):"));
         formSetor.add(txtAdicionalSetor);

         JButton btnAddSetor = new JButton("Adicionar Setor");
         JButton btnLimparSetores = new JButton("Limpar Setores");
         formSetor.add(btnAddSetor);
         formSetor.add(btnLimparSetores);

         painelSuperior.add(formLocal);
         painelSuperior.add(formSetor);

         JPanel barraInfo = new JPanel(new FlowLayout(FlowLayout.LEFT));
         barraInfo.add(lblSetoresTemp);

        JPanel topoCompleto = new JPanel(new BorderLayout(5, 5));
        topoCompleto.add(painelSuperior, BorderLayout.CENTER);
        topoCompleto.add(barraInfo, BorderLayout.SOUTH);

        add(topoCompleto, BorderLayout.NORTH);

        areaLocais.setEditable(false);
        areaLocais.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(areaLocais);
        scroll.setBorder(BorderFactory.createTitledBorder("Locais Cadastrados no Banco"));
        add(scroll, BorderLayout.CENTER);

        btnAddSetor.addActionListener(e -> adicionarSetorTemporario());
        btnLimparSetores.addActionListener(e -> {
            setoresTemporarios.clear();
            atualizarLabelSetores();
        });
        btnSalvarLocal.addActionListener(e -> salvarLocal());
        btnLimpar.addActionListener(e -> limparFormulario());

        atualizarDados();
    }

    private void adicionarSetorTemporario() {
        try {
            String nome = txtNomeSetor.getText();
            int cap = Integer.parseInt(txtCapSetor.getText().trim());
            double adicional = Double.parseDouble(txtAdicionalSetor.getText().trim().replace(",", "."));

            Setor setor = new Setor(nome, cap, adicional);
            setoresTemporarios.add(setor);

            txtNomeSetor.setText("");
            txtCapSetor.setText("");
            txtAdicionalSetor.setText("0.0");
            atualizarLabelSetores();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe números válidos para capacidade e adicional.",
                    "Erro de Entrada", JOptionPane.WARNING_MESSAGE);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void salvarLocal() {
        try {
            String nome = txtNomeLocal.getText();
            String endereco = txtEndereco.getText();
            int capacidade = Integer.parseInt(txtCapacidadeTotal.getText().trim());

            Local local = new Local(nome, endereco, capacidade);
            for (Setor setor : setoresTemporarios) {
                local.adicionarSetor(setor);
            }

            service.cadastrarLocal(local);
            JOptionPane.showMessageDialog(this, "Local cadastrado com sucesso!");
            limparFormulario();
            atualizarDados();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe um número inteiro válido para a capacidade total.",
                    "Erro de Entrada", JOptionPane.WARNING_MESSAGE);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparFormulario() {
        txtNomeLocal.setText("");
        txtEndereco.setText("");
        txtCapacidadeTotal.setText("");
        txtNomeSetor.setText("");
        txtCapSetor.setText("");
        txtAdicionalSetor.setText("0.0");
        setoresTemporarios.clear();
        atualizarLabelSetores();
    }

    private void atualizarLabelSetores() {
        if (setoresTemporarios.isEmpty()) {
            lblSetoresTemp.setText("Setores pendentes: nenhum");
        } else {
            StringBuilder sb = new StringBuilder("Setores pendentes: ");
            for (Setor s : setoresTemporarios) {
                sb.append("[").append(s.toString()).append(" - Cap: ").append(s.getCapacidade()).append("] ");
            }
            lblSetoresTemp.setText(sb.toString());
        }
    }

    public void atualizarDados() {
        try {
            List<Local> locais = service.listarLocais();
            StringBuilder sb = new StringBuilder();
            if (locais.isEmpty()) {
                sb.append("Nenhum local cadastrado ainda.");
            } else {
                for (Local l : locais) {
                    sb.append(String.format("ID %d | %s - %s (Cap. Total: %d)\n",
                            l.getId(), l.getNome(), l.getEndereco(), l.getCapacidadeTotal()));
                    if (l.getSetores().isEmpty()) {
                        sb.append("    -> Sem setores cadastrados\n");
                    } else {
                        for (Setor s : l.getSetores()) {
                            sb.append(String.format("    -> Setor: %s | Cap: %d | Adicional: R$ %.2f\n",
                                    s.getNome(), s.getCapacidade(), s.getAdicionalPreco()));
                        }
                    }
                    sb.append("\n");
                }
            }
            areaLocais.setText(sb.toString());
        } catch (PersistenciaException ex) {
            areaLocais.setText("Erro ao carregar locais: " + ex.getMessage());
        }
    }
}

