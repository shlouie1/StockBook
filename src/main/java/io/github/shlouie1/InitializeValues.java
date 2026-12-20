package io.github.shlouie1;

import org.springframework.stereotype.Component;

@Component
public class InitializeValues {
    private int userID;
    private String lastName;
    private String firstName;
    private String email;


    void setUserID(int userID) {
        this.userID = userID;
    }

    void setLastName(String lastName) {
        this.lastName = lastName;
    }

    String getLastName(String lastName) {
        return lastName;
    }

    void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    void setEmail(String email) {
        this.email = email;
    }



}
