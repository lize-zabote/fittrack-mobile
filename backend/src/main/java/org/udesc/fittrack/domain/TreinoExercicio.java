package org.udesc.fittrack.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "treino_exercicio")
public class TreinoExercicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_treino_exercicio")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_treino")
    private Treino treino;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_exercicio")
    private Exercicio exercicio;

    @Column(nullable = false)
    private Integer ordem;

    private Integer series;
    private Integer repeticoes;

    @Column(name = "carga_kg")
    private BigDecimal cargaKg;

    @Column(name = "distancia_km")
    private BigDecimal distanciaKm;

    @Column(name = "tempo_seg")
    private Integer tempoSeg;

    public Integer getId() { return id; }
    public Treino getTreino() { return treino; }
    public void setTreino(Treino treino) { this.treino = treino; }
    public Exercicio getExercicio() { return exercicio; }
    public void setExercicio(Exercicio exercicio) { this.exercicio = exercicio; }
    public Integer getOrdem() { return ordem; }
    public void setOrdem(Integer ordem) { this.ordem = ordem; }
    public Integer getSeries() { return series; }
    public void setSeries(Integer series) { this.series = series; }
    public Integer getRepeticoes() { return repeticoes; }
    public void setRepeticoes(Integer repeticoes) { this.repeticoes = repeticoes; }
    public BigDecimal getCargaKg() { return cargaKg; }
    public void setCargaKg(BigDecimal cargaKg) { this.cargaKg = cargaKg; }
    public BigDecimal getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(BigDecimal distanciaKm) { this.distanciaKm = distanciaKm; }
    public Integer getTempoSeg() { return tempoSeg; }
    public void setTempoSeg(Integer tempoSeg) { this.tempoSeg = tempoSeg; }
}
