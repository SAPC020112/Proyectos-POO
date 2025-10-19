package reproductor;

import javazoom.jl.player.Player;
import javazoom.jl.decoder.JavaLayerException;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import javax.sound.sampled.*;

/**
 *
 * @author
 */
public class ReproductorMP3Avanzado extends JFrame {

    private JButton btnAnterior, btnPlay, btnPausa, btnStop, btnSiguiente;
    private JLabel lblCancion, lblCaratula, lblProgreso;
    private JSlider barraProgreso, barraVolumen;
    private Timer timerProgreso;
    private ArrayList<String> listaCanciones;
    private ArrayList<String> listaCaratulas;
    private int indiceActual = 0;

    private Player player;
    private Thread hiloReproduccion;
    private FileInputStream fis;
    private long totalLength;
    private long pausaLocation;
    private boolean enPausa = false;

    public ReproductorMP3Avanzado() {
        super("Reproductor MP3");

        //Lista de canciones y caratulas
        listaCanciones = new ArrayList<>();
        listaCanciones.add("C:\\Users\\cmich\\Documents\\NetBeansProjects\\ReproductorMp3_2\\src\\music\\Confident.mp3");
        listaCanciones.add("C:\\Users\\cmich\\Documents\\NetBeansProjects\\ReproductorMp3_2\\src\\music\\Corazon.mp3");
        listaCanciones.add("C:\\Users\\cmich\\Documents\\NetBeansProjects\\ReproductorMp3_2\\src\\music\\Ser humano.mp3");
        listaCanciones.add("C:\\Users\\cmich\\Documents\\NetBeansProjects\\ReproductorMp3_2\\src\\music\\Taylor Swift.mp3");

        listaCaratulas = new ArrayList<>();
        listaCaratulas.add("C:\\Users\\cmich\\Documents\\NetBeansProjects\\ReproductorMp3_2\\src\\images\\imagen2.jpg");
        listaCaratulas.add("C:\\Users\\cmich\\Documents\\NetBeansProjects\\ReproductorMp3_2\\src\\images\\imagen1.jpg");
        listaCaratulas.add("C:\\Users\\cmich\\Documents\\NetBeansProjects\\ReproductorMp3_2\\src\\images\\imagen3.jpg");
        listaCaratulas.add("C:\\Users\\cmich\\Documents\\NetBeansProjects\\ReproductorMp3_2\\src\\images\\imagen4.jpg");
        //Componentes
        lblCancion = new JLabel("Selecciona una cancion", SwingConstants.CENTER);
        lblCancion.setFont(new Font("Arial", Font.BOLD, 16));

        lblCaratula = new JLabel();
        lblCaratula.setHorizontalAlignment(SwingConstants.CENTER);
        lblCaratula.setPreferredSize(new Dimension(200, 200));
        actualizarCaratula();

        lblProgreso = new JLabel("Progreso", SwingConstants.CENTER);
        lblProgreso.setFont(new Font("Arial", Font.BOLD, 16));
        barraProgreso = new JSlider(0, 100, 0);
        barraProgreso.setEnabled(false);

        barraVolumen = new JSlider(0, 100, 80);
        barraVolumen.setToolTipText("Volumen");
        barraVolumen.addChangeListener(e -> ajustarVolumen(barraVolumen.getValue()));

        btnAnterior = new JButton("Anterior");
        btnPlay = new JButton("Play");
        btnPausa = new JButton("Pausa");
        btnSiguiente = new JButton(" Siguiente");
        btnStop = new JButton("Stop");

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnAnterior);
        panelBotones.add(btnPlay);
        panelBotones.add(btnPausa);
        panelBotones.add(btnStop);
        panelBotones.add(btnSiguiente);

        JPanel panelCentro = new JPanel(new BorderLayout());
        panelCentro.add(lblCaratula, BorderLayout.CENTER);
        panelCentro.add(lblCancion, BorderLayout.SOUTH);

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.add(lblProgreso, BorderLayout.CENTER);
        panelInferior.add(barraProgreso, BorderLayout.SOUTH);
        //panelInferior.add(barraVolumen, BorderLayout.SOUTH);
        panelInferior.add(panelBotones, BorderLayout.NORTH);

        setLayout(new BorderLayout());
        add(panelCentro, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //Eventos
        btnPlay.addActionListener(e -> reproducir());
        btnPausa.addActionListener(e -> pausar());
        btnStop.addActionListener(e -> detener());
        btnSiguiente.addActionListener(e -> siguiente());
        btnAnterior.addActionListener(e -> anterior());

        //Temporizador de progreso
        timerProgreso = new Timer(1000, e -> actualizarBarraProgreso());
    }
    //Comando de botones
    private void reproducir() {
        try {
            if (enPausa) {
                fis = new FileInputStream(listaCanciones.get(indiceActual));
                fis.skip(totalLength - pausaLocation);
                player = new Player(fis);
                enPausa = false;
            } else {
                detener();
                fis = new FileInputStream(listaCanciones.get(indiceActual));
                totalLength = fis.available();
                player = new Player(fis);
                lblCancion.setText("Reproduciendo: " + new File(listaCanciones.get(indiceActual)).getName());
                actualizarCaratula();
            }

            hiloReproduccion = new Thread(() -> {
                try {
                    timerProgreso.start();
                    player.play();
                    timerProgreso.stop();
                } catch (JavaLayerException ex) {
                    System.out.println("Error al reproducir: " + ex.getMessage());
                }
            });
            hiloReproduccion.start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al reproducir: " + ex.getMessage());
        }
    }
    
    private void pausar() {
        try {
            if (player != null) {
                pausaLocation = fis.available();
                player.close();
                enPausa = true;
                lblCancion.setText("Pausado: " + new File(listaCanciones.get(indiceActual)).getName());
                timerProgreso.stop();
            }
        } catch (Exception ex) {
            System.out.println("Error al pausar: " + ex.getMessage());
        }
    }

    private void detener() {
        try {
            if (player != null) {
                player.close();
                hiloReproduccion = null;
                lblCancion.setText("Detenido");
                barraProgreso.setValue(0);
                timerProgreso.stop();
            }
        } catch (Exception ex) {
            System.out.println("Error al detener: " + ex.getMessage());
        }
    }

    private void siguiente() {
        detener();
        indiceActual = (indiceActual + 1) % listaCanciones.size();
        reproducir();
    }

    private void anterior() {
        detener();
        indiceActual = (indiceActual - 1 + listaCanciones.size()) % listaCanciones.size();
        reproducir();
    }

    private void actualizarCaratula() {
        try {
            ImageIcon icon = new ImageIcon(listaCaratulas.get(indiceActual));
            Image img = icon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
            lblCaratula.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            lblCaratula.setIcon(null);
        }
    }

    private void actualizarBarraProgreso() {
        try {
            if (fis != null && totalLength > 0) {
                long restante = fis.available();
                int progreso = (int) (100 - (restante * 100 / totalLength));
                barraProgreso.setValue(progreso);
            }
        } catch (IOException e) {
            barraProgreso.setValue(0);
        }
    }

    private void ajustarVolumen(int valor) {
        try {
            float volumen = valor / 100f;
            // En JLayer no hay control de volumen directo, pero podemos usar Java Sound
            Mixer.Info[] mixers = AudioSystem.getMixerInfo();
            for (Mixer.Info mixerInfo : mixers) {
                Mixer mixer = AudioSystem.getMixer(mixerInfo);
                Line.Info[] lineInfos = mixer.getTargetLineInfo();
                for (Line.Info lineInfo : lineInfos) {
                    Line line = mixer.getLine(lineInfo);
                    if (line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        FloatControl control = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
                        float dB = (float) (Math.log(volumen == 0.0 ? 0.0001 : volumen) / Math.log(10.0) * 20.0);
                        control.setValue(dB);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        SwingUtilities.invokeLater(() -> new ReproductorMP3Avanzado().setVisible(true));
    }
}
