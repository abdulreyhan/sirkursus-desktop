package model;

public class User {
    private final int idUser;
    private final String username;
    private final String role;
    private final boolean aktif;

    private String namaLengkap;
    private String email;
    private String noHp;
    private String fotoProfil;

    public User(int idUser, String username, String role, boolean aktif) {
        this(idUser, username, role, aktif, "", "", "", "");
    }

    public User(int idUser, String username, String role, boolean aktif,
                String namaLengkap, String email, String noHp, String fotoProfil) {
        this.idUser = idUser;
        this.username = username;
        this.role = role;
        this.aktif = aktif;
        this.namaLengkap = namaLengkap != null ? namaLengkap : "";
        this.email = email != null ? email : "";
        this.noHp = noHp != null ? noHp : "";
        this.fotoProfil = fotoProfil != null ? fotoProfil : "";
    }

    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAktif() { return aktif; }
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap != null ? namaLengkap : "";
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = email != null ? email : "";
    }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) {
        this.noHp = noHp != null ? noHp : "";
    }

    public String getFotoProfil() { return fotoProfil; }
    public void setFotoProfil(String fotoProfil) {
        this.fotoProfil = fotoProfil != null ? fotoProfil : "";
    }
}
