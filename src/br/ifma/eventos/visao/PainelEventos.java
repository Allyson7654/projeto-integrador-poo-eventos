package br.ifma.eventos.visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import br.ifma.eventos.excecao.PersistenciaException;
import br.ifma.eventos.excecao.RegraNegocioException;
import br.ifma.eventos.modelo.Evento;
import br.ifma.eventos.modelo.Local;
import br.ifma.eventos.modelo.Oficina;
import br.ifma.eventos.modelo.Palestra;
import br.ifma.eventos.modelo.Show;
import br.ifma.eventos.servico.AgendaCulturalService;

public class PainelEventos extends JPanel {

    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AgendaCulturalService service;

    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[] { "SHOW", "OFICINA", "PALESTRA" });
    private final JComboBox<Local> cmbLocal = new JComboBox<>();
    private final JTextField txtTitulo = new JTextField();
    private final JTextField txtDataHora = new JTextField("15/12/2026 20:00");
    private final JTextField txtValorBase = new JTextField("50.0");
    private final JTextField txtClassificacao = new JTextField("0");

    private final JLabel lblCampoExtra = new JLabel("Atração Principal:");
    private final JTextField txtCampoExtra = new JTextField();
    private final JTextField txtLimiteVagas = new JTextField();

    private final JTextField txtIdCancelar = new JTextField(6);
    private final JTextArea areaEventos = new JTextArea();

    public PainelEventos(AgendaCulturalService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(5, 4, 8, 5));
        form.setBorder(BorderFactory.createTitledBorder("Novo Evento"));

        form.add(new JLabel("Tipo de Evento:"));
        form.add(cmbTipo);
        form.add(new JLabel("Local:"));
        form.add(cmbLocal);

        form.add(new JLabel("Título:"));
        form.add(txtTitulo);
        form.add(new JLabel("Data/Hora (dd/MM/yyyy HH:mm):"));
        form.add(txtDataHora);

        form.add(new JLabel("Valor Base (R$):"));
        form.add(txtValorBase);
        form.add(new JLabel("Classificação Etária (0-18):"));
        form.add(txtClassificacao);

        form.add(lblCampoExtra);
        form.add(txtCampoExtra);
        form.add(new JLabel("Limite de Vagas (só Oficina):"));
        form.add(txtLimiteVagas);

        JButton btnCadastrar = new JButton("Cadastrar Evento");
        JButton btnLimpar = new JButton("Limpar");
        form.add(new JLabel(""));
        form.add(btnCadastrar);
        form.add(btnLimpar);
        form.add(new JLabel(""));

        JPanel painelCancelar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelCancelar.setBorder(BorderFactory.createTitledBorder("Cancelar Evento"));
        painelCancelar.add(new JLabel("ID do Evento:"));
        painelCancelar.add(txtIdCancelar);
        JButton btnCancelar = new JButton("Cancelar Evento");
        painelCancelar.add(btnCancelar);

        JPanel topo = new JPanel(new BorderLayout(5, 5));
        topo.add(form, BorderLayout.CENTER);
        topo.add(painelCancelar, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);

        areaEventos.setEditable(false);
        areaEventos.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(areaEventos);
        scroll.setBorder(BorderFactory.createTitledBorder("Eventos Cadastrados"));
        add(scroll, BorderLayout.CENTER);

        cmbTipo.addActionListener(e -> atualizarCamposPorTipo());
        btnCadastrar.addActionListener(e -> cadastrarEvento());
        btnLimpar.addActionListener(e -> limparFormulario());
        btnCancelar.addActionListener(e -> cancelarEvento());

        atualizarCamposPorTipo();
        atualizarDados();
    }

    private void atualizarCamposPorTipo() {
        String tipo = (String) cmbTipo.getSelectedItem();
        if ("SHOW".equals(tipo)) {
            lblCampoExtra.setText("Atração Principal:");
            txtLimiteVagas.setEnabled(false);
            txtLimiteVagas.setText("");
        } else if ("OFICINA".equals(tipo)) {
            lblCampoExtra.setText("Instrutor:");
            txtLimiteVagas.setEnabled(true);
        } else {
            lblCampoExtra.setText("Palestrante:");
            txtLimiteVagas.setEnabled(false);
            txtLimiteVagas.setText("");
        }
    }

    private void cadastrarEvento() {
        try {
            Local local = (Local) cmbLocal.getSelectedItem();
            if (local == null) {
                JOptionPane.showMessageDialog(this, "Cadastre pelo menos um local na aba Locais primeiro.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String tipo = (String) cmbTipo.getSelectedItem();
            String titulo = txtTitulo.getText();
            LocalDateTime dataHora = LocalDateTime.parse(txtDataHora.getText().trim(), FORMATADOR_DATA);
            double valorBase = Double.parseDouble(txtValorBase.getText().trim().replace(",", "."));
            int classificacao = Integer.parseInt(txtClassificacao.getText().trim());
            String campoExtra = txtCampoExtra.getText();

            Evento evento;
            if ("SHOW".equals(tipo)) {
                evento = new Show(titulo, dataHora, local, valorBase, classificacao, campoExtra);
            } else if ("OFICINA".equals(tipo)) {
                int limiteVagas = Integer.parseInt(txtLimiteVagas.getText().trim());
                evento = new Oficina(titulo, dataHora, local, valorBase, classificacao, campoExtra, limiteVagas);
            } else {
                evento = new Palestra(titulo, dataHora, local, valorBase, classificacao, campoExtra);
            }

            service.cadastrarEvento(evento);
            JOptionPane.showMessageDialog(this, "Evento cadastrado com sucesso!");
            limparFormulario();
            atualizarDados();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data/Hora inválida! Use o formato dd/MM/yyyy HH:mm (ex: 15/12/2026 20:00).",
                    "Erro de Entrada", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe números válidos para valor, classificação e limite de vagas.",
                    "Erro de Entrada", JOptionPane.WARNING_MESSAGE);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarEvento() {
        try {
            int id = Integer.parseInt(txtIdCancelar.getText().trim());
            service.cancelarEvento(id);
            JOptionPane.showMessageDialog(this, "Evento cancelado com sucesso!");
            txtIdCancelar.setText("");
            atualizarDados();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe um ID numérico válido.",
                    "Erro de Entrada", JOptionPane.WARNING_MESSAGE);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparFormulario() {
        txtTitulo.setText("");
        txtCampoExtra.setText("");
        txtLimiteVagas.setText("");
    }

    public void atualizarDados() {
        try {
            cmbLocal.removeAllItems();
            for (Local l : service.listarLocais()) {
                cmbLocal.addItem(l);
            }

            List<Evento> eventos = service.listarEventos();
            StringBuilder sb = new StringBuilder();
            if (eventos.isEmpty()) {
                sb.append("Nenhum evento cadastrado ainda.");
            } else {
                for (Evento e : eventos) {
                    sb.append(String.format("ID %d | %s\n", e.getId(), e.gerarResumo()));
                    sb.append(String.format("    -> Data: %s | Preço Base: R$ %.2f | Classif.: %d+ anos | Cap. Máx.: %d\n\n",
                            e.getDataHora().format(FORMATADOR_DATA),
                            e.getValorBase(),
                            e.getClassificacaoEtaria(),
                            e.getCapacidadeMaxima()));
                }
            }
            areaEventos.setText(sb.toString());
        } catch (PersistenciaException ex) {
            areaEventos.setText("Erro ao carregar eventos: " + ex.getMessage());
        }
    }
}
