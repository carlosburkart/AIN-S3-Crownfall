package crownfall

import com.google.inject.{AbstractModule, Provides, Singleton}
import net.codingwell.scalaguice.ScalaModule
import crownfall.aview.tui.{ColorRenderer, Renderer, PlainRenderer}
import crownfall.controller.controllerComponent.ControllerInterface
import crownfall.model.boardComponent.BoardInterface
import crownfall.model.{DamageStrategy, RatioDamage}

class CrownfallModule extends AbstractModule with ScalaModule:
  override def configure(): Unit =
    bind[Renderer].to[ColorRenderer]
    bind[DamageStrategy].toInstance(RatioDamage)
    bind[BoardInterface].toInstance(BoardInterface.initial)

  @Provides @Singleton
  def provideController(board: BoardInterface, strategy: DamageStrategy): ControllerInterface =
    ControllerInterface(board, strategy)