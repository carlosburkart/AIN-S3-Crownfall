package crownfall

case class Settings(plain: Boolean = false, trueDamage: Boolean = false)

object Settings:
  def fromArgs(args: Seq[String]): Settings =
    Settings(
      plain = args.contains("--plain"),
      trueDamage = args.contains("--true-damage")
    )