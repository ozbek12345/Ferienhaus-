package de.elbtalgenuss.contact;

public class SuccessResponse {
    private String successMessage;

    // Constructor
    public SuccessResponse(String successMessage) {
        this.successMessage = successMessage;
    }

    // Getter and Setter
    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }
}
