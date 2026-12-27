package Models;

// Superclass untuk Member, PersonalTrainer, dan Admin
public abstract class User {
    private final int id;
    private String name;
    private final String username;
    private String password;

    public User(int id, String name, String username, String password) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.password = password;
    }

    // Setiap subclass wajib menyebutkan role-nya sendiri
    public abstract String getRole();

    public boolean checkPassword(String input) {
        return password.equals(input);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return getRole() + ": " + name + " (username: " + username + ")";
    }
}
