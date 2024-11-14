package tn.esprit.spring.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Set;
import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level=AccessLevel.PRIVATE)
@Entity
public class SkierServicesImpl implements Serializable {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    Long numSkier;
    String firstName;
    String lastName;
    LocalDate dateOfBirth;
    String city;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    Subscription subscription;

    // La relation ManyToMany avec Piste a été supprimée
    // @ManyToMany
    // @JoinTable(
    //         name = "excursion",
    //         joinColumns = @JoinColumn(name = "numSkier"),
    //         inverseJoinColumns = @JoinColumn(name = "numPiste"))
    // private Set<Piste> pistes;

    @OneToMany(mappedBy = "skier")
    Set<Registration> registrations;
}
