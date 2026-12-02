# HabitTracker

App Android de **hábitos diários**, pensado para viver na tela inicial (widgets). Resolve o problema dos apps de hábito que punem qualquer falha: aqui dá para marcar **folga** num dia sem quebrar a sequência, hábitos podem ser de **sim/não** ou de **contagem** (ex.: 8 copos de água), e o dia só vira às **04:00**, para quem dorme tarde não perder o dia anterior.

## Status

- **Em desenvolvimento**, versão `0.1` (`app/build.gradle.kts`).
- O projeto está dividido em três partes. **P1 — núcleo (esta branch): concluído.** Regras, banco e repositório, cobertos por testes.
- **P2 — telas do app** e **P3 — widgets**: ainda não implementados. Por isso ainda não há interface para abrir no celular.
- Sem badges: o repositório não tem CI, publicação em loja nem arquivo de licença.

## Funcionalidades

Implementado no núcleo (P1):

- **Hábitos** com nome, dias da semana, horário opcional, lembrete opcional (minutos antes), meta exibida ("meta por vez") e ordem na lista.
- **Dois tipos:** *sim/não* (feito ou não) e *contagem* (cumprido quando a quantidade chega ao alvo), com incrementar, decrementar e zerar.
- **Dia do app vira às 04:00:** até 03:59 o registro conta para o dia anterior.
- **Folgas:** um dia de folga não conta como falha nem como acerto.
- **Sequência e recorde:** dias não agendados e folgas são ignorados; o dia de hoje pendente não quebra a sequência.
- **Percentual do mês:** cumpridos ÷ agendados, sem contar folgas.
- **Progresso do dia** ("3 de 5") e **fila "próximo agora"** para o widget: primeiro os pendentes com horário, em ordem de horário (atrasados incluídos), depois os sem horário. Fila vazia = "Dia fechado".
- **Repositório único** para o app e os widgets, com escrita serializada e um gancho `afterWrite` para atualizar os widgets depois de cada gravação.

Planejado:

- **P2:** telas para criar, editar e marcar hábitos e ver estatísticas.
- **P3:** widgets da tela inicial (progresso do dia e próximo hábito) com Jetpack Glance.

## Demonstração / Layout

Sem screenshots: a interface ainda não existe (P2 e P3).

## Tecnologias

- **Linguagem:** Kotlin 2.4, JVM target 17 (toolchain do daemon Gradle: JDK 21).
- **Persistência:** Room 2.8.4 com KSP, conversores para `java.time`, schema exportado em `app/schemas/`.
- **Concorrência:** kotlinx-coroutines 1.10.2 (`Mutex` no repositório).
- **Build:** Android Gradle Plugin 9.4.0, Gradle 9.6 (wrapper).
- **Testes:** JUnit 4.13.2, Robolectric 4.16, AndroidX Test, kotlinx-coroutines-test.

## Pré-requisitos e Instalação

**Pré-requisitos**
- JDK 21 (o Android Studio já traz um compatível).
- Android SDK com `compileSdk` 36.
- Para rodar no aparelho (quando houver telas): Android 12 (API 31) ou superior (`minSdk` 31).

**Passos**

```bash
git clone https://github.com/Foka4a/HabitTracker.git
cd HabitTracker
git checkout p1-nucleo
./gradlew assembleDebug
```

No Windows, use `gradlew.bat` no lugar de `./gradlew`.

## Como Usar

Por enquanto o uso é pelo código e pelos testes. O ponto de entrada é o `HabitRepository`:

```kotlin
val repo = HabitRepository(dao = db.habitDao())

val id = repo.create(Habit(name = "Ler", days = DayOfWeek.entries.toSet(), createdOn = repo.today()))
repo.toggleDone(id)          // sim/não
repo.toggleDayOff(id)        // folga hoje
val hoje = repo.day()        // hábitos devidos e quantidades do dia
val stats = repo.stats(id)   // sequência, recorde e percentual do mês
```

**Testes**

```bash
./gradlew test    # regras (sequência, percentual, dia do app), DAO e repositório
```

Variáveis de ambiente: nenhuma necessária.

## Contribuição

- Abra uma issue descrevendo o problema ou a ideia antes de começar.
- Crie uma branch a partir de `p1-nucleo` enquanto ela não estiver na `main` (`feat/<nome>`, `fix/<nome>`) e abra um pull request.
- Toda regra nova em `domain/Rules.kt` precisa de teste em `app/src/test/`.
- Mudança no banco exige migration do Room e o schema atualizado em `app/schemas/`.

## Licença e Autor

- **Licença:** não definida (não há arquivo `LICENSE` no repositório).
- **Autor:** Gabriel Somariva ([Foka4a](https://github.com/Foka4a)).
