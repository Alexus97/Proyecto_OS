/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.simuladorj;

/**
 *
 * @author JEGM
 */
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.util.List;


public class VentanaPrincipal extends JFrame {
    private static final Color C_FONDO    = new Color(28,  28,  38);
    private static final Color C_PANEL    = new Color(42,  42,  58);
    private static final Color C_HEADER   = new Color(55,  55,  75);
    private static final Color C_LISTO    = new Color(65,  120, 175);
    private static final Color C_EJECUT   = new Color(220, 165,   0);
    private static final Color C_TERM     = new Color(70,  185, 110);
    private static final Color C_TEXTO    = new Color(215, 215, 228);
    private static final Color C_ACCENT   = new Color(100, 145, 235);
    private static final Color C_ROJO     = new Color(210,  70,  70);
    private static final Color C_VERDE    = new Color( 60, 180,  90);
    private static final Color C_MORADO   = new Color(150,  90, 210);

    private final GestorProcesos gestorProcesos = new GestorProcesos();
    private final GestorMemoria  gestorMemoria  = new GestorMemoria(100);
    private final GestorArchivos gestorArchivos = new GestorArchivos();

    private DefaultTableModel modeloTabla;
    private JTable            tablaProcesos;
    private JProgressBar      barraMemoria;
    private JLabel            lblMemoria;
    private DefaultListModel<String> modeloArchivos;
    private JList<String>     listaArchivos;
    private JTextArea         areaLog;
    private JTextArea         areaDetalle;

    private JLabel lblTotal, lblListos, lblEjecutando, lblTerminados, lblCola;

    public VentanaPrincipal() {
        setTitle("Simulador de Sistema Operativo  -  Administrador de Tareas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 740);
        setLocationRelativeTo(null);
        setBackground(C_FONDO);
        initUI();
        new Timer(300, e -> actualizarUI()).start();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(C_FONDO);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(root);
        root.add(crearHeader(),    BorderLayout.NORTH);
        root.add(crearCentral(),   BorderLayout.CENTER);
        root.add(crearControles(), BorderLayout.SOUTH);
    }

    private JPanel crearHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_HEADER);
        p.setBorder(new EmptyBorder(8, 14, 8, 14));

        JLabel titulo = new JLabel("  SIMULADOR DE SISTEMA OPERATIVO  -  Administrador de Tareas");
        titulo.setForeground(C_ACCENT);
        titulo.setFont(new Font("Monospaced", Font.BOLD, 16));
        p.add(titulo, BorderLayout.WEST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        stats.setBackground(C_HEADER);
        lblTotal      = stat("Total: 0",        Color.WHITE);
        lblListos     = stat("Listos: 0",        C_LISTO);
        lblEjecutando = stat("Ejecutando: 0",    C_EJECUT);
        lblTerminados = stat("Terminados: 0",    C_TERM);
        lblCola       = stat("En cola: 0",       C_MORADO);
        stats.add(lblTotal); stats.add(lblListos);
        stats.add(lblEjecutando); stats.add(lblTerminados); stats.add(lblCola);
        p.add(stats, BorderLayout.EAST);
        return p;
    }

    private JLabel stat(String t, Color c) {
        JLabel l = new JLabel(t);
        l.setForeground(c);
        l.setFont(new Font("Monospaced", Font.BOLD, 12));
        return l;
    }

    private JPanel crearCentral() {
        JPanel p = new JPanel(new GridLayout(1, 3, 8, 0));
        p.setBackground(C_FONDO);
        p.add(crearPanelProcesos());
        p.add(crearPanelDerecho());
        p.add(crearPanelLog());
        return p;
    }

    private JPanel crearPanelProcesos() {
        JPanel p = panelTitulo("PROCESOS  (Administrador de Tareas)");

        String[] cols = {"PID", "Nombre", "Estado", "Memoria", "Inicio", "Fin", "Progreso"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Class<?> getColumnClass(int c) { return c == 6 ? Integer.class : String.class; }
        };

        tablaProcesos = new JTable(modeloTabla);
        tablaProcesos.setBackground(C_PANEL);
        tablaProcesos.setForeground(C_TEXTO);
        tablaProcesos.setGridColor(new Color(65, 65, 88));
        tablaProcesos.setRowHeight(26);
        tablaProcesos.setFont(new Font("Monospaced", Font.PLAIN, 11));
        tablaProcesos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProcesos.setSelectionBackground(new Color(65, 90, 130));

        JTableHeader th = tablaProcesos.getTableHeader();
        th.setBackground(C_HEADER);
        th.setForeground(C_ACCENT);
        th.setFont(new Font("Monospaced", Font.BOLD, 11));

        tablaProcesos.getColumnModel().getColumn(2).setCellRenderer(new EstadoRenderer());
        tablaProcesos.getColumnModel().getColumn(6).setCellRenderer(new ProgresoRenderer());

        int[] anchos = {38, 110, 90, 70, 70, 70, 100};
        for (int i = 0; i < anchos.length; i++)
            tablaProcesos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);

        tablaProcesos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarDetalleSeleccionado();
        });

        p.add(scroll(tablaProcesos), BorderLayout.CENTER);
        return p;
    }

    private JPanel crearPanelDerecho() {
        JPanel p = new JPanel(new GridLayout(3, 1, 0, 8));
        p.setBackground(C_FONDO);
        p.add(crearPanelMemoria());
        p.add(crearPanelArchivos());
        p.add(crearPanelDetalle());
        return p;
    }

    private JPanel crearPanelMemoria() {
        JPanel p = panelTitulo("MEMORIA RAM  (100 MB)");

        barraMemoria = new JProgressBar(0, 100);
        barraMemoria.setStringPainted(true);
        barraMemoria.setFont(new Font("Monospaced", Font.BOLD, 12));
        barraMemoria.setForeground(C_TERM);
        barraMemoria.setBackground(new Color(48, 48, 62));
        barraMemoria.setBorderPainted(false);
        barraMemoria.setPreferredSize(new Dimension(0, 28));

        lblMemoria = new JLabel("Usada: 0 MB  |  Libre: 100 MB");
        lblMemoria.setForeground(C_TEXTO);
        lblMemoria.setFont(new Font("Monospaced", Font.PLAIN, 11));
        lblMemoria.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel inner = new JPanel(new BorderLayout(0, 5));
        inner.setBackground(C_PANEL);
        inner.setBorder(new EmptyBorder(8, 8, 8, 8));
        inner.add(barraMemoria, BorderLayout.CENTER);
        inner.add(lblMemoria,   BorderLayout.SOUTH);
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    private JPanel crearPanelArchivos() {
        JPanel p = panelTitulo("ARCHIVOS DEL SISTEMA");

        modeloArchivos = new DefaultListModel<>();
        listaArchivos  = new JList<>(modeloArchivos);
        listaArchivos.setBackground(C_PANEL);
        listaArchivos.setForeground(C_TEXTO);
        listaArchivos.setFont(new Font("Monospaced", Font.PLAIN, 11));
        listaArchivos.setSelectionBackground(new Color(65, 90, 130));

        p.add(scroll(listaArchivos), BorderLayout.CENTER);
        return p;
    }

    private JPanel crearPanelDetalle() {
        JPanel p = panelTitulo("DETALLE DEL PROCESO SELECCIONADO");

        areaDetalle = new JTextArea("Selecciona un proceso de la tabla para ver su detalle.");
        areaDetalle.setEditable(false);
        areaDetalle.setBackground(new Color(18, 18, 28));
        areaDetalle.setForeground(new Color(0, 210, 110));
        areaDetalle.setFont(new Font("Monospaced", Font.PLAIN, 11));
        areaDetalle.setLineWrap(true);

        p.add(scroll(areaDetalle), BorderLayout.CENTER);
        return p;
    }

    private JPanel crearPanelLog() {
        JPanel p = panelTitulo("LOG DEL SISTEMA");

        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setBackground(new Color(18, 18, 28));
        areaLog.setForeground(new Color(0, 210, 110));
        areaLog.setFont(new Font("Monospaced", Font.PLAIN, 11));
        areaLog.setLineWrap(true);

        p.add(scroll(areaLog), BorderLayout.CENTER);
        return p;
    }

    private JPanel crearControles() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        p.setBackground(C_HEADER);

        p.add(btn("+ Proceso",          C_LISTO,  e -> dialogCrearProceso()));
        p.add(btn("Modificar",          C_ACCENT, e -> dialogModificarProceso()));
        p.add(btn("Eliminar proceso",   C_ROJO,   e -> eliminarProcesoSeleccionado()));
        p.add(btn("Ejecutar FIFO",      C_EJECUT, e -> ejecutarTodos()));
        p.add(btn("+ Archivo",          C_MORADO, e -> dialogCrearArchivo()));
        p.add(btn("Eliminar archivo",   C_ROJO,   e -> eliminarArchivoSeleccionado()));
        p.add(btn("Limpiar log",        C_HEADER, e -> areaLog.setText("")));

        return p;
    }

    private void dialogCrearProceso() {
        JTextField txtNombre  = campo("");
        JTextField txtMemoria = campo("10");

        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.setBackground(C_FONDO);
        form.add(lbl("Nombre del proceso:"));    form.add(txtNombre);
        form.add(lbl("Memoria requerida (MB):")); form.add(txtMemoria);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Crear nuevo proceso", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) { log("ERROR: el nombre no puede estar vacio."); return; }

        int mem;
        try { mem = Integer.parseInt(txtMemoria.getText().trim()); }
        catch (NumberFormatException ex) { log("ERROR: memoria invalida."); return; }
        if (mem <= 0) { log("ERROR: la memoria debe ser mayor a 0."); return; }

        if (!gestorMemoria.hayEspacio(mem)) {
            log("ERROR: sin memoria. Libre: " + gestorMemoria.getLibre() + " MB"); return;
        }

        gestorMemoria.asignar(mem);
        gestorProcesos.crearProceso(nombre, mem);
        log("Proceso creado: " + nombre + " (" + mem + " MB) [LISTO]");
        actualizarUI();
    }

    private void dialogModificarProceso() {
        int fila = tablaProcesos.getSelectedRow();
        if (fila < 0) { log("Selecciona un proceso para modificar."); return; }

        List<Proceso> lista = gestorProcesos.getHistorial();
        if (fila >= lista.size()) return;
        Proceso p = lista.get(fila);

        if (p.getEstado() == Proceso.EJECUTANDO) {
            log("No se puede modificar un proceso EJECUTANDO."); return;
        }

        JTextField txtNombre  = campo(p.getNombre());
        JTextField txtMemoria = campo(String.valueOf(p.getMemoriaRequerida()));

        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.setBackground(C_FONDO);
        form.add(lbl("Nuevo nombre:"));       form.add(txtNombre);
        form.add(lbl("Nueva memoria (MB):")); form.add(txtMemoria);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Modificar proceso PID " + p.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String nuevoNombre = txtNombre.getText().trim();
        if (nuevoNombre.isEmpty()) { log("ERROR: nombre vacio."); return; }

        int nuevaMem;
        try { nuevaMem = Integer.parseInt(txtMemoria.getText().trim()); }
        catch (NumberFormatException ex) { log("ERROR: memoria invalida."); return; }
        if (nuevaMem <= 0) { log("ERROR: memoria debe ser > 0."); return; }

        int diff = nuevaMem - p.getMemoriaRequerida();
        if (diff > 0 && !gestorMemoria.hayEspacio(diff)) {
            log("ERROR: no hay memoria suficiente. Libre: " + gestorMemoria.getLibre() + " MB");
            return;
        }

        if (diff > 0)      gestorMemoria.asignar(diff);
        else if (diff < 0) gestorMemoria.liberar(-diff);

        p.setNombre(nuevoNombre);
        p.setMemoriaRequerida(nuevaMem);
        log("Proceso PID " + p.getId() + " modificado: " + nuevoNombre + " (" + nuevaMem + " MB)");
        actualizarUI();
    }

    private void eliminarProcesoSeleccionado() {
        int fila = tablaProcesos.getSelectedRow();
        if (fila < 0) { log("Selecciona un proceso para eliminar."); return; }

        List<Proceso> lista = gestorProcesos.getHistorial();
        if (fila >= lista.size()) return;
        Proceso p = lista.get(fila);

        if (p.getEstado() == Proceso.EJECUTANDO) {
            log("No se puede eliminar un proceso EJECUTANDO."); return;
        }

        int conf = JOptionPane.showConfirmDialog(this,
                "Eliminar proceso PID " + p.getId() + " \"" + p.getNombre() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf != JOptionPane.YES_OPTION) return;

        if (p.getEstado() == Proceso.LISTO) {
            gestorMemoria.liberar(p.getMemoriaRequerida());
            gestorProcesos.getCola().remove(p);
        }

        gestorProcesos.getHistorial().remove(p);
        log("Proceso PID " + p.getId() + " \"" + p.getNombre() + "\" eliminado.");
        areaDetalle.setText("Selecciona un proceso de la tabla para ver su detalle.");
        actualizarUI();
    }

    private void ejecutarTodos() {
        if (gestorProcesos.getCantidadEnCola() == 0) {
            log("No hay procesos en cola."); return;
        }
        log("Ejecutando " + gestorProcesos.getCantidadEnCola() + " proceso(s) - FIFO...");
        gestorProcesos.ejecutarTodos(gestorMemoria, () ->
            SwingUtilities.invokeLater(this::actualizarUI)
        );
    }

    private void dialogCrearArchivo() {
        JTextField txtNombre    = campo("");
        JTextField txtContenido = campo("");

        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.setBackground(C_FONDO);
        form.add(lbl("Nombre del archivo:")); form.add(txtNombre);
        form.add(lbl("Contenido:"));          form.add(txtContenido);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Crear archivo", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) { log("ERROR: nombre vacio."); return; }

        if (gestorArchivos.crearArchivo(nombre, txtContenido.getText())) {
            log("Archivo creado: " + nombre + " (" + txtContenido.getText().length() + " bytes)");
        } else {
            log("ERROR: ya existe el archivo \"" + nombre + "\".");
        }
        actualizarUI();
    }

    private void eliminarArchivoSeleccionado() {
        int indice = listaArchivos.getSelectedIndex();
    if (indice < 0) {
        log("Selecciona un archivo de la lista primero.");
        JOptionPane.showMessageDialog(this,
            "Debes hacer clic sobre un archivo en la lista\nantes de presionar Eliminar archivo.",
            "Aviso", JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    String sel    = modeloArchivos.getElementAt(indice);
    String nombre = sel.split("   ")[0].trim();

    int conf = JOptionPane.showConfirmDialog(this,
            "Eliminar el archivo \"" + nombre + "\"?",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (conf != JOptionPane.YES_OPTION) return;

    if (gestorArchivos.eliminarArchivo(nombre)) {
        log("Archivo \"" + nombre + "\" eliminado.");
    } else {
        log("ERROR: no se pudo eliminar \"" + nombre + "\".");
    }
    actualizarUI();
    }

    private void mostrarDetalleSeleccionado() {
        int fila = tablaProcesos.getSelectedRow();
        if (fila < 0 || fila >= gestorProcesos.getHistorial().size()) return;

        Proceso p = gestorProcesos.getHistorial().get(fila);
        double pct = (double) p.getMemoriaRequerida() / gestorMemoria.getTotal() * 100;

        StringBuilder sb = new StringBuilder();
        sb.append("======================================\n");
        sb.append("  DETALLE DEL PROCESO\n");
        sb.append("======================================\n");
        sb.append(String.format("  PID          : %d%n",   p.getId()));
        sb.append(String.format("  Nombre       : %s%n",   p.getNombre()));
        sb.append(String.format("  Estado       : %s%n",   p.getNombreEstado()));
        sb.append(String.format("  Memoria      : %d MB (%.1f%% del total)%n",
                p.getMemoriaRequerida(), pct));
        sb.append(String.format("  Progreso     : %d%%%n", p.getProgreso()));
        sb.append(String.format("  Hora creacion: %s%n",   p.getHoraCreacion()));
        sb.append(String.format("  Hora inicio  : %s%n",   p.getHoraInicio()));
        sb.append(String.format("  Hora fin     : %s%n",   p.getHoraFin()));
        sb.append("\n  MEMORIA DEL SISTEMA\n");
        sb.append("  ------------------------------------\n");
        sb.append(String.format("  Total  : %d MB%n", gestorMemoria.getTotal()));
        sb.append(String.format("  Usada  : %d MB%n", gestorMemoria.getUsada()));
        sb.append(String.format("  Libre  : %d MB%n", gestorMemoria.getLibre()));
        sb.append(String.format("  Este proceso usa: %d MB%n", p.getMemoriaRequerida()));
        sb.append("\n  HISTORIAL DE ESTADOS\n");
        sb.append("  ------------------------------------\n");
        for (String h : p.getHistorial())
            sb.append("  ").append(h).append("\n");

        areaDetalle.setText(sb.toString());
        areaDetalle.setCaretPosition(0);
    }

    private void actualizarUI() {
        actualizarTabla();
        actualizarMemoria();
        actualizarArchivos();
        actualizarStats();
    }

    private void actualizarTabla() {
        int filaAnt = tablaProcesos.getSelectedRow();
        modeloTabla.setRowCount(0);
        for (Proceso p : gestorProcesos.getHistorial()) {
            modeloTabla.addRow(new Object[]{
                p.getId(), p.getNombre(), p.getNombreEstado(),
                p.getMemoriaRequerida() + " MB",
                p.getHoraInicio(), p.getHoraFin(), p.getProgreso()
            });
        }
        if (filaAnt >= 0 && filaAnt < modeloTabla.getRowCount())
            tablaProcesos.setRowSelectionInterval(filaAnt, filaAnt);
    }

    private void actualizarMemoria() {
        int pct = gestorMemoria.getPorcentaje();
        barraMemoria.setValue(pct);
        barraMemoria.setString(pct + "%");
        barraMemoria.setForeground(pct < 50 ? C_TERM : pct < 80 ? C_EJECUT : C_ROJO);
        lblMemoria.setText("Usada: " + gestorMemoria.getUsada()
                + " MB  |  Libre: " + gestorMemoria.getLibre() + " MB  |  Total: 100 MB");
    }

    private void actualizarArchivos() {
        int indiceSeleccionado = listaArchivos.getSelectedIndex();
    
    modeloArchivos.clear();
    for (ArchivoSimulado a : gestorArchivos.getArchivos())
        modeloArchivos.addElement(a.getNombre() + "   (" + a.getTamanio() + " bytes)");
    
    // Restaurar la selección después de refrescar
    if (indiceSeleccionado >= 0 && indiceSeleccionado < modeloArchivos.size())
        listaArchivos.setSelectedIndex(indiceSeleccionado);
    }

    private void actualizarStats() {
        lblTotal.setText("Total: "       + gestorProcesos.getTotalProcesos());
        lblListos.setText("Listos: "     + gestorProcesos.getConteo(Proceso.LISTO));
        lblEjecutando.setText("Ejecutando: " + gestorProcesos.getConteo(Proceso.EJECUTANDO));
        lblTerminados.setText("Terminados: " + gestorProcesos.getConteo(Proceso.TERMINADO));
        lblCola.setText("En cola: "      + gestorProcesos.getCantidadEnCola());
    }

    private void log(String msg) {
        String hora = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        areaLog.append("[" + hora + "] " + msg + "\n");
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }

    private JPanel panelTitulo(String titulo) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(C_PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_HEADER, 1),
                new EmptyBorder(5, 5, 5, 5)));
        JLabel lbl = new JLabel("  " + titulo);
        lbl.setForeground(C_ACCENT);
        lbl.setFont(new Font("Monospaced", Font.BOLD, 11));
        lbl.setBackground(C_HEADER);
        lbl.setOpaque(true);
        lbl.setBorder(new EmptyBorder(4, 4, 4, 4));
        p.add(lbl, BorderLayout.NORTH);
        return p;
    }

    private JButton btn(String texto, Color color, ActionListener al) {
        JButton b = new JButton(texto);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Monospaced", Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(al);
        return b;
    }

    private JTextField campo(String val) {
        JTextField f = new JTextField(val, 14);
        f.setBackground(C_PANEL);
        f.setForeground(C_TEXTO);
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Monospaced", Font.PLAIN, 12));
        return f;
    }

    private JLabel lbl(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(C_TEXTO);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return l;
    }

    private <T extends Component> JScrollPane scroll(T comp) {
        JScrollPane s = new JScrollPane(comp);
        s.setBackground(C_PANEL);
        s.getViewport().setBackground(C_PANEL);
        s.setBorder(BorderFactory.createLineBorder(C_HEADER));
        return s;
    }

    class EstadoRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Monospaced", Font.BOLD, 11));
            String e = v != null ? v.toString() : "";
            switch (e) {
                case "LISTO":      setBackground(C_LISTO);  setForeground(Color.WHITE); break;
                case "EJECUTANDO": setBackground(C_EJECUT); setForeground(Color.BLACK); break;
                case "TERMINADO":  setBackground(C_TERM);   setForeground(Color.BLACK); break;
                default:           setBackground(C_PANEL);  setForeground(C_TEXTO);
            }
            return this;
        }
    }

    class ProgresoRenderer extends JProgressBar implements TableCellRenderer {
        public ProgresoRenderer() {
            super(0, 100);
            setStringPainted(true);
            setFont(new Font("Monospaced", Font.BOLD, 10));
            setBorderPainted(false);
        }
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            int val = v instanceof Integer ? (Integer) v : 0;
            setValue(val);
            setString(val + "%");
            setForeground(val < 50 ? C_LISTO : val < 100 ? C_EJECUT : C_TERM);
            setBackground(new Color(48, 48, 62));
            return this;
        }
    }
}
