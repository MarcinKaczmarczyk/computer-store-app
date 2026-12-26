package pl.uekat.kakuteshop.model.security.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(

    @NotBlank(message = "Imię jest wymagane")
    @Size(max = 100)
    String firstName,

    @NotBlank(message = "Nazwisko jest wymagane")
    @Size(max = 100)
    String lastName,

    @NotBlank(message = "E-mail jest wymagany")
    @Email(message = "Niepoprawny format adresu e-mail")
    @Size(max = 320)
    String email,

    @NotBlank(message = "Hasło jest wymagane")
    @Size(min = 8, max = 72, message = "Hasło musi mieć od 8 do 72 znaków")
    String password

){
    public RegisterUserRequest(){
     this(null, null, null, null);
    }
}