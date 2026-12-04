package com.example.seminar4;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MagazinDAO {

    @Insert
    long adaugaMagazin(Magazin magazin);

    @Query("SELECT * FROM magazine")
    List<Magazin> getToateMagazinele();
}