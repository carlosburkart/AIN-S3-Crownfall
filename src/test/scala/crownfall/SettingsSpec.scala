package crownfall

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class SettingsSpec extends AnyWordSpec with Matchers:

  "Settings read from the command line" should {

    "use the defaults without arguments" in {
      Settings.fromArgs(Seq()) should be(Settings(plain = false, trueDamage = false))
    }

    "switch to the plain renderer with --plain" in {
      Settings.fromArgs(Seq("--plain")) should be(Settings(plain = true, trueDamage = false))
    }

    "switch to true damage with --true-damage" in {
      Settings.fromArgs(Seq("--true-damage")) should be(Settings(plain = false, trueDamage = true))
    }

    "combine both switches" in {
      Settings.fromArgs(Seq("--plain", "--true-damage")) should be(Settings(plain = true, trueDamage = true))
    }

    "ignore unknown arguments" in {
      Settings.fromArgs(Seq("--plain", "--noCommand")) should be(Settings(plain = true, trueDamage = false))
    }
  }