# Pazaak — Code Walkthrough & Presentation Notes

A study guide for presenting the code, written for someone who didn't write it (it was
AI-generated). Read this alongside the source files in `src/main/scala/`.

The game: **Pazaak**, a two-player card game from Star Wars: Knights of the Old Republic.
Get as close to **20** as possible without going over. First to **3** sets wins the match.

---

## Table of contents

1. [The one-sentence summary](#the-one-sentence-summary)
2. [How to run it](#how-to-run-it)
3. [Architecture: two layers](#architecture-two-layers)
4. [The types, bottom-up](#the-types-bottom-up)
5. [The rules live in one function: `step`](#the-rules-live-in-one-function-step)
6. [The state machine](#the-state-machine)
7. [A concrete turn, step by step](#a-concrete-turn-step-by-step)
8. [Functional-programming checklist](#functional-programming-checklist)
9. [Presentation narrative](#presentation-narrative)
10. [Likely questions & answers](#likely-questions--answers)
11. [Glossary of Scala features used](#glossary-of-scala-features-used)

---

## The one-sentence summary

> Everything is a **pure function** on an **immutable `GameState`**; the rules live in one
> function (`step`), and the only side effects are in the text loop.

That sentence is your thesis for the whole presentation. Everything below unpacks it.

---

## How to run it

```bash
sbt run     # play the game (then type commands)
sbt test    # run all tests
sbt coverage test coverageReport   # tests + coverage report
```

In-game commands:

| Command | Meaning |
|---------|---------|
| `play 1` | play the 1st card from your hand (1-based index) |
| `end` (or `pass`, `e`) | end your turn |
| `stand` (or `s`) | lock in your current score |
| `quit` (or `q`) | quit the match |

The TUI is fully interactive; feed it `quit` to exit immediately.

---

## Architecture: two layers

```
model/   pure game logic, no I/O        ← the "brain"
view/    TextUI, the only I/O           ← the "eyes and mouth"
```

| Package | Files | Responsibility |
|---------|-------|----------------|
| `model` | `Card`, `Hand`, `Player`, `GameState`, `Field`, `Deck`, `MainDeck`, `SideDeckPreset`, `PlayerAction` | data types + rules, **zero side effects** |
| `view`  | `Main.scala` (`TextUI`, `runGame`) | render the state to a `String` + read commands |

This is the seed of the **MVC** the course asks for later (Task 5). The model is already
a clean, testable core; `TextUI` is the "view" and will later split into view + controller.

> Note: `TextUI` physically lives in `src/main/scala/model/Main.scala` but declares
> `package view`. It's the only file not in the `model` package.

---

## The types, bottom-up

Read the model in this order — each type builds on the previous one.

### `Card` — a value + a kind

```scala
enum CardType:
  case Main, Plus, Minus

case class Card(value: Int, cardType: CardType):
  def isHandCard: Boolean = cardType != Main

  def scoreValue: Int = cardType match
    case Minus => -value
    case _     => value

  override def toString: String = cardType match
    case Plus  => s"+$value"
    case Minus => s"-$value"
    case Main  => s"$value"
```

- `Main` = a normal numbered card drawn from the main deck (1–10).
- `Plus` / `Minus` = hand cards from your side deck that add or subtract.
- `scoreValue` answers "how much does this card change the score?" — the sign logic lives
  here, next to `toString`, where card-type semantics already live.

### `Hand` — an immutable list of cards

```scala
case class Hand(cards: List[Card] = List.empty):
  def size: Int = cards.length
  def add(card: Card): Hand = Hand(cards :+ card)
  def playCard(index: Int): Option[(Card, Hand)] =   // None = invalid index
    if index >= 0 && index < cards.length then
      Some((cards(index), Hand(cards.patch(index, Nil, 1))))
    else None
  def isEmpty: Boolean = cards.isEmpty
```

Key idea: `add` and `playCard` **return a new `Hand`**; the original is never changed.
`playCard` returns an `Option` instead of throwing on a bad index.

### `Player` — name + hand + played cards + score

```scala
case class Player(
  name: String,
  setsWon: Int = 0,
  score: Int = 0,
  playedCards: List[Card] = List.empty,
  hand: Hand = Hand(),
  stood: Boolean = false
):
  def recalculateScore: Int = playedCards.map(_.scoreValue).sum
  def withUpdatedScore: Player = copy(score = recalculateScore)
```

- `playedCards` = the cards on your "board" (drawn main cards + played hand cards).
- `score` is **derived** from `playedCards`; `withUpdatedScore` re-derives it. This is why
  the code calls `.withUpdatedScore` after adding a card.
- `stood = true` means the player locked in their score and stops drawing.

### `GameState` — the whole match at one instant

```scala
enum GameStatus:
  case InProgress
  case SetFinished(winnerName: Option[String], reason: String)
  case MatchFinished(winnerName: Option[String])

case class GameState(
  player1: Player,
  player2: Player,
  activePlayer: Int = 1,            // 1 or 2
  setNumber: Int = 1,
  status: GameStatus = GameStatus.InProgress,
  lastMessage: String = ""
):
  def currentPlayer: Player = if activePlayer == 1 then player1 else player2
  def withUpdatedCurrentPlayer(updated: Player): GameState =
    if activePlayer == 1 then copy(player1 = updated) else copy(player2 = updated)
  def switchTurn: GameState = copy(activePlayer = if activePlayer == 1 then 2 else 1)
```

A `GameState` is a **snapshot** of the whole match. Advancing the game = producing a new
`GameState` from the old one. `GameStatus` is the state machine's "where are we" flag.

### Card sources

- **`Deck`** — a generic list of cards with `draw` (returns `Option`, `None` when empty)
  and `shuffled`.
- **`MainDeck`** — the 40-card main deck: four copies of each value 1–10.
  ```scala
  val baseCards = (1 to 10).toList.flatMap(value => List.fill(4)(Card(value, Main)))
  ```
- **`SideDeckPreset`** — the 4-card side deck. `Balanced`, `Aggressive`, `Defensive` are
  fixed; `RandomPreset` draws 4 random hand cards.

### `PlayerAction` — the vocabulary of commands

```scala
enum PlayerAction:
  case EndTurn
  case PlayCard(handIndex: Int)
  case Stand
  case Quit

object PlayerAction:
  def parse(input: String): Option[PlayerAction] = ...  // "end"→EndTurn, "play 1"→PlayCard(0), ...
```

`parse` maps raw text to a typed action (or `None` for garbage). Note `play 1` becomes
`PlayCard(0)` — user input is 1-based, code is 0-based.

---

## The rules live in one function: `step`

`step` is the heart of the project:

```scala
def step(state: GameState, action: PlayerAction, rng: Random): GameState
```

It's a **pure state transition**: `(GameState, action) → new GameState`. Every rule is a
`case` in its `match`:

| Action | Rule |
|--------|------|
| `Quit` | match ends immediately, no winner |
| `PlayCard(i)` | remove card from hand, add to board, recompute score (invalid index → just a message) |
| `Stand` | if over 20 → **bust** (other player wins set); else mark `stood`, and if both stood → compare scores |
| `EndTurn` | if over 20 → **bust**; else pass to the other player (or keep drawing if the opponent already stood) |

The tricky sub-rules are extracted into small named helpers, each doing one thing:

- `bust(...)` → award the set to the opponent.
- `resolveByScore(...)` → when both stood, higher score (≤ 20) wins; equal = tie.
- `resolveSetWinner(...)` → bump `setsWon`, and turn a 3rd set into `MatchFinished`.

### The actual game rules encoded

- **Target 20.** `TargetScore = 20`. Exceeding it = bust, *unless* a `Minus` card is played.
- **Main deck**: 1–10, four of each (40 cards). Drawn automatically each turn.
- **Side deck**: 4 hand cards (`±1` to `±5`).
- **Turn**: draw a main card → optionally play a hand card → `end` or `stand`.
- **Stand**: lock in. **Both stood** → higher score wins the set (tie = no point).
- **Bust**: over 20 at `end`/`stand` → opponent wins the set.
- **Win**: 3 sets → match over.

---

## The state machine

```
                   ┌────────────────────────────────────────┐
                   │                                        │
   InProgress ─────┴─► SetFinished ──(3 sets)──► MatchFinished
     ▲                    │
     └── startNextSet ◄───┘
```

- `InProgress` → a player busts, or both stand (→ `SetFinished`).
- `SetFinished` → `startNextSet` resets the board and starts the next set (`InProgress`).
- `SetFinished` → if someone reached 3 sets → `MatchFinished`.

---

## A concrete turn, step by step

Follow the data as it flows through one command. This trace is your best demo.

1. **`runGame`** builds `GameState(player1, player2)` and calls `beginTurn`, which draws
   player 1's first main card (score goes up).
2. **`loop`** calls `renderBoard(state)` (pure) and `println`s it. Status is `InProgress`,
   so it prints `> ` and reads a line.
3. User types **`end`** → `PlayerAction.parse("end")` → `Some(EndTurn)`.
4. `loop` calls **`step(state, EndTurn)`** → nobody stood → `switchTurn` → `beginTurn`
   draws player 2's card. Returns a **new** `GameState`.
5. `loop` **recurses** with the new state (tail recursion, no `while` loop).
6. … repeat until someone `stand`s twice (both stood) or busts → `SetFinished`.
7. `loop` sees `SetFinished`, prints the result, and calls `loop(startNextSet(state))`.

Notice: **`step` never prints and never reads.** It only returns data. That's why it's
testable with a seeded `Random` and no console.

---

## Functional-programming checklist

Point at these when asked "is it functional?":

| Principle | Where |
|-----------|-------|
| **Immutability** | no `var` anywhere; `copy(...)` returns new values |
| **Pure functions** | all of `model` + `renderBoard`/`step`/`beginTurn` |
| **Side effects isolated** | only `loop` and `runGame` do `println`/`readLine` |
| **ADTs + pattern matching** | `enum CardType/GameStatus/PlayerAction`; `match` in `step`, `loop`, `Card.toString` |
| **`Option` over null** | `Hand.playCard`, `Deck.draw`, `PlayerAction.parse` |
| **Higher-order functions** | `map`, `flatMap`, `sum`, `mkString`, `count`, `forall` |
| **Tail recursion over loops** | `@annotation.tailrec def loop` |
| **Expression-oriented** | `if`/`match` return values, no statements |
| **Structural equality** | case classes → `shouldEqual GameStatus.MatchFinished(...)` |

**Honest caveat** (impresses reviewers): `Random` is mutable, and it's passed as a
parameter. That's a *deliberate* testability trade-off — inject a seeded `Random` and
`step` becomes fully deterministic. `loop`'s I/O is the one genuinely impure spot, and
it's quarantined at the boundary.

---

## Presentation narrative

**60-second version**

> "We built Pazaak as a pure functional core with a thin text UI on top. The entire game
> state is one immutable `GameState` case class. All the rules live in a single pure
> function, `step`, which maps a state and an action to a new state. The only side effects
> are in a tiny recursive `loop` that renders the state, reads a command, and calls `step`.
> Because the logic is pure, we got 100% statement and branch coverage with 61 tests,
> using a seeded `Random` for determinism."

**5-minute version** — walk these in order:

1. **Architecture slide**: `model` (pure) vs `view` (TUI). One sentence each.
2. **The data model**: show `Card` → `Hand` → `Player` → `GameState`. Emphasize
   immutability and `Option`.
3. **The state machine diagram**: `InProgress → SetFinished → MatchFinished`.
4. **`step`**: show the 4-case match and say "this is the whole game".
5. **The loop**: render → read → parse → step → recurse. Show it's the *only* impure part.
6. **Testing**: "pure core = easy tests"; mention 61 tests / 100% coverage / seeded `Random`.

**Three sentences to memorize:**

> "Everything is a pure function on an immutable `GameState`. The rules live in one
> function, `step`. The only side effects are in the text loop."

---

## Likely questions & answers

**Q: Why is there no `var` anywhere?**
A: Immutability makes state changes explicit and testable — each move *is* a new value,
so bugs can't come from shared mutable state.

**Q: Why does `step` take a `Random` parameter?**
A: So tests can inject a seeded `Random` and get deterministic results. Defaults to
`new Random()` in real play.

**Q: Why `Option` instead of throwing?**
A: Invalid input (`play 99`, empty deck) is a normal, expected case, not an error. `Option`
forces callers to handle both cases explicitly.

**Q: What does `copy` do?**
A: Case classes get a `copy` method that returns a new instance with only the fields you
name changed. That's how "updates" work without mutation.

**Q: How does the score work?**
A: `score = playedCards.map(_.scoreValue).sum`. Main/Plus add their value; Minus subtracts.
`withUpdatedScore` re-derives it after every card change.

**Q: What happens on a tie?**
A: Both stood at the same score → `SetFinished(None, "Set tied...")`; nobody's `setsWon`
increases.

**Q: Is this MVC?**
A: Not yet, but it's staged for it. The pure `model` is the future Model, and `TextUI` will
split into a View + Controller in Task 5.

**Q: Where do design patterns come in (later tasks)?**
A: The `match action` in `step` can become the Strategy/State pattern; `PlayerAction.parse`
is already a mini-factory. Leave this for Tasks 7–8.

---

## Glossary of Scala features used

| Feature | Meaning |
|---------|---------|
| `enum` | a sealed set of cases (ADT); e.g. `CardType`, `GameStatus` |
| `case class` | immutable data with `copy`, `equals`, and structural comparison for free |
| `copy(x = v)` | return a new instance changing only `x` |
| `match` | exhaustive pattern matching over a type |
| `Option[A]` | `Some(a)` or `None`; no nulls |
| `s"..."` | string interpolation |
| `List.fill(n)(x)` | a list of `n` copies of `x` |
| `map` / `flatMap` / `sum` | higher-order collection operations |
| `@annotation.tailrec` | guarantees the recursion compiles to a loop (no stack overflow) |
| `@main` | marks an entry point (`runGame`) |
| `withUpdatedScore` | idiomatic "return a changed copy" naming |

---

*Study tip: open `Main.scala` and read `step` → `loop` → `renderBoard` in that order after
reading the model types. The whole project is about 150 lines of logic.*
