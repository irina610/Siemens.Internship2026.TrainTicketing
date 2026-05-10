package com.trainticket.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "stations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Station name cannot be blank")
    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private String city;

    public Station(String name, String city) {
        this.name = name;
        this.city = city;
    }
}
