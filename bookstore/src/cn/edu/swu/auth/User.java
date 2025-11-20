package cn.edu.swu.auth;

public class User {
    private String user;
    private String passwd;
    private String role;
    private int id;

    @Override
    public String toString() {
        return "User{" +
                "user='" + user + '\'' +
                ", passwd='" + passwd + '\'' +
                ", role='" + role + '\'' +
                ", id=" + id +
                '}';
    }


    public String getPasswd() {
        return passwd;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }


    public User(String user, String role, String passwd) {
        this.id=id;
        this.user = user;
        this.role = role;
        this.passwd = passwd;
    }
    public User() {

    }
}
