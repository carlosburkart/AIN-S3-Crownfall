package crownfall

import com.google.inject.util.Modules
import com.google.inject.{AbstractModule, Guice}
import crownfall.aview.tui.{ColorRenderer, PlainRenderer, Renderer}
import crownfall.controller.controllerComponent.ControllerInterface
import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface
import net.codingwell.scalaguice.InjectorExtensions.*
import net.codingwell.scalaguice.ScalaModule
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class CrownfallModuleSpec extends AnyWordSpec with Matchers:

  private val injector = Guice.createInjector(CrownfallModule())

  "The Crownfall module" should {

    "provide a controller" in {
      val controller = injector.instance[ControllerInterface]
      controller should not be null
    }

    "always provide the same controller" in {
      val controller1 = injector.instance[ControllerInterface]
      val controller2 = injector.instance[ControllerInterface]
      controller1 should be theSameInstanceAs(controller2)
    }

    "start the controller with the initial board" in {
      val controller = injector.instance[ControllerInterface]
      controller.board should be(BoardInterface.initial)
    }

    "provide a renderer for the text interface" in {
      val renderer = injector.instance[Renderer]
      renderer shouldBe a [ColorRenderer]
    }

    "provide a plain renderer when the plain setting is on" in {
      val injector = Guice.createInjector(CrownfallModule(Settings(plain = true)))
      val renderer = injector.instance[Renderer]
      renderer shouldBe a [PlainRenderer]
    }

    "provide true damage when the true damage setting is on" in {
      val injector = Guice.createInjector(CrownfallModule(Settings(trueDamage = true)))
      val strategy = injector.instance[DamageStrategy]
      strategy should be(TrueDamage)
    }
  }

  private class FixedDamage(amount: Int) extends DamageStrategy:
    def damage(attacker: Troop, defender: Troop): Int = amount

  private val archerPos = Position(0, 1)
  private val enemyPos = Position(0, 3) // distance 2, archer range 3
  private val otherPos = Position(7, 7)

  private val archer = Troop.create(1, Side.One, TroopKind.Archer)
  private val enemy = Troop.create(2, Side.Two, TroopKind.Knight) // 10 hp, defense 5
  private val other = Troop.create(3, Side.Two, TroopKind.Knight)

  private def board = BoardInterface(8, 8, Map(archerPos -> archer, enemyPos -> enemy, otherPos -> other))

  "The Crownfall module" can {

    "let a test module replace the board and the damage strategy" in {
      val testModule = new AbstractModule with ScalaModule:
        override def configure(): Unit = {
          bind[DamageStrategy].toInstance(FixedDamage(5))
          bind[BoardInterface].toInstance(board)
        }

      val injector = Guice.createInjector(
        Modules.`override`(CrownfallModule()).`with`(testModule)
      )

      val controller = injector.instance[ControllerInterface]
      controller.attack(archerPos, enemyPos)

      controller.board.troopAt(enemyPos).map(t => t.hp) should be(Some(5))
    }
  }