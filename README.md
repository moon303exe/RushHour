# Rush Hour for two

Java 21 / Maven command-line game: a human (hero car A) plays against a machine (hero car B) on an N x M board.
The machine picks uniformly at random among all board states reachable in one turn. Boards can be edited and are
saved to an H2 SQL database.

## Run
- Start `rushhour.app.Main` (optional argument: path of a `.txt` level, e.g. `levels/level1.txt`).
- Type `HELP` for the commands. Quick game: `START`, then e.g. `MOVE c3 D 1`, `MOVE A R 2`.
- Editor: `NEW 6 12`, `ADD A a3 2 H`, `ADD B k4 2 H`, `ADD c d1 2 V`, `SAVE mylevel`, `LOAD mylevel`, `START`.
- Logs go to `rushhour.log`, the database is the file `rushhour-db.mv.db`.

## Level file format
```
6 12
EXIT A RIGHT
EXIT B LEFT
..ff..jj....   (one line per row, '.' is empty, equal letters form one vehicle of length 2 or 3)
```

## Test
`mvn test` (JUnit 5, JaCoCo report in `target/site/jacoco`).

## Design patterns
Command (`command` package), Factory (`CommandFactory`), Strategy (`MoveStrategy`), Repository (`BoardRepository`).
UML: `docs/class-diagram.png`.
