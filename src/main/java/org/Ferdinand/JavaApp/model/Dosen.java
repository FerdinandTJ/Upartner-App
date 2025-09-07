package org.Ferdinand.JavaApp.model;

public class Dosen extends User {
    private String nip;
    private String fakultas;
    private String jurusan;
    
    public Dosen(String id, String name, String email, String password, String nip, String fakultas, String jurusan) {
        super(id, name, email, password, UserType.DOSEN);
        this.nip = nip;
        this.fakultas = fakultas;
        this.jurusan = jurusan;
    }
    
    public String getNip() { return nip; }
    public void setNip(String nip) { this.nip = nip; }
    
    public String getFakultas() { return fakultas; }
    public void setFakultas(String fakultas) { this.fakultas = fakultas; }
    
    public String getJurusan() { return jurusan; }
    public void setJurusan(String jurusan) { this.jurusan = jurusan; }
}
