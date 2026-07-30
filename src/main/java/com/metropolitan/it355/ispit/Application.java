package com.metropolitan.it355.ispit;
//Razviti platformu koja omogucava igracima i upravnicima teniskog kluba da se registruju, prijave i koriste sistem za online rezervaciju teniskih terena koristeci Spring Boot okvir
//i Rest pristup. Igraci mogu pregledati dostupne terene na osnovu podloge i osvetljenja, te slati zahteve za rezervaciju odredjenog termina.
//Upravnici kluba upravljaju inventarom terena (dodavanje novih, izmena specifikacija) i odobravaju ili odbijaju rezervacije. SIstem mora sprovesti striktna poslovna pravila
//kako bi se sprecilo preklapanje termina i ogranicilo maksimalno vreme igranja
//Odradi sledeci zadatak prvo. radis unutar it355.ispit folder. tu se nalazi kao postavak
//1. Registracija i prijava korisnika
//Implementirati REST endpoint za registraciju i prijavu novih korisnika
//Omoguciti autentifikaciju i autorizaciju koristeci Spring Security (hesiranje lozinki, zastita ruta putem JWT ili sesije)
//Postaviti dve vrste korisnika/uloga: player (igrac) i manager (upravnik kluba)
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}
