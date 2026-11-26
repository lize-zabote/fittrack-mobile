package org.udesc.fittrack.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "exercicio")
public class Exercicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_exercicio")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_modalidade")
    private Modalidade modalidade;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(name = "grupo_muscular", length = 40)
    private String grupoMuscular;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    public Integer getId() { return id; }
    public Modalidade getModalidade() { return modalidade; }
    public String getNome() { return nome; }
    public String getGrupoMuscular() { return grupoMuscular; }
    public String getDescricao() { return descricao; }
}
