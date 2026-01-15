public class User {
    private String name;
    private String email;
    private String address;

    public User(String name) {
        this.name = name;
    }

    public User(String name, String email, String address) {
        this.name = name;
        this.email = email;
        this.address = address;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }

    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() {
        return name + (email != null ? " (" + email + ")" : "");
    }
}