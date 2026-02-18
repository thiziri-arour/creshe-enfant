package com.demo.springJwt.model;



import jakarta.persistence.*;
import java.time.LocalDate;



@Entity
@Table(name = "messages")
public class Messages {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_msg;
    @ManyToOne
    @JoinColumn(name = "id_emetteur", referencedColumnName = "idU", nullable = false, 
            foreignKey = @ForeignKey(name = "id_emetteur", 
            foreignKeyDefinition = "FOREIGN KEY (id_emetteur) REFERENCES userapp (idU) ON DELETE CASCADE ON UPDATE CASCADE"))
    private UserApp id_emetteur;
    
    

    @Column(name = "id_recepteur")
    private Long id_recepteur;

    @Column(name = "type")
    private String type;

    @Column(name = "cause", length = 1000)
    private String cause;

    @Column(name = "date_envoi")
    private LocalDate date_envoi;
    
    
    
    public Messages() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Messages(Long id_msg, UserApp id_emetteur, Long id_recepteur, String type, String cause,
			LocalDate date_envoi) {
		super();
		this.id_msg = id_msg;
		this.id_emetteur = id_emetteur;
		this.id_recepteur = id_recepteur;
		this.type = type;
		this.cause = cause;
		this.date_envoi = date_envoi;
	}

    public Long getId_msg() {
        return id_msg;
    }

    public void setId_msg(Long id_msg) {
        this.id_msg = id_msg;
    }

    public UserApp getId_emetteur() {
        return id_emetteur;
    }

    public void setId_emetteur(UserApp id_emetteur) {
        this.id_emetteur = id_emetteur;
    }

    public Long getId_recepteur() {
        return id_recepteur;
    }

    public void setId_recepteur(Long id_recepteur) {
        this.id_recepteur = id_recepteur;
    }

    

	public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCause() {
        return cause;
    }

    public void setCause(String cause) {
        this.cause = cause;
    }

    public LocalDate getDate_envoi() {
        return date_envoi;
    }

    public void setDate_envoi(LocalDate date_envoi) {
        this.date_envoi = date_envoi;
    }
}
