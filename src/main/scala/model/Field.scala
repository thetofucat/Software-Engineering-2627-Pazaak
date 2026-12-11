package model

// FP vs Java: a "view model" whose `render` is a PURE function.
// Pure = same inputs always produce the same String, with no side effects.
// In Java this might be a class whose render() writes straight to System.out —
// mixing "compute the text" with "print the text", which is hard to test.
// Here render() just returns a String; the printing happens elsewhere (the loop).
case class Field(player1: Player, player2: Player) {
  def render: String =
    s"${player1.name} ($p1SetsWon/3, Score: ${player1.score}) VS ${player2.name} ($p2SetsWon/3, Score: ${player2.score})"

  private def p1SetsWon: Int = player1.setsWon

  private def p2SetsWon: Int = player2.setsWon
}
