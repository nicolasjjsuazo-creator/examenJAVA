package com.example.examen_javafx.Controller;

import com.example.examen_javafx.Dao.PaletaDAO;
import com.example.examen_javafx.Dao.PaletaDAOImpl;
import com.example.examen_javafx.Dao.PersistenciaException;
import com.example.examen_javafx.Model.Jugador;
import com.example.examen_javafx.Model.PaletaDefensiva;
import com.example.examen_javafx.Model.PaletaMesa;
import com.example.examen_javafx.Model.PaletaOfensiva;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;
import java.util.Optional;

public class PrincipalPaletasController {

    private static final Locale FORMATO_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> comboTipoPaleta;
    @FXML private ComboBox<Jugador> comboJugador;
    @FXML private TextField campoNuevoRutJugador;
    @FXML private TextField campoNuevoNombreJugador;
    @FXML private TextField campoNuevoTelefonoJugador;
    @FXML private TextField campoCodigoPaleta;
    @FXML private ComboBox<String> comboEstado;
    @FXML private TextField campoMaderaBase;
    @FXML private TextField campoGrosorEsponja;

    @FXML private TextField campoGomaDrive;
    @FXML private TextField campoNivelAgresividad;

    @FXML private TextField campoGomaDefensiva;
    @FXML private CheckBox checkBarnizExtra;
    @FXML private Button botonGuardar;
    @FXML private Label etiquetaErrorFormulario;

    @FXML private TextField campoBusqueda;
    @FXML private TableView<PaletaMesa> tablaPaletas;
    @FXML private TableColumn<PaletaMesa, String> columnaCodigo;
    @FXML private TableColumn<PaletaMesa, String> columnaTipo;
    @FXML private TableColumn<PaletaMesa, String> columnaJugador;
    @FXML private TableColumn<PaletaMesa, String> columnaEstado;
    @FXML private TableColumn<PaletaMesa, String> columnaPrecio;
    @FXML private Label etiquetaEstadoSistema;

    private final PaletaDAO paletaDAO = new PaletaDAOImpl();
    private final ObservableList<PaletaMesa> listaObservablePaletas = FXCollections.observableArrayList();
    private FilteredList<PaletaMesa> listaFiltradaPaletas;

    private PaletaMesa paletaEnEdicion;
    private String codigoOriginalEdicion;

    @FXML
    private void initialize() {
        comboTipoPaleta.setItems(FXCollections.observableArrayList(PaletaOfensiva.TIPO, PaletaDefensiva.TIPO));
        comboEstado.setItems(FXCollections.observableArrayList(PaletaMesa.ESTADOS_PERMITIDOS));

        columnaCodigo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getCodigoPaleta()));
        columnaTipo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getTipoPaleta()));
        columnaJugador.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getJugadorPropietario().toString()));
        columnaEstado.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getEstadoTrabajo()));
        columnaPrecio.setCellValueFactory(celda -> new SimpleStringProperty(
                String.format(FORMATO_CL, "$%,.0f", new SimpleDoubleProperty(celda.getValue().calcularPrecioPersonalizacion()).get())
        ));

        listaFiltradaPaletas = new FilteredList<>(listaObservablePaletas, paleta -> true);
        tablaPaletas.setItems(listaFiltradaPaletas);

        campoBusqueda.textProperty().addListener((obs, valorAnterior, filtroTexto) -> aplicarFiltroBusqueda(filtroTexto));
        comboTipoPaleta.valueProperty().addListener((obs, anterior, nuevoTipo) -> actualizarCamposSegunTipo(nuevoTipo));

        limpiarFormulario();
        recargarDatos();
    }

    @FXML
    private void guardarPaleta() {
        etiquetaErrorFormulario.setText("");
        try {
            Jugador jugadorSeleccionado = resolverJugador();
            String tipo = comboTipoPaleta.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Debes seleccionar un tipo de paleta.");
            }

            String codigo = campoCodigoPaleta.getText();
            String madera = campoMaderaBase.getText();
            double grosor = parsearDecimal(campoGrosorEsponja.getText(), "El grosor de esponja debe ser un número válido.");

            PaletaMesa paletaConstruida;
            if (PaletaOfensiva.TIPO.equals(tipo)) {
                int agresividad = parsearEntero(campoNivelAgresividad.getText(), "El nivel de agresividad debe ser un número entero.");
                paletaConstruida = new PaletaOfensiva(
                        jugadorSeleccionado, codigo, madera, grosor,
                        campoGomaDrive.getText(), agresividad
                );
            } else {
                paletaConstruida = new PaletaDefensiva(
                        jugadorSeleccionado, codigo, madera, grosor,
                        campoGomaDefensiva.getText(), checkBarnizExtra.isSelected()
                );
            }

            if (paletaEnEdicion == null) {
                for (PaletaMesa existente : listaObservablePaletas) {
                    if (existente.getCodigoPaleta().equalsIgnoreCase(paletaConstruida.getCodigoPaleta())) {
                        throw new PersistenciaException("Ya existe una paleta con el código " + paletaConstruida.getCodigoPaleta());
                    }
                }
                paletaDAO.insertarPaleta(paletaConstruida);
                etiquetaEstadoSistema.setText("Paleta " + paletaConstruida.getCodigoPaleta() + " registrada en MySQL.");
            } else {
                if (!paletaConstruida.getCodigoPaleta().equalsIgnoreCase(codigoOriginalEdicion)) {
                    throw new PersistenciaException("El código de la paleta no puede modificarse una vez registrado.");
                }
                paletaConstruida.setIdPaleta(paletaEnEdicion.getIdPaleta());
                paletaConstruida.setEstadoTrabajo(comboEstado.getValue());
                paletaDAO.actualizarPaleta(paletaConstruida);
                etiquetaEstadoSistema.setText("Paleta " + paletaConstruida.getCodigoPaleta() + " actualizada en MySQL.");
            }

            limpiarFormulario();
            recargarDatos();
        } catch (IllegalArgumentException | PersistenciaException e) {
            etiquetaErrorFormulario.setText(e.getMessage());
        }
    }

    @FXML
    private void cargarSeleccionadaParaEditar() {
        PaletaMesa seleccionada = tablaPaletas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            etiquetaEstadoSistema.setText("Selecciona una fila de la tabla para editar.");
            return;
        }

        paletaEnEdicion = seleccionada;
        codigoOriginalEdicion = seleccionada.getCodigoPaleta();
        etiquetaErrorFormulario.setText("");

        comboTipoPaleta.setValue(seleccionada.getTipoPaleta());
        comboTipoPaleta.setDisable(true);
        comboJugador.setValue(seleccionada.getJugadorPropietario());
        campoNuevoRutJugador.clear();
        campoNuevoNombreJugador.clear();
        campoNuevoTelefonoJugador.clear();

        campoCodigoPaleta.setText(seleccionada.getCodigoPaleta());
        campoCodigoPaleta.setEditable(false);
        comboEstado.setDisable(false);
        comboEstado.setValue(seleccionada.getEstadoTrabajo());
        campoMaderaBase.setText(seleccionada.getMaderaBase());
        campoGrosorEsponja.setText(String.valueOf(seleccionada.getGrosorEsponjaMm()));

        actualizarCamposSegunTipo(seleccionada.getTipoPaleta());

        if (seleccionada instanceof PaletaOfensiva ofensiva) {
            campoGomaDrive.setText(ofensiva.getGomaDrive());
            campoNivelAgresividad.setText(String.valueOf(ofensiva.getNivelAgresividad()));
            campoGomaDefensiva.clear();
            checkBarnizExtra.setSelected(false);
        } else if (seleccionada instanceof PaletaDefensiva defensiva) {
            campoGomaDefensiva.setText(defensiva.getGomaDefensiva());
            checkBarnizExtra.setSelected(defensiva.isRequiereBarnizExtra());
            campoGomaDrive.clear();
            campoNivelAgresividad.clear();
        }

        botonGuardar.setText("Guardar cambios");
        etiquetaEstadoSistema.setText("Editando paleta " + seleccionada.getCodigoPaleta() + ".");
    }

    @FXML
    private void eliminarPaletaSeleccionada() {
        PaletaMesa seleccionada = tablaPaletas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            etiquetaEstadoSistema.setText("Selecciona una fila de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar paleta " + seleccionada.getCodigoPaleta());
        confirmacion.setContentText("¿Seguro que deseas eliminar esta paleta de la base de datos?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                paletaDAO.eliminarPaleta(seleccionada.getIdPaleta());
                if (paletaEnEdicion != null && paletaEnEdicion.getIdPaleta() == seleccionada.getIdPaleta()) {
                    limpiarFormulario();
                }
                recargarDatos();
                etiquetaEstadoSistema.setText("Paleta " + seleccionada.getCodigoPaleta() + " eliminada.");
            } catch (PersistenciaException e) {
                etiquetaEstadoSistema.setText("Error al eliminar: " + e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarFormulario() {
        paletaEnEdicion = null;
        codigoOriginalEdicion = null;

        comboTipoPaleta.setDisable(false);
        comboTipoPaleta.setValue(null);
        comboJugador.setValue(null);
        campoNuevoRutJugador.clear();
        campoNuevoNombreJugador.clear();
        campoNuevoTelefonoJugador.clear();
        campoCodigoPaleta.setEditable(true);
        campoCodigoPaleta.clear();
        comboEstado.setValue(PaletaMesa.ESTADOS_PERMITIDOS.get(0));
        comboEstado.setDisable(true);
        campoMaderaBase.clear();
        campoGrosorEsponja.clear();

        campoGomaDrive.clear();
        campoNivelAgresividad.clear();
        campoGomaDefensiva.clear();
        checkBarnizExtra.setSelected(false);
        etiquetaErrorFormulario.setText("");
        botonGuardar.setText("Guardar");

        actualizarCamposSegunTipo(null);
    }

    private Jugador resolverJugador() throws PersistenciaException {
        String rutNuevo = campoNuevoRutJugador.getText().trim();
        String nombreNuevo = campoNuevoNombreJugador.getText().trim();
        String telefonoNuevo = campoNuevoTelefonoJugador.getText().trim();

        if (!rutNuevo.isEmpty() || !nombreNuevo.isEmpty() || !telefonoNuevo.isEmpty()) {
            Jugador nuevoJugador = new Jugador(rutNuevo, nombreNuevo, telefonoNuevo);
            return paletaDAO.insertarJugador(nuevoJugador);
        }

        Jugador existente = comboJugador.getValue();
        if (existente == null) {
            throw new IllegalArgumentException("Selecciona un jugador existente o completa los datos de uno nuevo.");
        }
        return existente;
    }

    private void actualizarCamposSegunTipo(String tipoSeleccionado) {
        boolean esOfensiva = PaletaOfensiva.TIPO.equals(tipoSeleccionado);
        boolean esDefensiva = PaletaDefensiva.TIPO.equals(tipoSeleccionado);

        campoGomaDrive.setDisable(!esOfensiva);
        campoNivelAgresividad.setDisable(!esOfensiva);

        campoGomaDefensiva.setDisable(!esDefensiva);
        checkBarnizExtra.setDisable(!esDefensiva);
    }

    private void aplicarFiltroBusqueda(String filtroTexto) {
        String termino = (filtroTexto == null) ? "" : filtroTexto.trim().toLowerCase();
        listaFiltradaPaletas.setPredicate(paleta -> {
            if (termino.isEmpty()) {
                return true;
            }
            boolean coincideCodigo = paleta.getCodigoPaleta().toLowerCase().contains(termino);
            boolean coincideJugador = paleta.getJugadorPropietario().getNombreJugador().toLowerCase().contains(termino)
                    || paleta.getJugadorPropietario().getRutJugador().toLowerCase().contains(termino);
            return coincideCodigo || coincideJugador;
        });
    }

    private void recargarDatos() {
        try {
            listaObservablePaletas.setAll(paletaDAO.listarPaletas());
            comboJugador.setItems(FXCollections.observableArrayList(paletaDAO.listarJugadores()));
        } catch (PersistenciaException e) {
            etiquetaEstadoSistema.setText("Error al conectar con MySQL: " + e.getMessage());
        }
    }

    private int parsearEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double parsearDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }
}