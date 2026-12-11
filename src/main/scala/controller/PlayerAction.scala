package controller

enum PlayerAction:
  case EndTurn
  case PlayCard(handIndex: Int)
  case Stand
  case Quit

