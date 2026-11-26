package org.udesc.fittrack.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "modalidade")
public class Modalidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_modalidade")
    private Integer id;

    @Column(nullable = false, length = 50)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoriaModalidade categoria;

    public Integer getId() { return id; }
    public String getNome() { return nome; }
    public CategoriaModalidade getCategoria() { return categoria; }
}
