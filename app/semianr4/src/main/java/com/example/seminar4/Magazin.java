package com.example.seminar4;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "magazine")
public class Magazin implements Parcelable {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String nume;
    public String adresa;
    public boolean deschis;
    public String categorie;
    public String tip;
    public float rating;
    public boolean livrare;

    public Magazin() {
    }

    @Ignore
    private Magazin(Parcel in) {
        id = in.readLong();
        nume = in.readString();
        adresa = in.readString();
        deschis = in.readByte() != 0;
        categorie = in.readString();
        tip = in.readString();
        rating = in.readFloat();
        livrare = in.readByte() != 0;
    }

    public static final Creator<Magazin> CREATOR = new Creator<Magazin>() {
        @Override
        public Magazin createFromParcel(Parcel in) {
            return new Magazin(in);
        }

        @Override
        public Magazin[] newArray(int size) {
            return new Magazin[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(nume);
        dest.writeString(adresa);
        dest.writeByte((byte) (deschis ? 1 : 0));
        dest.writeString(categorie);
        dest.writeString(tip);
        dest.writeFloat(rating);
        dest.writeByte((byte) (livrare ? 1 : 0));
    }

    public void copiazaDate(Magazin sursa) {
        id = sursa.id;
        nume = sursa.nume;
        adresa = sursa.adresa;
        deschis = sursa.deschis;
        categorie = sursa.categorie;
        tip = sursa.tip;
        rating = sursa.rating;
        livrare = sursa.livrare;
    }

    @Override
    public String toString() {
        return nume + "\n"
                + "Adresă: " + adresa + "\n"
                + "Categorie: " + categorie + "\n"
                + "Tip: " + tip + "\n"
                + "Rating: " + rating + "/5" + "\n"
                + "Deschis: " + (deschis ? "Da" : "Nu") + "\n"
                + "Livrare: " + (livrare ? "Da" : "Nu");
    }
}