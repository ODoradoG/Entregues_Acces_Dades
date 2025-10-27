
import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nom;
    private String usuari;
    private String contrassenya;
    private boolean admin;
    private int punts;

    public User() {
        this.nom = "";
        this.usuari = "";
        this.contrassenya = "";
        this.admin = false;
        this.punts = 0;
    }

    public User(String nom, String usuari, String contrassenya, boolean admin, int punts) {
        this.nom = nom;
        this.usuari = usuari;
        this.contrassenya = contrassenya;
        this.admin = admin;
        this.punts = punts;
    }

    public User(User obj) {
        this.nom = obj.nom;
        this.usuari = obj.usuari;
        this.contrassenya = obj.contrassenya;
        this.admin = obj.admin;
        this.punts = obj.punts;
    }

    public String getNom() {
        return nom;
    }

    public String getUsuari() {
        return usuari;
    }

    public String getContrasenya() {
        return contrassenya;
    }

    public boolean esAdmin() {
        return admin;
    }

    public int getPunts() {
        return punts;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setUsuari(String usuari) {
        this.usuari = usuari;
    }

    public void setContrasenya(String contrassenya) {
        this.contrassenya = contrassenya;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public void setPunts(int punts) {
        this.punts = punts;
    }

    @Override
    public String toString() {
     return "Usuari{" +
         "Nom='" + nom + '\'' +
         ", Usuari='" + usuari + '\'' +
         ", Admin=" + admin +
         ", Punts=" + punts +
         '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User other = (User) o;
        return this.usuari.equals(other.usuari);
    }

    @Override
    public int hashCode() {
        return usuari.hashCode();
    }
}

