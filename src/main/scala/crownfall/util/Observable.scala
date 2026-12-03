package crownfall.util

trait Observer[E] {
  def update(event: E): Unit
}

class Observable[E] {
  private var subscribers: Vector[Observer[E]] = Vector()
  def add(s: Observer[E]): Unit = subscribers = subscribers :+ s
  def remove(s: Observer[E]): Unit = subscribers = subscribers.filterNot(o => o == s)
  def notifyObservers(event: E): Unit = subscribers.foreach(o => o.update(event))
}