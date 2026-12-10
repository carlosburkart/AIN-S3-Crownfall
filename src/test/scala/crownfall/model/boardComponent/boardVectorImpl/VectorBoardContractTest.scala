package crownfall.model.boardComponent.boardVectorImpl

import crownfall.model.boardComponent.BoardContractSpec

class VectorBoardContractTest
  extends BoardContractSpec("VectorBoard", (cols, rows, troops) => VectorBoard.fromTroops(cols, rows, troops))