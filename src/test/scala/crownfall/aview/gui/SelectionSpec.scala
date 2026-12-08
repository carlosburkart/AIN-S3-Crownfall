package crownfall.aview.gui

import crownfall.controller.controllerComponent.Input
import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class SelectionSpec extends AnyWordSpec with Matchers:

  private val knightPos = Position(0, 1)
  private val archerPos = Position(1, 1)
  private val enemyPos = Position(7, 7)
  private val emptyPos = Position(3, 3)

  private val knight = Troop.create(1, Side.One, TroopKind.Knight)
  private val archer = Troop.create(2, Side.One, TroopKind.Archer)
  private val enemy = Troop.create(3, Side.Two, TroopKind.Knight)

  private val board = BoardInterface(8, 8, Map(
    knightPos -> knight,
    archerPos -> archer,
    enemyPos -> enemy
  ))

  private val knightSelected = Selection(Some(knightPos))

  "A Selection" when {

    "nothing is selected" should {

      "select a troop when it is clicked" in {
        val (newSelection, action) = Selection().click(board, knightPos)
        newSelection should be(Selection(Some(knightPos)))
        action should be(None)
      }

      "do nothing when an empty field is clicked" in {
        val (newSelection, action) = Selection().click(board, emptyPos)
        newSelection should be(Selection())
        action should be(None)
      }
    }

    "a troop is selected" should {

      "deselect when the selected troop is clicked again" in {
        val (newSelection, action) = knightSelected.click(board, knightPos)
        newSelection should be(Selection())
        action should be(None)
      }

      "move when an empty field is clicked" in {
        val (newSelection, action) = knightSelected.click(board, emptyPos)
        newSelection should be(Selection())
        action should be(Some(Input.Move(knightPos, emptyPos)))
      }

      "switch to another own troop when it is clicked" in {
        val (newSelection, action) = knightSelected.click(board, archerPos)
        newSelection should be(Selection(Some(archerPos)))
        action should be(None)
      }

      "attack when an enemy troop is clicked" in {
        val (newSelection, action) = knightSelected.click(board, enemyPos)
        newSelection should be(Selection())
        action should be(Some(Input.Attack(knightPos, enemyPos)))
      }
    }
  }