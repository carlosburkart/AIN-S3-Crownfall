package crownfall.util

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class CountingObserver[E] extends Observer[E]:
  var events: List[E] = Nil
  def count: Int = events.size
  def update(event: E): Unit = events = events :+ event

class ObservableSpec extends AnyWordSpec with Matchers:

  "An Observable" should {

    "notify an added observer" in {
      val observable = new Observable[String] {}
      val observer = CountingObserver[String]()
      observable.add(observer)
      observable.notifyObservers("changed")
      observer.count should be(1)
    }

    "notify all added observers" in {
      val observable = new Observable[String] {}
      val first = CountingObserver[String]()
      val second = CountingObserver[String]()
      observable.add(first)
      observable.add(second)
      observable.notifyObservers("changed")
      first.count should be(1)
      second.count should be(1)
    }

    "not notify a removed observer" in {
      val observable = new Observable[String] {}
      val observer = CountingObserver[String]()
      observable.add(observer)
      observable.remove(observer)
      observable.notifyObservers("changed")
      observer.count should be(0)
    }

    "pass the event on to its observers" in {
      val observable = new Observable[String] {}
      val observer = CountingObserver[String]()
      observable.add(observer)
      observable.notifyObservers("first")
      observable.notifyObservers("second")
      observer.events should be(List("first", "second"))
    }
  }