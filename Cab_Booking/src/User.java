public class User {
    int id;
    public String name;
    public String email;
    public long mobile;
    public String password;

    public User(String name, String email, long mobile, String password) {
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.password = password;
    }
    public User(int id, String name, String email, long mobile, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.password = password;
    }

    @Override
    public String toString() {
        return "User{" +
                "id='" +id +'\''+
                "name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", mobile=" + mobile +
                ", password='" + password + '\'' +
                '}';
    }
}
