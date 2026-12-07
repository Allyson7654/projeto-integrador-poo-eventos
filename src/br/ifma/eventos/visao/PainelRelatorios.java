package br.ifma.eventos.visao;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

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
import br.ifma.eventos.servico.AgendaCulturalService;

public class PainelRelatorios extends JPanel {

    private static DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AgendaCulturalService service;

    private final JComboBox<Evento>  cmbEvento = new JComboBox<>();
    private final JTextField txtInicio = new JTextField("01/12/2026 00:00");
    private final JTextField txtFim = new JTextField("31/12/2026 23:59");
    private final JTextArea areaRelatorio = new JTextArea();

    public PainelRelatorios(AgendaCulturalService service ) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel painelSuperior = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel formEvento = new JPanel(new GridLayout(3, 1, 5, 5));
        formEvento.setBorder(BorderFactory.createTitledBorder("Relatório por Evento"));
        formEvento.add(new JLabel("Selecione o Evento:"));
        formEvento.add(cmbEvento);
        JButton btnRelEvento = new JButton("Gerar Relatório do Evento");
        formEvento.add(btnRelEvento);

        JPanel formPeriodo = new JPanel(new GridLayout(3, 2, 5, 5));
        formPeriodo.setBorder(BorderFactory.createTitledBorder("Relatório por Período (dd/MM/yyyy HH:mm"));
        formPeriodo.add(new JLabel("Data/Hora Início:"));
        formPeriodo.add(txtInicio);
        formPeriodo.add(new JLabel("Data/Hora Fim:"));
        formPeriodo.add(txtFim);
        JButton btnRelPeriodo = new JButton("Gerar Relatório do Período");
        formPeriodo.add(new JLabel(""));
        formPeriodo.add(btnRelPeriodo);

        painelSuperior.add(formEvento);
        painelSuperior.add(formPeriodo);
        add(painelSuperior, BorderLayout.NORTH);

        areaRelatorio.setEditable(false);
        areaRelatorio.setFont(new  Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(areaRelatorio);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultado do Relatório"));
        add(scroll, BorderLayout.CENTER);

        btnRelEvento.addActionListener(e -> gerarRelatorioEvento());
        btnRelPeriodo.addActionListener(e -> gerarRelatorioPeriodo());

        atualizarDados();
    }

    private void gerarRelatorioEvento() {
        try {
            Evento evento = (Evento) cmbEvento.getSelectedItem();
            if (evento == null) {
                JOptionPane.showMessageDialog(this, "Nenhum evento cadastrado para gerar relatório.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String relatorio = service.gerarRelatorioEvento(evento.getId());
            areaRelatorio.setText(relatorio);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void gerarRelatorioPeriodo() {
        try {
            LocalDateTime inicio = LocalDateTime.parse(txtInicio.getText().trim(), FORMATADOR_DATA);
            LocalDateTime fim = LocalDateTime.parse(txtFim.getText().trim(), FORMATADOR_DATA);

            String relatorio = service.gerarRelatorioPeriodo(inicio, fim);
            areaRelatorio.setText(relatorio);
        } catch (DateTimeParseException ex){
            JOptionPane.showMessageDialog(this,"Data/Hora inválida! Use o formato dd/MM/yyyy HH:mm (ex: 01/12/2026 00:00).","Erro de Entrada", JOptionPane.WARNING_MESSAGE);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),"Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),"Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void atualizarDados() {
        try {
            cmbEvento.removeAllItems();
            for (Evento e : service.listarEventos()) {
                cmbEvento.addItem(e);
            }
        } catch (PersistenciaException ex) {
            areaRelatorio.setText("Erro ao carregar eventos: " + ex.getMessage());
        }
    }
}

