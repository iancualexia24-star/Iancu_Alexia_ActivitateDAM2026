package com.example.seminar4;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MagazinDAO {

    @Insert
    long adaugaMagazin(Magazin magazin);

    @Query("SELECT * FROM magazine")
    List<Magazin> getToateMagazinele();

    @Query("SELECT * FROM magazine WHERE id = :id")
    Magazin getMagazinDupaId(long id);

    @Delete
    void stergeMagazin(Magazin magazin);

    @Update
    void modificaMagazin(Magazin magazin);

    @Query("SELECT COUNT(*) FROM magazine")
    int getNumarMagazine();

    @Query("SELECT * FROM magazine WHERE deschis = 1")
    List<Magazin> getMagazineDeschise();
}