package org.Ferdinand.JavaApp.model;

public class Mahasiswa extends User {
    private String nim;
    private String fakultas;
    private String jurusan;
    private int semester;
    
    public Mahasiswa(String id, String name, String email, String password, String nim, String fakultas, String jurusan, int semester) {
        super(id, name, email, password, UserType.MAHASISWA);
        this.nim = nim;
        this.fakultas = fakultas;
        this.jurusan = jurusan;
        this.semester = semester;
    }
    
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    
    public String getFakultas() { return fakultas; }
    public void setFakultas(String fakultas) { this.fakultas = fakultas; }
    
    public String getJurusan() { return jurusan; }
    public void setJurusan(String jurusan) { this.jurusan = jurusan; }
    
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
}
