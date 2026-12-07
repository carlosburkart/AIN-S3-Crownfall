package crownfall.controller.controllerComponent.controllerBaseImpl

trait Command:
  def doStep(): Unit
  def undoStep(): Unit
  def redoStep(): Unit
  def description: String