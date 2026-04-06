package xakariya.localfix.Entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String city;
    private String address;

    private Double latitude;
    private Double longitude;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
}