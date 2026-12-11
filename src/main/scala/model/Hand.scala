package model


case class Hand(cards: List[Card] = List.empty):
  def size: Int = cards.length
  
  def add(card: Card): Hand = Hand(cards :+ card)
  def addCard(card: Card): Hand = add(card)
  
  def playCard(index: Int): Option[(Card, Hand)] =
    if index >= 0 && index < cards.length then
      val card = cards(index)
      val remaining = cards.patch(index, Nil, 1)
      Some((card, Hand(remaining)))
    else None

  def isEmpty: Boolean = cards.isEmpty

  
  override def toString: String = cards.map(_.toString).mkString(" ")
