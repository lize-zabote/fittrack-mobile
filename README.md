# FitTrack Mobile

Aplicativo Android nativo para **registro de treinos e metas de atividade física**, com back-end em **Java (Spring Boot)** e comunicação por **API REST**. Trabalho final de OTES06 — Programação para Dispositivos Móveis (UDESC/CCT, TADS), adaptado do projeto web FitTrack (OTES02), disponível em <https://github.com/HellenFRamos/fittrack>.

**Autoras:** Hellen Figueiredo Ramos e Lize Ana Zabote · **Entrega:** 27/11/2026

| Parte | Tecnologia |
|---|---|
| Aplicativo | Android nativo em Java, layouts XML, Material Components, OkHttp e Gson |
| API | Java 17, Spring Boot 3.5 (Web, Data JPA, Validation), JWT, BCrypt, Flyway |
| Banco | H2 em arquivo (não precisa instalar nada) |
| Comunicação | API REST com JSON, sem sessão no servidor (token no cabeçalho `Authorization`) |

O usuário registra os próprios treinos (com exercícios) e metas, acompanha o progresso e vê um painel da semana comparado à recomendação da OMS. Também pode compartilhar um treino, enviá-lo por e-mail a um contato do celular e adicionar um treino planejado à agenda. O documento do projeto, com requisitos, arquitetura e o que ficou fora do escopo, está em [docs/fittrack-mobile.pdf](docs/fittrack-mobile.pdf).

## Estrutura

```text
backend/    API REST (Maven): controller → service → repository → domain
android/    Aplicativo (Gradle): telas em ui/, comunicação com a API em data/remote/
docs/       Documento do projeto (PDF)
scripts/    popular_simples.py e popular_completo.py: contas de demonstração
```

## Como executar

### 1. API

Requisito: JDK 17 ou superior (o Maven Wrapper já vem no projeto).

```bash
cd backend
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Sem configuração nenhuma ela usa um banco H2 em arquivo (arquivo `backend/data/fittrack-simples`; apague a pasta `backend/data/` para zerar). As tabelas e o catálogo de modalidades e exercícios são criados pelo Flyway na primeira execução.

Testes das regras de cálculo: `./mvnw test`.

### 2. Dados de demonstração (opcional)

Com a API no ar, rode um dos scripts (ou os dois):

```bash
python3 scripts/popular_simples.py
python3 scripts/popular_completo.py
```

| Script | Conta | O que cria |
|---|---|---|
| `popular_simples.py` | `teste@fittrack.demo` / `teste2026` | 2 treinos nesta semana, 1 planejado e 1 meta |
| `popular_completo.py` | `ana@fittrack.demo` / `treino2026` | cerca de 3 meses de treinos de todas as modalidades, 6 planejados e 8 metas (ativas, uma concluída e uma cancelada) com histórico de progresso |

As datas são calculadas a partir do dia em que o script roda. Para começar do zero, desligue a API, apague a pasta `backend/data/` e suba a API de novo.

### 3. Aplicativo Android

Requisitos: Android Studio com o SDK 34 e um emulador (AVD) com Android 8.0 ou superior.

**Pelo Android Studio:** abra a pasta `android/`, espere o *Gradle Sync* e execute (▶) num emulador, com a API rodando.

**Pela linha de comando:** o Gradle do projeto (8.13) precisa de um JDK entre 17 e 23. As versões mais novas do Android Studio trazem o JDK 25, com o qual o build falha ("Unsupported class file major version 69"). Nesse caso, use um JDK 21 (no Android Studio: *Settings › Build Tools › Gradle › Gradle JDK*).

```bash
cd android
export JAVA_HOME=/caminho/para/o/jdk-21
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

O arquivo `android/local.properties`, com `sdk.dir=...`, é criado pelo Android Studio e não vai para o repositório; na linha de comando, crie-o com o caminho do seu SDK.

**Endereço da API.** O aplicativo usa `http://10.0.2.2:8080/api/v1/` por padrão (`10.0.2.2` é o computador visto de dentro do emulador). Num celular de verdade:

```bash
adb reverse tcp:8080 tcp:8080
./gradlew assembleDebug -PapiBaseUrl=http://localhost:8080/api/v1/
```

ou use o IP do computador na mesma rede Wi-Fi: `-PapiBaseUrl=http://192.168.x.x:8080/api/v1/`.

## Roteiro da demonstração

1. Criar uma conta e registrar um treino com exercícios; ver o painel da semana.
2. Criar uma meta, registrar progresso e ver o percentual mudar.
3. Registrar um treino com data futura (fica planejado) e adicioná-lo à agenda do celular.
4. Compartilhar um treino com outro aplicativo e enviá-lo por e-mail a um contato (o app pede a permissão de contatos).
5. Desligar a API e mostrar a mensagem de falta de conexão com "Tentar de novo".

## Limitações

- Não há recuperação de senha por e-mail.
- O aplicativo precisa da API no ar (sem modo offline).

## Entrega

- Código: este repositório (`backend/` e `android/`).
- Documentação: este arquivo e o [documento do projeto](docs/fittrack-mobile.pdf).
- Vídeo de demonstração: <https://drive.google.com/file/d/1i1YnUKtW-VIaXqE11fS1r6aXKd27OJRa/view?usp=sharing>
