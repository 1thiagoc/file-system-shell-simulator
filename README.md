# Simulador de Sistema de Arquivos (Journaling)

**Autores:** Thiago Cavalcante da Silva
**Disciplina:** Sistemas Operacionais  
**Entrega:** AVA — PDF do README (05/12/2025)  
**Repositório GitHub:** https://github.com/SEU_USUARIO/sistemasoperacionais  <!-- substitua pelo link real -->

---

## Resumo
Este projeto implementa um **simulador de sistema de arquivos** em Java com suporte a **journaling**. O simulador permite criar, copiar, renomear e apagar arquivos e diretórios, além de listar o conteúdo de diretórios. O objetivo é demonstrar conceitos de integridade e recuperação de estado usando um journal.

---

## 1. Introdução
Um sistema de arquivos organiza armazenamento persistente permitindo operações de criação, leitura, escrita, renomeação e exclusão de arquivos e diretórios. *Journaling* é uma técnica que registra intenções de operação (log) antes de aplicá-las no sistema de arquivos para garantir consistência após falhas (ex.: queda de energia). Nesta atividade adotamos um journal simples (append de entradas PENDING/COMPLETED) combinado com snapshots periódicos (arquivo `filesystem.img`).

---

## 2. Requisitos implementados
Linguagem: **Java**  
Operações implementadas no shell:
- `mkdir <path>` — criar diretório.
- `rmdir <path>` — apagar diretório (somente vazio).
- `touch <path>` — criar arquivo vazio.
- `rm <path>` — apagar arquivo.
- `cp <src> <dest>` — copiar arquivo.
- `mv <src> <dest>` — renomear/mover arquivo ou diretório.
- `ls <path?>` — listar conteúdo do diretório (por padrão `/`).

Mecanismo de journaling: `journal.log` (append de linhas com entradas PENDING; marcação de COMPLETED). Snapshot: `filesystem.img` (serialização Java do estado do FS).

---

## 3. Arquitetura do simulador
Principais classes:
- `FSObject` — classe abstrata base (nome, timestamps).
- `FSFile` — representa arquivos (conteúdo em bytes).
- `FSDirectory` — representa diretórios (mapa nome → FSObject).
- `JournalEntry` / `Journal` — representam e controlam o journal (registro de operações).
- `FileSystemSimulator` — lógica principal; implementa operações com fluxo: write-journal (PENDING) → executar → marcar COMPLETED → snapshot.
- `Main` — shell interativo que lê comandos e chama `FileSystemSimulator`.

---

## 4. Como executar (passo a passo)
### Pré-requisitos
- Java JDK 11+ (teste: `javac -version` → ex. `javac 17.0.12`).

### Compilar
No terminal (pasta do projeto):
```powershell
# estando em C:\Users\thiago\IdeaProjects\sistemasoperacionais
javac -d bin src/sistemasoperacionais/*.java
