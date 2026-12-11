package model


enum GameStatus:
  case InProgress
  case SetFinished(winnerName: Option[String], reason: String)
  case MatchFinished(winnerName: Option[String])


case class GameState(
                      player1: Player,
                      player2: Player,
                      activePlayer: Int = 1,
                      setNumber: Int = 1,
                      status: GameStatus = GameStatus.InProgress,
                      lastMessage: String = ""
                    ):

  def currentPlayer: Player =
    if activePlayer == 1 then player1 else player2

  def withUpdatedCurrentPlayer(updated: Player): GameState =
    if activePlayer == 1 then copy(player1 = updated)
    else copy(player2 = updated)

 
  def switchTurn: GameState =
    val nextPlayer = if activePlayer == 1 then 2 else 1
    copy(activePlayer = nextPlayer)
