package crownfall.model.boardComponent.boardBaseImpl

import crownfall.model.boardComponent.BoardContractSpec

class BoardContractTest
  extends BoardContractSpec("Board", (cols, rows, troops) => Board(cols, rows, troops))