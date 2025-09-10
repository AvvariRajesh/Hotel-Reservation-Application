package org.rajesh.hotelapp.model;

public class Guest {
    private final String firstName;
    private final String lastName;
    private final String email;

    public Guest(String firstName, String lastName, String email) {
        if (firstName==null||firstName.isBlank()||lastName==null||lastName.isBlank()) throw new IllegalArgumentException("Name required");
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("Invalid email");
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
        this.email = email.toLowerCase();
    }

    public String getEmail(){return email;}
    public String getFullName(){return firstName+" "+lastName;}
    public String toString(){return getFullName()+" <"+email+">";}
}
