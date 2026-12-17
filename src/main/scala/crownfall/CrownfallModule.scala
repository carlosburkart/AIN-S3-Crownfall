package crownfall

import com.google.inject.{AbstractModule, Provides, Singleton}
import net.codingwell.scalaguice.ScalaModule
import crownfall.aview.tui.{ColorRenderer, PlainRenderer, Renderer}
import crownfall.controller.controllerComponent.ControllerInterface
import crownfall.model.boardComponent.BoardInterface
import crownfall.model.{DamageStrategy, RatioDamage, TrueDamage}

class CrownfallModule(settings: Settings = Settings()) extends AbstractModule with ScalaModule:
  override def configure(): Unit =
    if settings.plain  then
      bind[Renderer].to[PlainRenderer]
    else
      bind[Renderer].to[ColorRenderer]

    val strategy = if settings.trueDamage then TrueDamage else RatioDamage
      bind[DamageStrategy].toInstance(strategy)

    bind[BoardInterface].toInstance(BoardInterface.initial)

  @Provides @Singleton
  def provideController(board: BoardInterface, strategy: DamageStrategy): ControllerInterface =
    ControllerInterface(board, strategy)