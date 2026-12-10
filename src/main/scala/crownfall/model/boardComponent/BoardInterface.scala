package crownfall.model.boardComponent

import crownfall.model.*
import crownfall.model.boardComponent.boardBaseImpl.Board
import crownfall.model.boardComponent.boardVectorImpl.VectorBoard

/** The game board: a grid of fields on which troops stand.
 *
 * Boards are immutable. Every action returns a new board and leaves the
 * current one unchanged.
 *
 * The board only checks the rules of the board itself, such as bounds,
 * free fields, movement and range. Whose turn it is, is not checked here.
 */
trait BoardInterface:

  /** Number of columns of the board. */
  def cols: Int

  /** Number of rows of the board. */
  def rows: Int

  /** Returns the troop standing on the given field, if any. */
  def troopAt(pos: Position): Option[Troop]

  /** Tells whether the given side still has at least one troop on the board. */
  def hasTroops(side: Side): Boolean

  /** Returns all fields the troop on `from` is allowed to move to.
   *
   * @return the reachable fields, or an empty set if there is no troop on `from`
   */
  def reachableFields(from: Position): Set[Position]

  /** Returns all fields with an enemy troop that the troop on `from` is allowed to attack.
   *
   * @return the attackable fields, or an empty set if there is no troop on `from`
   */
  def attackableFields(from: Position): Set[Position]

  /** Moves the troop from one field to another.
   *
   * @return the new board, or an error if the move breaks a rule:
   *         no troop on `from` (`NoTroopThere`), target outside the board (`OutOfBounds`),
   *         target occupied (`FieldOccupied`) or target beyond the troop's movement (`OutOfRange`)
   */
  def move(from: Position, to: Position): Result[BoardInterface]

  /** Lets the troop on `from` attack the troop on `to`.
   *
   * The attacker stays on its field. The damage is calculated by the given strategy.
   * A troop whose hit points drop to 0 is removed from the board.
   *
   * @param strategy the formula that calculates the damage
   * @return the new board, or an error if the attack breaks a rule:
   *         no attacker (`NoTroopThere`), no target (`NoTarget`), target of the own side (`OwnTroop`),
   *         target beyond the attacker's range (`OutOfRange`) or a failing strategy (`InvalidDamage`)
   */
  def attack(from: Position, to: Position, strategy: DamageStrategy): Result[BoardInterface]

/** Port of the board component: the only way to create a board from outside the component. */
object BoardInterface:

  /** Creates a board with the classic starting setup. */
  def initial: BoardInterface =
    val setup = BoardVariations.classic
    apply(setup.cols, setup.rows, setup.troops)

  /** Creates a board of the given size with the given troops.
   *
   * @throws IllegalArgumentException if the size is not positive or a troop stands outside the board
   */
  def apply(cols: Int, rows: Int, troops: Map[Position, Troop]): BoardInterface =
    VectorBoard.fromTroops(cols, rows, troops)