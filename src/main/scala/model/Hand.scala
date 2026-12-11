package model

// FP vs Java: *immutability* — the core idea of functional programming.
// `Hand` has no setter and never changes its `cards` list. Every operation returns a
// NEW `Hand`. In Java you'd typically write `hand.add(card)` which mutates the object
// in place; two references to the same list can then corrupt each other.
// Here the original object is never touched, so state is trivially safe to share.
case class Hand(cards: List[Card] = List.empty):
  def size: Int = cards.length

  // `:+` builds a NEW list with `card` appended; `cards` itself is unchanged.
  def add(card: Card): Hand = Hand(cards :+ card)
  def addCard(card: Card): Hand = add(card)

  // FP vs Java: `Option` replaces null and exceptions.
  // Java idiom: return null, or throw IndexOutOfBoundsException for a bad index.
  // Both are "hidden" failure modes — the caller forgets to check and crashes later.
  // `Option[(Card, Hand)]` makes the two outcomes explicit:
  //   Some((card, rest)) = valid, None = invalid
  // The caller MUST handle both; the compiler helps enforce it.
  def playCard(index: Int): Option[(Card, Hand)] =
    if index >= 0 && index < cards.length then
      val card = cards(index)
      val remaining = cards.patch(index, Nil, 1)
      Some((card, Hand(remaining)))
    else None

  def isEmpty: Boolean = cards.isEmpty

  // FP vs Java: higher-order functions replace loops.
  // `map` applies `_.toString` to every card; `mkString` joins them with spaces.
  // Java: a for-loop with a StringBuilder and manual separator handling.
  override def toString: String = cards.map(_.toString).mkString(" ")
