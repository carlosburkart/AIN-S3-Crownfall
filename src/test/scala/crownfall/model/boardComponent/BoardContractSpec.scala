package crownfall.model.boardComponent

import crownfall.model.*
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

/** Tests every board implementation must pass.
 *
 * Each implementation gets its own small subclass that passes in how to build a board.
 * The tests only use the methods of [[BoardInterface]], so they do not depend on how
 * a board stores its troops.
 */
abstract class BoardContractSpec(
                                  name: String,
                                  createBoard: (Int, Int, Map[Position, Troop]) => BoardInterface
                                ) extends AnyWordSpec with Matchers:

  // A strategy only for tests: always deals the same damage.
  // This way the tests check attack() itself, independent of any damage formula.
  private class FixedDamage(amount: Int) extends DamageStrategy:
    def damage(attacker: Troop, defender: Troop): Int = amount

  private val attackerPos = Position(3, 3)
  private val archer = Troop.create(1, Side.One, TroopKind.Archer) // range 3
  private val enemy  = Troop.create(2, Side.Two, TroopKind.Knight) // 10 hp

  s"A $name" should {

    "report its size" in {
      val board = createBoard(3, 2, Map())
      board.cols should be(3)
      board.rows should be(2)
    }

    "return no troop for an empty field" in {
      val troop = Troop(1, Side.One, TroopKind.Knight, 10)
      val board = boardWith(Map(Position(3, 5) -> troop))
      board.troopAt(Position(2, 4)) should be(None)
    }

    "return the troop standing on a field" in {
      val troop = Troop(1, Side.One, TroopKind.Knight, 10)
      val pos = Position(3, 5)
      val board = boardWith(Map(pos -> troop))
      board.troopAt(pos) should be(Some(troop))
    }

    "return no troop for a position outside the board" in {
      val board = boardWith(Map())
      for pos <- List(Position(-1, 0), Position(0, -1), Position(8, 0), Position(0, 8)) do
        board.troopAt(pos) should be(None)
    }

    "not be created without columns or rows" in {
      an[IllegalArgumentException] should be thrownBy {
        createBoard(0, 8, Map())
      }
      an[IllegalArgumentException] should be thrownBy {
        createBoard(8, 0, Map())
      }
    }

    "not be created with troops outside its bounds" in {
      val troop = Troop(1, Side.One, TroopKind.Knight, 10)
      an[IllegalArgumentException] should be thrownBy {
        boardWith(Map(Position(20, 20) -> troop))
      }
    }
  }

  s"A $name asked whether a side has troops" should {

    "answer true if the side has at least one troop" in {
      val board = boardWith(Map(Position(0, 0) -> Troop.create(1, Side.One, TroopKind.Knight)))
      board.hasTroops(Side.One) should be(true)
    }

    "answer false if the side has no troops" in {
      val board = boardWith(Map(Position(0, 0) -> Troop.create(1, Side.One, TroopKind.Knight)))
      board.hasTroops(Side.Two) should be(false)
    }
  }

  s"A $name moving a troop" should {

    "move it to a free field" in {
      val start = Position(3, 5)
      val target = Position(3, 6)
      val troop = Troop.create(1, Side.One, TroopKind.Archer)
      val board = boardWith(Map(start -> troop))
      board.move(start, target) should be(Ok(boardWith(Map(target -> troop))))
    }

    "leave the original board unchanged" in {
      val start = Position(3, 5)
      val troop = Troop.create(1, Side.One, TroopKind.Archer)
      val board = boardWith(Map(start -> troop))
      board.move(start, Position(3, 6))
      board.troopAt(start) should be(Some(troop))
    }

    "not move from an empty field" in {
      val troop = Troop.create(1, Side.One, TroopKind.Archer)
      val board = boardWith(Map(Position(3, 5) -> troop))
      board.move(Position(2, 3), Position(3, 3)) should be(Err(GameError.NoTroopThere))
    }

    "not move outside the board" in {
      val start = Position(0, 0)
      val troop = Troop.create(1, Side.One, TroopKind.Archer)
      val board = boardWith(Map(start -> troop))
      board.move(start, Position(-1, 0)) should be(Err(GameError.OutOfBounds))
    }

    "not move onto an occupied field" in {
      val mover = Position(3, 5)
      val blocker = Position(4, 5)
      val board = boardWith(Map(
        mover -> Troop.create(1, Side.One, TroopKind.Knight),
        blocker -> Troop.create(2, Side.One, TroopKind.Knight)
      ))
      board.move(mover, blocker) should be(Err(GameError.FieldOccupied))
    }

    "not move further than the troop's movement" in {
      val start = Position(3, 5)
      val troop = Troop.create(1, Side.One, TroopKind.Mage)
      val board = boardWith(Map(start -> troop))
      board.move(start, Position(5, 5)) should be(Err(GameError.OutOfRange))
    }
  }

  s"A $name asked for reachable fields" should {

    "return all neighbors of a knight on an empty board" in {
      val from = Position(3, 3)
      val board = boardWith(Map(from -> Troop.create(1, Side.One, TroopKind.Knight)))
      board.reachableFields(from) should be(from.neighbors.toSet)
    }

    "leave out occupied fields" in {
      val from = Position(3, 3)
      val occupied = Position(3, 4)
      val board = boardWith(Map(
        from -> Troop.create(1, Side.One, TroopKind.Knight),
        occupied -> Troop.create(2, Side.One, TroopKind.Knight)
      ))
      board.reachableFields(from) should not contain occupied
    }

    "be empty when there is no troop" in {
      boardWith(Map()).reachableFields(Position(3, 3)) should be(Set.empty)
    }
  }

  s"A $name asked for attackable fields" should {

    "return only enemies within range" in {
      val from = Position(3, 3)
      val nearFoe = Position(3, 4)
      val farFoe = Position(3, 7)
      val friend = Position(2, 3)
      val board = boardWith(Map(
        from -> Troop.create(1, Side.One, TroopKind.Knight),
        nearFoe -> Troop.create(2, Side.Two, TroopKind.Knight),
        farFoe -> Troop.create(3, Side.Two, TroopKind.Knight),
        friend -> Troop.create(4, Side.One, TroopKind.Knight)
      ))
      board.attackableFields(from) should be(Set(nearFoe))
    }
  }

  s"A $name attacking" should {

    "damage an enemy troop in range" in {
      val targetPos = Position(3, 5)
      val board = boardWith(Map(attackerPos -> archer, targetPos -> enemy))
      val expected = boardWith(Map(attackerPos -> archer, targetPos -> enemy.copy(hp = 7)))
      board.attack(attackerPos, targetPos, FixedDamage(3)) should be(Ok(expected))
    }

    "remove a troop that is defeated by the attack" in {
      val targetPos = Position(3, 5)
      val board = boardWith(Map(attackerPos -> archer, targetPos -> enemy))
      val expected = boardWith(Map(attackerPos -> archer))
      board.attack(attackerPos, targetPos, FixedDamage(100)) should be(Ok(expected))
    }

    "allow an attack at exactly the range of the attacker" in {
      val targetPos = Position(3, 6) // distance 3
      val board = boardWith(Map(attackerPos -> archer, targetPos -> enemy))
      board.attack(attackerPos, targetPos, FixedDamage(1)).isOk should be(true)
    }

    "not attack a target further away than the range" in {
      val targetPos = Position(3, 7) // distance 4
      val board = boardWith(Map(attackerPos -> archer, targetPos -> enemy))
      board.attack(attackerPos, targetPos, FixedDamage(1)) should be(Err(GameError.OutOfRange))
    }

    "not attack from an empty field" in {
      val targetPos = Position(3, 5)
      val board = boardWith(Map(targetPos -> enemy))
      board.attack(attackerPos, targetPos, FixedDamage(1)) should be(Err(GameError.NoTroopThere))
    }

    "not attack an empty field" in {
      val board = boardWith(Map(attackerPos -> archer))
      board.attack(attackerPos, Position(3, 5), FixedDamage(1)) should be(Err(GameError.NoTarget))
    }

    "not attack a troop of the same side" in {
      val targetPos = Position(3, 4)
      val friend = Troop.create(2, Side.One, TroopKind.Knight)
      val board = boardWith(Map(attackerPos -> archer, targetPos -> friend))
      board.attack(attackerPos, targetPos, FixedDamage(1)) should be(Err(GameError.OwnTroop))
    }

    "cancel the attack if the strategy returns negative damage" in {
      val targetPos = Position(3, 5)
      val board = boardWith(Map(attackerPos -> archer, targetPos -> enemy))
      board.attack(attackerPos, targetPos, FixedDamage(-1)) should be(Err(GameError.InvalidDamage))
    }

    "cancel the attack if the strategy fails" in {
      val failing = new DamageStrategy:
        def damage(attacker: Troop, defender: Troop): Int = throw IllegalStateException("broken strategy")
      val targetPos = Position(3, 5)
      val board = boardWith(Map(attackerPos -> archer, targetPos -> enemy))
      board.attack(attackerPos, targetPos, failing) should be(Err(GameError.InvalidDamage))
    }
  }

  /** Shortcut: most tests use an 8 x 8 board. */
  private def boardWith(troops: Map[Position, Troop]): BoardInterface =
    createBoard(8, 8, troops)