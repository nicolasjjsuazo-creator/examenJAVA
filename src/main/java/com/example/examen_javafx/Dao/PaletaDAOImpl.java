package com.example.examen_javafx.Dao;

import com.example.examen_javafx.Conexion.ConexionMySQL;
import com.example.examen_javafx.Model.Jugador;
import com.example.examen_javafx.Model.PaletaDefensiva;
import com.example.examen_javafx.Model.PaletaMesa;
import com.example.examen_javafx.Model.PaletaOfensiva;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PaletaDAOImpl implements PaletaDAO {

    @Override
    public List<Jugador> listarJugadores() throws PersistenciaException {
        String sql = "SELECT id_jugador, rut_jugador, nombre_jugador, telefono_jugador FROM jugador ORDER BY nombre_jugador";
        List<Jugador> jugadores = new ArrayList<>();

        try (Connection conexion = ConexionMySQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                jugadores.add(new Jugador(
                        resultado.getInt("id_jugador"),
                        resultado.getString("rut_jugador"),
                        resultado.getString("nombre_jugador"),
                        resultado.getString("telefono_jugador")
                ));
            }
            return jugadores;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar jugadores en MySQL.", e);
        }
    }

    @Override
    public Jugador insertarJugador(Jugador jugador) throws PersistenciaException {
        String sql = "INSERT INTO jugador (rut_jugador, nombre_jugador, telefono_jugador) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionMySQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, jugador.getRutJugador());
            sentencia.setString(2, jugador.getNombreJugador());
            sentencia.setString(3, jugador.getTelefonoJugador());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el jugador.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    jugador.setIdJugador(claves.getInt(1));
                }
            }
            return jugador;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el jugador en MySQL.", e);
        }
    }

    @Override
    public List<PaletaMesa> listarPaletas() throws PersistenciaException {
        String sql = """
                SELECT p.id_paleta, p.codigo_paleta, p.tipo_paleta, p.estado_trabajo,
                       p.madera_base, p.grosor_esponja_mm, p.goma_drive, p.nivel_agresividad,
                       p.goma_defensiva, p.requiere_barniz_extra,
                       j.id_jugador, j.rut_jugador, j.nombre_jugador, j.telefono_jugador
                FROM paleta p
                INNER JOIN jugador j ON p.id_jugador = j.id_jugador
                ORDER BY p.id_paleta
                """;
        List<PaletaMesa> paletas = new ArrayList<>();

        try (Connection conexion = ConexionMySQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Jugador jugador = new Jugador(
                        resultado.getInt("id_jugador"),
                        resultado.getString("rut_jugador"),
                        resultado.getString("nombre_jugador"),
                        resultado.getString("telefono_jugador")
                );

                String tipo = resultado.getString("tipo_paleta");
                String codigo = resultado.getString("codigo_paleta");
                String estado = resultado.getString("estado_trabajo");
                String madera = resultado.getString("madera_base");
                double grosor = resultado.getDouble("grosor_esponja_mm");

                PaletaMesa paleta;
                if (PaletaOfensiva.TIPO.equals(tipo)) {
                    paleta = new PaletaOfensiva(
                            jugador, codigo, madera, grosor,
                            resultado.getString("goma_drive"),
                            resultado.getInt("nivel_agresividad")
                    );
                } else if (PaletaDefensiva.TIPO.equals(tipo)) {
                    paleta = new PaletaDefensiva(
                            jugador, codigo, madera, grosor,
                            resultado.getString("goma_defensiva"),
                            resultado.getBoolean("requiere_barniz_extra")
                    );
                } else {
                    throw new PersistenciaException("Tipo de paleta no reconocido: " + tipo);
                }

                paleta.setIdPaleta(resultado.getInt("id_paleta"));
                paleta.setEstadoTrabajo(estado);
                paletas.add(paleta);
            }
            return paletas;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener paletas desde MySQL.", e);
        }
    }

    @Override
    public void insertarPaleta(PaletaMesa paleta) throws PersistenciaException {
        String sql = """
                INSERT INTO paleta (id_jugador, codigo_paleta, tipo_paleta, estado_trabajo,
                                    madera_base, grosor_esponja_mm, goma_drive, nivel_agresividad,
                                    goma_defensiva, requiere_barniz_extra)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionMySQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametrosPaleta(sentencia, paleta);
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se insertó la paleta en MySQL.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    paleta.setIdPaleta(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar la paleta en MySQL.", e);
        }
    }

    @Override
    public void actualizarPaleta(PaletaMesa paleta) throws PersistenciaException {
        String sql = """
                UPDATE paleta
                SET id_jugador = ?, codigo_paleta = ?, tipo_paleta = ?, estado_trabajo = ?,
                    madera_base = ?, grosor_esponja_mm = ?, goma_drive = ?, nivel_agresividad = ?,
                    goma_defensiva = ?, requiere_barniz_extra = ?
                WHERE id_paleta = ?
                """;

        try (Connection conexion = ConexionMySQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            asignarParametrosPaleta(sentencia, paleta);
            sentencia.setInt(11, paleta.getIdPaleta());

            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la paleta con ID " + paleta.getIdPaleta() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la paleta en MySQL.", e);
        }
    }

    @Override
    public void eliminarPaleta(int idPaleta) throws PersistenciaException {
        String sql = "DELETE FROM paleta WHERE id_paleta = ?";

        try (Connection conexion = ConexionMySQL.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idPaleta);
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la paleta con ID " + idPaleta + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la paleta en MySQL.", e);
        }
    }

    private void asignarParametrosPaleta(PreparedStatement sentencia, PaletaMesa paleta) throws SQLException, PersistenciaException {
        sentencia.setInt(1, paleta.getJugadorPropietario().getIdJugador());
        sentencia.setString(2, paleta.getCodigoPaleta());
        sentencia.setString(3, paleta.getTipoPaleta());
        sentencia.setString(4, paleta.getEstadoTrabajo());
        sentencia.setString(5, paleta.getMaderaBase());
        sentencia.setDouble(6, paleta.getGrosorEsponjaMm());

        if (paleta instanceof PaletaOfensiva ofensiva) {
            sentencia.setString(7, ofensiva.getGomaDrive());
            sentencia.setInt(8, ofensiva.getNivelAgresividad());
            sentencia.setNull(9, Types.VARCHAR);
            sentencia.setNull(10, Types.BOOLEAN);
        } else if (paleta instanceof PaletaDefensiva defensiva) {
            sentencia.setNull(7, Types.VARCHAR);
            sentencia.setNull(8, Types.INTEGER);
            sentencia.setString(9, defensiva.getGomaDefensiva());
            sentencia.setBoolean(10, defensiva.isRequiereBarnizExtra());
        } else {
            throw new PersistenciaException("Tipo de paleta no soportado.");
        }
    }
}