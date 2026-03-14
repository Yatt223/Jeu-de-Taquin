#!/bin/bash
# ============================================================
#  Script de compilation et de tests -- Taquin MVC (Etape 2)
# ============================================================
# Usage :
#   bash build.sh          -> compile + tests
#   bash build.sh run      -> compile + lance le jeu (console)
#   bash build.sh run 4    -> grille 4x4

set -e

ROOT="$(cd "$(dirname "$0")" && pwd)"
SRC="$ROOT/src"
TEST="$ROOT/test"
OUT_PROD="$ROOT/out/production"
OUT_TEST="$ROOT/out/test"

mkdir -p "$OUT_PROD" "$OUT_TEST"

echo "=============================="
echo " 1. Compilation du projet"
echo "=============================="
javac -d "$OUT_PROD" -sourcepath "$SRC" \
  "$SRC/observer/IObservable.java" \
  "$SRC/observer/IObservateur.java" \
  "$SRC/model/Position.java" \
  "$SRC/model/Direction.java" \
  "$SRC/model/TaquinModel.java" \
  "$SRC/view/IVue.java" \
  "$SRC/controller/TaquinController.java" \
  "$SRC/view/VueConsole.java" \
  "$SRC/Main.java"
echo "Compilation OK."

echo ""
echo "=============================="
echo " 2. Compilation des tests"
echo "=============================="
javac -d "$OUT_TEST" -cp "$OUT_PROD" \
  "$TEST/TaquinModelTest.java"
echo "Tests OK."

echo ""
echo "=============================="
echo " 3. Execution des tests"
echo "=============================="
java -cp "$OUT_PROD:$OUT_TEST" TaquinModelTest

# Si argument "run", lance le jeu
if [ "${1}" = "run" ]; then
  TAILLE="${2:-3}"
  echo ""
  echo "=============================="
  echo " Lancement du jeu (taille=$TAILLE)"
  echo "=============================="
  java -cp "$OUT_PROD" Main "$TAILLE"
fi