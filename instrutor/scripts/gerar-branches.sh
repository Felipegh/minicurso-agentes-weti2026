#!/usr/bin/env bash
# Recria as branches de checkpoint roteiro-01..roteiro-06 a partir da branch `gabarito`.
#
# Modelo do histórico:
#   main ─ (docs + projeto com problemas)            = roteiro-01
#   gabarito = main + commits "gabarito(r1): ...", "gabarito(r2): ...", ...
#   roteiro-0N = último commit "gabarito(r<N-1>)" do gabarito
#
# Uso:
#   instrutor/scripts/gerar-branches.sh            # só recria as branches locais
#   instrutor/scripts/gerar-branches.sh --rebase   # antes, rebaseia gabarito sobre main
#                                                  # (use após corrigir docs/roteiros em main)
#   instrutor/scripts/gerar-branches.sh --push     # ao final, força o push para origin
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"

REBASE=0; PUSH=0
for arg in "$@"; do
  case "$arg" in
    --rebase) REBASE=1 ;;
    --push) PUSH=1 ;;
    *) echo "opção desconhecida: $arg" >&2; exit 2 ;;
  esac
done

if [ -n "$(git status --porcelain)" ]; then
  echo "Há alterações não commitadas. Faça commit ou stash antes." >&2; exit 1
fi

atual=$(git rev-parse --abbrev-ref HEAD)
if [ $REBASE -eq 1 ]; then
  git rebase main gabarito
fi
git merge-base --is-ancestor main gabarito || { echo "gabarito não deriva de main; use --rebase" >&2; exit 1; }

# não dá para forçar a branch em que estamos: sai dela temporariamente
git switch -q gabarito

git branch -f roteiro-01 main
for n in 1 2 3 4 5; do
  c=$(git log --format='%H %s' main..gabarito | grep -E "^[0-9a-f]+ gabarito\(r$n\)" | head -1 | cut -d' ' -f1 || true)
  if [ -z "$c" ]; then echo "nenhum commit 'gabarito(r$n)' encontrado" >&2; exit 1; fi
  git branch -f "roteiro-0$((n + 1))" "$c"
  echo "roteiro-0$((n + 1)) -> $(git log -1 --format='%h %s' "$c")"
done
echo "roteiro-01 -> $(git log -1 --format='%h %s' main)"

git switch -q "$atual" 2>/dev/null || true

if [ $PUSH -eq 1 ]; then
  git push -f origin main gabarito roteiro-01 roteiro-02 roteiro-03 roteiro-04 roteiro-05 roteiro-06
fi
