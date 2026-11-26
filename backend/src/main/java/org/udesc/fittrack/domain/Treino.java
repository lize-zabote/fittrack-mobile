package org.udesc.fittrack.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "treino")
public class Treino {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_treino")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_modalidade")
    private Modalidade modalidade;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(name = "data_treino", nullable = false)
    private LocalDate data;

    @Column(name = "duracao_min", nullable = false)
    private Integer duracaoMin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Intensidade intensidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusTreino status;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @OneToMany(mappedBy = "treino", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<TreinoExercicio> exercicios = new ArrayList<>();

    public Integer getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Modalidade getModalidade() { return modalidade; }
    public void setModalidade(Modalidade modalidade) { this.modalidade = modalidade; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public Integer getDuracaoMin() { return duracaoMin; }
    public void setDuracaoMin(Integer duracaoMin) { this.duracaoMin = duracaoMin; }
    public Intensidade getIntensidade() { return intensidade; }
    public void setIntensidade(Intensidade intensidade) { this.intensidade = intensidade; }
    public StatusTreino getStatus() { return status; }
    public void setStatus(StatusTreino status) { this.status = status; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public List<TreinoExercicio> getExercicios() { return exercicios; }

    public void adicionarExercicio(TreinoExercicio item) {
        item.setTreino(this);
        exercicios.add(item);
    }
}
