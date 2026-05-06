package be.centrelinguistique.attestations;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
@SpringBootApplication @EnableFeignClients
public class AttestationsServiceApplication {
    public static void main(String[] args) { SpringApplication.run(AttestationsServiceApplication.class, args); }
}
