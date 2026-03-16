package esi.edu.ds.esiusuarios.model;

public class User {

    private String name;
    private String password;
    private String check;

    public User(String name, String password, String check) {
        this.name = name;
        this.password = password;
        this.check = check;
    }

    public String getName() {
        return name;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setName(String name) {
        this.name = name;
    }

    public void setPassword(String password) {
        this.password = password;
    }
        
    public String getCheck() {
        return check;
    }

    public String getToken() {
        throw new UnsupportedOperationException("Unimplemented method 'getToken'");
    }



}
