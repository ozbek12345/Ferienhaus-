package de.elbtalgenuss.contact;

import java.time.LocalDateTime;

public class ContactForm {
    private String name;
    private String email;
    private String message;
    private LocalDateTime submissionTime;  // This is the LocalDateTime field
    private String formattedSubmissionDate;  // This is the formatted date as a String

    // Constructor
    public ContactForm(String name, String email, String message) {
        this.name = name;
        this.email = email;
        this.message = message;
        this.submissionTime = LocalDateTime.now();  // Capture the submission time when the form is created
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Getter for submission time
    public LocalDateTime getSubmissionTime() {
        return submissionTime;
    }

    public void setSubmissionTime(LocalDateTime submissionTime) {
        this.submissionTime = submissionTime;
    }

    // Getter and setter for formatted submission date
    public String getFormattedSubmissionDate() {
        return formattedSubmissionDate;
    }

    public void setFormattedSubmissionDate(String formattedSubmissionDate) {
        this.formattedSubmissionDate = formattedSubmissionDate;
    }
}
