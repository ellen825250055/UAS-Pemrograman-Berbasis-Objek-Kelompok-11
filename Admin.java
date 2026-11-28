package main.java.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.mindrot.jbcrypt.BCrypt;

public class Admin {

    private int id;
    private final StringProperty username = new SimpleStringProperty();
    private final StringProperty password = new SimpleStringProperty();
    private final StringProperty namaLengkap = new SimpleStringProperty();

    public Admin(int id, String username, String password, String namaLengkap) {
        setId(id);
        setUsername(username);
        setPassword(password);
        setNamaLengkap(namaLengkap);
    }

    public Admin(String username, String plainPassword, String namaLengkap) {
        this(0, username, hashPassword(plainPassword), namaLengkap);
    }

    public Admin() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public StringProperty usernameProperty() {
        return username;
    }

    public String getUsername() {
        return username.get();
    }

    public void setUsername(String username) {
        this.username.set(username);
    }

    public StringProperty passwordProperty() {
        return password;
    }

    public String getPassword() {
        return password.get();
    }

    public void setPassword(String password) {
        this.password.set(password);
    }

    public StringProperty namaLengkapProperty() {
        return namaLengkap;
    }

    public String getNamaLengkap() {
        return namaLengkap.get();
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap.set(namaLengkap);
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            return "";
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    public String hashPassword() {
        String hashed = hashPassword(getPassword());
        setPassword(hashed);
        return hashed;
    }

    public boolean verifyPassword(String plainPassword) {
        String stored = getPassword();
        if (plainPassword == null || stored == null || stored.isBlank()) {
            return false;
        }
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            return BCrypt.checkpw(plainPassword, stored);
        }
        return plainPassword.equals(stored);
    }

    public boolean verifyPassword() {
        return getPassword() != null && !getPassword().isBlank();
    }

    @Override
    public String toString() {
        String nama = getNamaLengkap();
        if (nama != null && !nama.isBlank()) {
            return nama + " (" + getUsername() + ")";
        }
        return getUsername();
    }
}