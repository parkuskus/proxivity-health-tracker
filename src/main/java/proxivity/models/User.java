package proxivity.models;

public class User {
    final private int id ;
    final private String username ;
    final private String password ;

    // Konstruktor User
    public User(int id, String username, String password){
        this.id = id ;
        this.username = username ;
        this.password = password ;
    }

    // Selektor
    public int getID() { return id; } 
    public String getUsername() { return username; }
    public String getPassword() { return password; } 
}
