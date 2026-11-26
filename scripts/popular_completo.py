#!/usr/bin/env python3
"""Cria uma conta com bastante histórico: cerca de 3 meses de treinos e metas de todos os tipos.

Uso:  python3 scripts/popular_completo.py [URL_BASE]      (padrão: http://localhost:8080/api/v1)

Conta: ana@fittrack.demo, senha treino2026 (se já existir, o script não faz nada).
Os dados são sempre os mesmos (sorteio com semente fixa), contados a partir da data de hoje.
"""
import random
from datetime import timedelta

from api_fittrack import HOJE, chamar, exigir, dia, criar_conta, carregar_catalogo

EMAIL = "ana@fittrack.demo"
SENHA = "treino2026"
SEMANAS = 12
random.seed(2026)

token = criar_conta("Ana Souza", EMAIL, SENHA)
if token is None:
    print(f"A conta {EMAIL} já existe; nada a fazer.")
    raise SystemExit(0)
catalogo = carregar_catalogo(token)
total_treinos = 0


def treino(titulo, delta, modalidade, minutos, intensidade, itens, observacoes=None):
    """itens: lista de dicionários com o nome do exercício e os campos (series, repeticoes, cargaKg...)."""
    global total_treinos
    mid, ex = catalogo[modalidade]
    exercicios = []
    for i, item in enumerate(itens):
        campos = dict(item)
        exercicios.append({"exercicioId": ex[campos.pop("nome")], "ordem": i + 1, **campos})
    corpo = {"titulo": titulo, "data": dia(delta), "modalidadeId": mid, "duracaoMin": minutos,
             "intensidade": intensidade, "exercicios": exercicios}
    if observacoes:
        corpo["observacoes"] = observacoes
    exigir(201, chamar("POST", "/treinos", corpo, token), f"criar o treino {titulo}")
    total_treinos += 1


def forca(nome, series, reps, carga):
    return {"nome": nome, "series": series, "repeticoes": reps, "cargaKg": round(carga * 2) / 2}


def cardio(nome, km, minutos):
    return {"nome": nome, "distanciaKm": round(km, 2), "tempoSeg": minutos * 60}


# ---------- Treinos: uma rotina semanal com evolução de carga e distância ----------
# progresso vai de 0 (há 12 semanas) a 1 (semana atual)
def treino_a(delta, p):
    treino("Treino A - Inferiores", delta, "Musculação", random.choice([50, 55, 60]), "MODERADA", [
        forca("Agachamento livre", 4, 10, 30 + 20 * p),
        forca("Leg press 45°", 4, 12, 80 + 40 * p),
        forca("Cadeira extensora", 3, 12, 25 + 10 * p),
        forca("Stiff", 3, 10, 25 + 15 * p),
        forca("Panturrilha em pé", 3, 15, 20 + 10 * p)])


def treino_b(delta, p):
    treino("Treino B - Superiores", delta, "Musculação", random.choice([45, 50, 55]), "MODERADA", [
        forca("Supino reto", 4, 10, 20 + 12 * p),
        forca("Crucifixo", 3, 12, 6 + 4 * p),
        forca("Remada curvada", 4, 10, 20 + 10 * p),
        forca("Puxada frontal", 3, 12, 30 + 12 * p),
        forca("Desenvolvimento com halteres", 3, 10, 6 + 4 * p),
        forca("Rosca direta", 3, 12, 8 + 4 * p),
        forca("Tríceps na polia", 3, 12, 15 + 7 * p)])


def corrida(delta, p, longa=False):
    if longa:
        km = 4 + 4 * p + random.uniform(-0.3, 0.3)
        treino("Corrida longa", delta, "Corrida", int(km * 6.8), "VIGOROSA",
               [cardio("Corrida contínua", km, int(km * 6.8))], "Percurso da beira-rio.")
    elif random.random() < 0.4:
        treino("Corrida intervalada", delta, "Corrida", 35, "VIGOROSA",
               [cardio("Corrida leve", 1.5, 10), cardio("Corrida intervalada", 3 + p, 20), cardio("Corrida leve", 1, 5)],
               "8 tiros de 1 min com 1 min de recuperação.")
    else:
        km = 3 + 2 * p
        treino("Corrida leve", delta, "Corrida", int(km * 7), "MODERADA", [cardio("Corrida leve", km, int(km * 7))])


def extra(delta):
    escolha = random.choice(["yoga", "funcional", "ciclismo", "natacao", "caminhada"])
    if escolha == "yoga":
        treino("Yoga", delta, "Yoga", 40, "LEVE", [
            {"nome": "Saudação ao sol", "tempoSeg": 600}, {"nome": "Postura do guerreiro", "tempoSeg": 300},
            {"nome": "Postura da criança", "tempoSeg": 300}], "Alongamento depois da semana pesada.")
    elif escolha == "funcional":
        treino("Funcional em circuito", delta, "Funcional", 30, "VIGOROSA", [
            {"nome": "Burpee", "series": 4, "repeticoes": 12}, {"nome": "Mountain climber", "series": 4, "repeticoes": 20},
            {"nome": "Agachamento com salto", "series": 4, "repeticoes": 15}, {"nome": "Prancha", "series": 3, "tempoSeg": 45}])
    elif escolha == "ciclismo":
        km = random.choice([15, 18, 20, 25])
        treino("Pedal de fim de semana", delta, "Ciclismo", km * 3, "MODERADA", [cardio("Pedalada contínua", km, km * 3)])
    elif escolha == "natacao":
        treino("Natação", delta, "Natação", 40, "MODERADA", [
            cardio("Nado crawl", 0.8, 25), cardio("Nado costas", 0.4, 15)])
    else:
        treino("Caminhada com o cachorro", delta, "Caminhada", 45, "LEVE", [cardio("Caminhada leve", 4, 45)])


segunda_atual = -HOJE.weekday()          # dias até a segunda-feira desta semana
for semana in range(SEMANAS, -1, -1):
    p = (SEMANAS - semana) / SEMANAS
    seg = segunda_atual - 7 * semana
    falta = random.random() < 0.15 and semana > 0   # algumas semanas mais fracas
    plano = [(0, treino_a), (1, corrida), (2, treino_b), (4, treino_a), (5, extra), (6, "longa")]
    for dia_semana, tipo in plano:
        delta = seg + dia_semana
        if delta > 0:
            break                         # o futuro fica para os treinos planejados abaixo
        if falta and random.random() < 0.5:
            continue
        if tipo == "longa":
            corrida(delta, p, longa=True)
        elif tipo is extra:
            extra(delta)
        else:
            tipo(delta, p)

# Treinos planejados (datas futuras ficam com a situação "planejado")
treino("Treino B - Superiores", 1, "Musculação", 50, "MODERADA", [
    forca("Supino reto", 4, 8, 32.5), forca("Remada curvada", 4, 8, 30), forca("Puxada frontal", 3, 10, 42)])
treino("Corrida longa", 3, "Corrida", 55, "VIGOROSA", [cardio("Corrida contínua", 8, 55)], "Treino para a prova de 10 km.")
treino("Treino A - Inferiores", 4, "Musculação", 60, "MODERADA", [
    forca("Agachamento livre", 4, 8, 52.5), forca("Leg press 45°", 4, 10, 125)])
treino("Yoga", 6, "Yoga", 40, "LEVE", [{"nome": "Saudação ao sol", "tempoSeg": 900}])
treino("Pedal com o grupo", 10, "Ciclismo", 90, "MODERADA", [cardio("Pedalada contínua", 30, 90)])
treino("Prova de 10 km", 24, "Corrida", 70, "VIGOROSA", [cardio("Corrida contínua", 10, 70)],
       "Corrida de rua da cidade. Chegar 40 min antes.")


# ---------- Metas: uma de cada tipo, com histórico de progresso ----------
def meta(titulo, tipo, inicial, alvo, unidade, inicio, prazo, progressos):
    m = exigir(201, chamar("POST", "/metas", {
        "titulo": titulo, "tipo": tipo, "valorInicial": inicial, "valorAlvo": alvo, "unidade": unidade,
        "dataInicio": dia(inicio), "dataLimite": dia(prazo)}, token), f"criar a meta {titulo}")
    for delta, valor, *obs in progressos:
        corpo = {"data": dia(delta), "valor": valor}
        if obs:
            corpo["observacao"] = obs[0]
        exigir(201, chamar("POST", f"/metas/{m['id']}/progresso", corpo, token), "registrar progresso")
    return m


meta("Chegar a 62 kg", "PESO", 68.0, 62.0, "kg", -84, 60,
     [(-77, 67.6), (-63, 67.0), (-49, 66.1, "Cortei o refrigerante."), (-35, 65.4), (-21, 64.9), (-7, 64.2), (0, 63.8)])
meta("Supino com 35 kg", "CARGA", 20.0, 35.0, "kg", -84, 45,
     [(-70, 22.5), (-56, 25.0), (-42, 27.5), (-28, 30.0), (-10, 32.5)])
meta("Correr 10 km", "DISTANCIA", 4.0, 10.0, "km", -84, 24,
     [(-70, 5.0), (-56, 5.5), (-42, 6.5), (-28, 7.0), (-14, 7.5), (-1, 8.0, "Primeira vez passando de 8 km!")])
meta("Treinar 5 vezes por semana", "FREQUENCIA", 2.0, 5.0, "treinos", -60, 30,
     [(-53, 3.0), (-39, 4.0), (-25, 4.0), (-4, 4.0)])
meta("Prancha de 2 minutos", "TEMPO", 30.0, 120.0, "s", -50, 40,
     [(-45, 40.0), (-30, 60.0), (-15, 75.0), (-2, 90.0)])
meta("Beber 2 litros de água por dia", "PERSONALIZADA", 0.8, 2.0, "litros", -30, 20,
     [(-25, 1.2), (-12, 1.5)])
# Concluída: o último progresso alcança o alvo e a API conclui a meta sozinha
meta("Correr 5 km sem parar", "DISTANCIA", 2.0, 5.0, "km", -84, 10,
     [(-75, 3.0), (-60, 4.0), (-45, 5.0, "Consegui!")])
# Cancelada
cancelada = meta("Nadar 1 km", "DISTANCIA", 0.3, 1.0, "km", -60, 30, [(-50, 0.5)])
exigir(200, chamar("PATCH", f"/metas/{cancelada['id']}/situacao", {"status": "CANCELADA"}, token), "cancelar meta")

print(f"Pronto: {total_treinos} treinos e 8 metas. Entre com {EMAIL} e a senha {SENHA}.")
