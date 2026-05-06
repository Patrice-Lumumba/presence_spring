package be.centrelinguistique.utilisateurs;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
@SpringBootApplication @EnableFeignClients
public class UtilisateursServiceApplication {
    public static void main(String[] args) { SpringApplication.run(UtilisateursServiceApplication.class, args); }
}
