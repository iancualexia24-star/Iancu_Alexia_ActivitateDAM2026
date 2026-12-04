package com.example.seminar4;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Magazin.class}, version = 1)
public abstract class BazaDateMagazine extends RoomDatabase {
    public abstract MagazinDAO magazinDAO();


}