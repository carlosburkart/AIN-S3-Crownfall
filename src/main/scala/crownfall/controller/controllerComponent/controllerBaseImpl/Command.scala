package crownfall.controller.controllerComponent.controllerBaseImpl

private[controllerComponent] trait Command:
  def doStep(): Unit
  def undoStep(): Unit
  def redoStep(): Unit
  def description: String