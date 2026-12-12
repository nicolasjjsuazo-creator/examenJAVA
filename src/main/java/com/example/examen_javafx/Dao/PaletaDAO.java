package com.example.examen_javafx.Dao;

import com.example.examen_javafx.Model.Jugador;
import com.example.examen_javafx.Model.PaletaMesa;
import java.util.List;

public interface PaletaDAO {

    List<Jugador> listarJugadores() throws PersistenciaException;

    Jugador insertarJugador(Jugador jugador) throws PersistenciaException;

    List<PaletaMesa> listarPaletas() throws PersistenciaException;

    void insertarPaleta(PaletaMesa paleta) throws PersistenciaException;

    void actualizarPaleta(PaletaMesa paleta) throws PersistenciaException;

    void eliminarPaleta(int idPaleta) throws PersistenciaException;
}